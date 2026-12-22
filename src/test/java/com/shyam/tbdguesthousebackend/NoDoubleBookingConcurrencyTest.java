package com.shyam.tbdguesthousebackend;


import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NoDoubleBookingConcurrencyTest {

    @LocalServerPort
    private int port;

    @Test
    void fiftyConcurrentRequestsForTenRoomsAllowExactlyTenBookings() throws Exception {
        String baseUrl = "http://localhost:" + port;
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        // 1. Seed a room type with 10 rooms
        String createRoomJson = """
            {
              "name": "Standard",
              "night": "2026-12-26",
              "checkInTime": "12:00",
              "availableRooms": 10
            }
            """;

        HttpResponse<String> createResp = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/api/v1/room-types"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(createRoomJson))
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(201, createResp.statusCode());

        // 2. Fire 50 simultaneous requests for 1 room each
        int totalRequests = 50;
        ExecutorService pool = Executors.newFixedThreadPool(20);
        CountDownLatch ready = new CountDownLatch(totalRequests);
        CountDownLatch start = new CountDownLatch(1);

        AtomicInteger createdCount = new AtomicInteger();
        AtomicInteger conflictCount = new AtomicInteger();
        AtomicInteger unexpectedCount = new AtomicInteger();
        List<Future<Integer>> futures = new ArrayList<>();

        for (int i = 0; i < totalRequests; i++) {
            final int idx = i;
            futures.add(pool.submit(() -> {
                String body = """
                    {
                      "roomType": "Standard",
                      "night": "2026-12-26",
                      "rooms": 1,
                      "devoteeName": "Devotee %d",
                      "phoneNumber": "+91987650%04d"
                    }
                    """.formatted(idx, idx);

                HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/api/v1/bookings"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();

                ready.countDown();
                start.await();

                HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
                int status = resp.statusCode();
                if (status == 201) {
                    createdCount.incrementAndGet();
                } else if (status == 409) {
                    conflictCount.incrementAndGet();
                    String errBody = resp.body();
                    assertTrue(
                            errBody.matches(".*\"status\"\\s*:\\s*409.*"),
                            "Expected status 409 in error JSON, got: " + errBody
                    );
                    assertTrue(
                            errBody.contains("\"message\""),
                            "Expected message field in error JSON, got: " + errBody
                    );
                } else {
                    unexpectedCount.incrementAndGet();
                }
                return status;
            }));
        }

        assertTrue(ready.await(10, TimeUnit.SECONDS), "Worker threads did not become ready in time");
        start.countDown();

        for (Future<Integer> f : futures) {
            f.get(15, TimeUnit.SECONDS);
        }
        pool.shutdown();

        assertEquals(0, unexpectedCount.get(), "Unexpected HTTP responses occurred during concurrency test");
        assertEquals(10, createdCount.get());
        assertEquals(40, conflictCount.get());

        // 3. Verify remaining rooms == 0
        HttpResponse<String> roomResp = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/api/v1/room-types/Standard?night=2026-12-26"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(200, roomResp.statusCode());
        String roomBody = roomResp.body();
        assertTrue(
                roomBody.matches(".*\"remainingRooms\"\\s*:\\s*0.*"),
                "Expected remainingRooms: 0 in response, got: " + roomBody
        );
    }
}