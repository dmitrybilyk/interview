package com.conduct.interview._17_system_design._2_scaling.stateless_services;

import java.util.HashMap;
import java.util.Map;

/**
 * Two servers behind a load balancer. The user logs in on server A, the next request goes to server B.
 *  - session in the server's memory : B doesn't know the user
 *  - session in a shared store      : any server can handle the request
 */
public class StatefulVsStatelessDemo {

    static class Server {
        private final Map<String, String> sessions;

        Server(Map<String, String> sessions) {
            this.sessions = sessions;
        }

        void login(String token, String user) {
            sessions.put(token, user);
        }

        String profile(String token) {
            return sessions.getOrDefault(token, "401 - please log in again");
        }
    }

    public static void main(String[] args) {
        // Stateful: each server has its own memory
        Server a = new Server(new HashMap<>());
        Server b = new Server(new HashMap<>());
        a.login("token-1", "Anna");
        System.out.println("Stateful,  server B: " + b.profile("token-1")); // 401

        // Stateless: the state lives outside, e.g. in Redis
        Map<String, String> redis = new HashMap<>();
        Server c = new Server(redis);
        Server d = new Server(redis);
        c.login("token-1", "Anna");
        System.out.println("Stateless, server D: " + d.profile("token-1")); // Anna
    }
}
