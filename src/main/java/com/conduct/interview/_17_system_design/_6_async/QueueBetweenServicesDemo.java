package com.conduct.interview._17_system_design._6_async;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * The order service puts a message in the queue and answers the user at once.
 * The slow email service takes messages at its own speed.
 * In real life the queue is Kafka, RabbitMQ or SQS.
 */
public class QueueBetweenServicesDemo {

    private static final int ORDERS = 3;
    private static final BlockingQueue<String> queue = new LinkedBlockingQueue<>();

    public static void main(String[] args) throws InterruptedException {
        long start = System.currentTimeMillis();

        Thread emailService = new Thread(() -> {
            try {
                for (int i = 0; i < ORDERS; i++) {
                    String order = queue.take();
                    Thread.sleep(1000); // sending an email is slow
                    System.out.println("Email sent for " + order);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        emailService.start();

        for (int i = 1; i <= ORDERS; i++) {
            queue.put("order-" + i);
            System.out.println("order-" + i + " accepted"); // the user doesn't wait for the email
        }
        System.out.println("All users got an answer in " + (System.currentTimeMillis() - start) + " ms");

        emailService.join();
    }
}
