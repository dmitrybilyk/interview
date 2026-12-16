package com.conduct.interview._17_system_design._4_database.sharding;

import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Consistent hashing: shards and users are placed on a ring (by hash).
 * A user belongs to the next shard on the ring, so a new shard takes over only a part of the users.
 */
public class ConsistentHashingDemo {

    private static final int POINTS_PER_SHARD = 200; // many points per shard = data is spread evenly

    public static void main(String[] args) {
        TreeMap<Long, String> before = ring("shard-1", "shard-2", "shard-3");
        TreeMap<Long, String> after = ring("shard-1", "shard-2", "shard-3", "shard-4");

        int users = 12_000;
        int moved = 0;
        for (int userId = 0; userId < users; userId++) {
            if (!findShard(before, userId).equals(findShard(after, userId))) {
                moved++;
            }
        }
        System.out.println("3 -> 4 shards, users moved: " + moved * 100 / users + "%"); // about 25%, not 75%
    }

    private static TreeMap<Long, String> ring(String... shards) {
        TreeMap<Long, String> ring = new TreeMap<>();
        for (String shard : shards) {
            for (int i = 0; i < POINTS_PER_SHARD; i++) {
                ring.put(hash(shard + "#" + i), shard);
            }
        }
        return ring;
    }

    private static String findShard(TreeMap<Long, String> ring, int userId) {
        Map.Entry<Long, String> next = ring.ceilingEntry(hash("user-" + userId));
        return next != null ? next.getValue() : ring.firstEntry().getValue(); // end of the ring -> start again
    }

    private static long hash(String key) {
        return UUID.nameUUIDFromBytes(key.getBytes()).getMostSignificantBits(); // MD5 inside
    }
}
