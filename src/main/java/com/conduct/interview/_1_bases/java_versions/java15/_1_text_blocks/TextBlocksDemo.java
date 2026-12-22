package com.conduct.interview._1_bases.java_versions.java15._1_text_blocks;

public class TextBlocksDemo {

    public static void main(String[] args) {
        String oldJson = "{\n" +
                "  \"name\": \"Anna\",\n" +
                "  \"age\": 30\n" +
                "}\n";

        String json = """
                {
                  "name": "Anna",
                  "age": 30
                }
                """;
        System.out.print(json);
        System.out.println("same as old style: " + json.equals(oldJson)); // true

        String sql = """
                SELECT id, name
                FROM users
                WHERE status = '%s'
                """.formatted("ACTIVE");
        System.out.print(sql);

        // \ joins lines, \s keeps a trailing space
        String oneLine = """
                This is a long sentence \
                written on two lines.""";
        System.out.println(oneLine);                      // This is a long sentence written on two lines.

        String kept = """
                a\s
                b""";
        System.out.println(kept.replace(" ", "_"));       // a_ then b

        // closing """ further left keeps more indentation
        String indented = """
                    indented by 4
                """;
        System.out.print(indented);                       // "    indented by 4"
    }
}
