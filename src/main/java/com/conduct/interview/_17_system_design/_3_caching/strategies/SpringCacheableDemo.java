package com.conduct.interview._17_system_design._3_caching.strategies;

import java.util.HashMap;
import java.util.Map;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Read-through with Spring Cache: the body of a @Cacheable method IS the loader.
 * Spring wraps the bean in a proxy. On a call the proxy checks the cache first and
 * runs the method body only on a miss, then stores the result.
 *
 * The backend is chosen by the CacheManager bean, the code does not change:
 *   ConcurrentMapCacheManager (here) -> a HashMap in memory
 *   CaffeineCacheManager             -> Caffeine, with TTL and max size
 *   RedisCacheManager                -> Redis, shared between app instances
 */
public class SpringCacheableDemo {

    static final Map<Integer, String> db = new HashMap<>(Map.of(1, "Anna"));

    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(Config.class)) {
            UserService service = ctx.getBean(UserService.class);

            System.out.println(service.getUser(1)); // MISS -> method body reads DB
            System.out.println(service.getUser(1)); // HIT, the body does not run

            service.updateUser(1, "Anna Smith");
            System.out.println(service.getUser(1)); // MISS -> fresh value
        }
    }

    @Configuration
    @EnableCaching
    static class Config {
        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager("users");
        }

        @Bean
        UserService userService() {
            return new UserService();
        }
    }

    static class UserService {

        @Cacheable("users") // key = the argument, so cache "users", key 1
        public String getUser(int id) {
            System.out.print("MISS -> method body reads DB  ");
            return db.get(id);
        }

        @CacheEvict(value = "users", key = "#id")
        public void updateUser(int id, String name) {
            db.put(id, name);
        }
    }
}
