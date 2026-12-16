package software.ulpgc.attendance.scheduleclient.infrastructure.adapters;

import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public record HttpConnection(String url) {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    public String get(String path) {
        return send(HttpRequest.newBuilder(URI.create(url + path)).GET().build());
    }

    public String post(String path, String body) {
        return send(HttpRequest.newBuilder(URI.create(url + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build());
    }

    public static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String send(HttpRequest request) {
        HttpResponse<String> response = exchange(request);
        if (response.statusCode() >= 400) throw new IllegalArgumentException(messageOf(response.body()));
        return response.body();
    }

    private static HttpResponse<String> exchange(HttpRequest request) {
        try {
            return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not reach " + request.uri().getHost() + ":" + request.uri().getPort(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static String messageOf(String body) {
        try {
            return JsonParser.parseString(body).getAsJsonObject().get("message").getAsString();
        } catch (RuntimeException e) {
            return body;
        }
    }
}