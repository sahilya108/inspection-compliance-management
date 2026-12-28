package com.example.inspectionmanagement.security;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MS = 15 * 60 * 1000L;

    private final ConcurrentHashMap<String, Attempt> attempts =
            new ConcurrentHashMap<>();

    public synchronized boolean isBlocked(String email) {

        Attempt attempt = attempts.get(email);

        if (attempt == null) {
            return false;
        }

        long now = System.currentTimeMillis();

        if (now - attempt.firstAttempt >= WINDOW_MS) {
            attempts.remove(email);
            return false;
        }

        return attempt.count >= MAX_ATTEMPTS;
    }

    public synchronized void recordFailure(String email) {

        long now = System.currentTimeMillis();

        Attempt attempt = attempts.get(email);

        if (attempt == null || now - attempt.firstAttempt >= WINDOW_MS) {
            attempts.put(email, new Attempt(now, 1));
        } else {
            attempt.count++;
        }
    }

    public synchronized void reset(String email) {
        attempts.remove(email);
    }

    private static class Attempt {

        private final long firstAttempt;
        private int count;

        private Attempt(long firstAttempt, int count) {
            this.firstAttempt = firstAttempt;
            this.count = count;
        }
    }
}