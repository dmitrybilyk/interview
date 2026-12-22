package com.conduct.interview._1_bases.java_versions.java9._3_private_interface_methods;

public class PrivateInterfaceMethodsDemo {

    interface Logger {
        default void info(String message) { log("INFO", message); }

        default void error(String message) { log("ERROR", message); }

        // shared helper, not visible to implementing classes or callers
        private void log(String level, String message) {
            System.out.println(prefix() + level + ": " + message);
        }

        private static String prefix() { return "[app] "; }
    }

    public static void main(String[] args) {
        Logger logger = new Logger() {};
        logger.info("started");   // [app] INFO: started
        logger.error("failed");   // [app] ERROR: failed
        // logger.log("X", "y");  // does not compile: log is private
    }
}
