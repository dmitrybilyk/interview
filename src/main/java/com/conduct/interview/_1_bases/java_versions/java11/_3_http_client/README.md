# HttpClient

A modern HTTP client in the JDK (`java.net.http`) that replaces the old `HttpURLConnection`.
- Supports HTTP/1.1 and **HTTP/2**, and WebSocket
- **Sync** (`send`) and **async** (`sendAsync`, which returns a `CompletableFuture`)
- Immutable and thread-safe: create **one** client and reuse it

```java
HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
HttpRequest request = HttpRequest.newBuilder(URI.create("https://example.com"))
        .header("Accept", "application/json")
        .GET()                                    // or .POST(BodyPublishers.ofString(json))
        .build();

HttpResponse<String> resp = client.send(request, HttpResponse.BodyHandlers.ofString());      // sync
client.sendAsync(request, BodyHandlers.ofString()).thenApply(HttpResponse::body);            // async
```

In Spring apps you'd usually use `RestClient` / `WebClient` instead, but they can use this client
underneath.

Demo: `HttpClientDemo` starts a tiny local server, so it needs no internet.
