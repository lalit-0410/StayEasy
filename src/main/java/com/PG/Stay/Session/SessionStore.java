package com.PG.Stay.Session;
import com.PG.Stay.Entity.User;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component

public class SessionStore {


    /**
     * SessionStore — a simple in-memory session store.
     * When a user logs in we create a random token and store it here.
     * The frontend sends this token in every request header: "X-Auth-Token".
     * NO Spring Security involved — just a HashMap.
     */

        // token → User (stored in memory; resets on server restart)
        private final Map<String, User> sessions = new ConcurrentHashMap<>();

        /** Create a new session for this user and return the token */
        public String createSession(User user) {
            String token = UUID.randomUUID().toString();
            sessions.put(token, user);
            return token;
        }

        /** Look up who owns this token (returns null if invalid/expired) */
        public User getUser(String token) {
            if (token == null || token.isBlank()) return null;
            return sessions.get(token);
        }

        /** Remove the session (logout) */
        public void removeSession(String token) {
            if (token != null) sessions.remove(token);
        }

}
