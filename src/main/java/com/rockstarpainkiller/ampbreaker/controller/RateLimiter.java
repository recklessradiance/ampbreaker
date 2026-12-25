package com.rockstarpainkiller.ampbreaker.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Small in-memory limiter, so one caller can't use up the free AI quota for everyone.
 * Allows a set number of requests per client per minute.
 */
@Component
public class RateLimiter {

    private static final long WINDOW_MILLIS = 60_000;
    private static final int MAX_TRACKED_CLIENTS = 10_000;

    private final int maxPerMinute;
    private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    public RateLimiter(@Value("${ampbreaker.rate-limit.per-minute:10}") int maxPerMinute) {
        this.maxPerMinute = maxPerMinute;
    }

    public boolean tryAcquire(String clientId) {
        long now = System.currentTimeMillis();
        if (hits.size() > MAX_TRACKED_CLIENTS) {
            hits.values().removeIf(q -> { synchronized (q) { return q.isEmpty() || now - q.peekLast() > WINDOW_MILLIS; } });
        }
        Deque<Long> q = hits.computeIfAbsent(clientId, k -> new ArrayDeque<>());
        synchronized (q) {
            while (!q.isEmpty() && now - q.peekFirst() > WINDOW_MILLIS) {
                q.pollFirst();
            }
            if (q.size() >= maxPerMinute) {
                return false;
            }
            q.addLast(now);
            return true;
        }
    }
}
