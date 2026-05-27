package com.personalsite.security;

import com.personalsite.common.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AuthRateLimiter {

    private static final int MAX_ATTEMPTS = 10;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private final Map<String, Deque<Instant>> attempts = new ConcurrentHashMap<>();

    public void checkAllowed(String key) {
        if (countRecent(key) >= MAX_ATTEMPTS) {
            throw new BusinessException(
                    "TOO_MANY_REQUESTS",
                    "尝试次数过多，请稍后再试",
                    HttpStatus.TOO_MANY_REQUESTS
            );
        }
    }

    public void recordFailure(String key) {
        attempts.compute(key, (k, deque) -> {
            Deque<Instant> queue = deque != null ? deque : new ArrayDeque<>();
            queue.addLast(Instant.now());
            trim(queue);
            return queue;
        });
    }

    public void clear(String key) {
        attempts.remove(key);
    }

    private int countRecent(String key) {
        Deque<Instant> queue = attempts.get(key);
        if (queue == null) {
            return 0;
        }
        trim(queue);
        return queue.size();
    }

    private void trim(Deque<Instant> queue) {
        Instant cutoff = Instant.now().minus(WINDOW);
        while (!queue.isEmpty() && queue.peekFirst().isBefore(cutoff)) {
            queue.removeFirst();
        }
    }
}
