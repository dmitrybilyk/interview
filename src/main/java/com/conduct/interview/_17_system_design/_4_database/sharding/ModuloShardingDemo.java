package com.conduct.interview._17_system_design._4_database.sharding;

/**
 * Simple sharding: shard = userId % numberOfShards.
 * Problem: add one shard, and most users must move to another one.
 */
public class ModuloShardingDemo {

    public static void main(String[] args) {
        System.out.println("User 10 of 3 shards -> shard " + 10 % 3); // 1
        System.out.println("User 10 of 4 shards -> shard " + 10 % 4); // 2 - must move

        int users = 12_000;
        int moved = 0;
        for (int userId = 0; userId < users; userId++) {
            if (userId % 3 != userId % 4) {
                moved++;
            }
        }
        System.out.println("3 -> 4 shards, users moved: " + moved * 100 / users + "%"); // 75%
    }
}
