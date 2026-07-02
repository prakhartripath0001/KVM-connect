package com.kvmconnect.server.session;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {
    private static final Duration SESSION_TTL = Duration.ofMinutes(30);
    private final Map<String, SessionToken> sessions = new ConcurrentHashMap<>();

    public SessionToken create(String deviceId) {
        SessionToken token = new SessionToken(UUID.randomUUID().toString(), deviceId, Instant.now().plus(SESSION_TTL));
        sessions.put(token.token(), token);
        return token;
    }

    public Optional<SessionToken> validate(String token) {
        SessionToken session = sessions.get(token);
        if (session == null || session.expiresAt().isBefore(Instant.now())) {
            sessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(session);
    }

    public void disconnect(String token) {
        sessions.remove(token);
    }
}
