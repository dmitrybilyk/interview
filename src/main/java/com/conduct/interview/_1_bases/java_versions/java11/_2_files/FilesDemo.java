package com.conduct.interview._1_bases.java_versions.java11._2_files;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.stream.Stream;

public class FilesDemo {

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("demo", ".txt");

        Files.writeString(file, "first line\n");
        Files.writeString(file, "second line\n", StandardOpenOption.APPEND);
        System.out.print(Files.readString(file));

        try (Stream<String> lines = Files.lines(file)) {   // lazy, for big files
            System.out.println("lines: " + lines.count());  // 2
        }

        Files.delete(file);
    }
}
