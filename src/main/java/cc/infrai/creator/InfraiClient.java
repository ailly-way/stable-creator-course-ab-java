package cc.infrai.creator;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Small JDK-only client that keeps envelope handling in one place. */
public final class InfraiClient {
    private final String baseUrl;
    private final String apiKey;

    public InfraiClient(String baseUrl, String apiKey) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
    }

    public String get(String path) throws IOException {
        return request("GET", path, null);
    }

    private String request(String method, String path, String body) throws IOException {
        int attempt = 0;
        while (true) {
            URL url = URI.create(baseUrl + path).toURL();
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod(method);
            connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(20_000);
            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
            }
            int status = connection.getResponseCode();
            String response = new String((status >= 400 ? connection.getErrorStream() : connection.getInputStream()).readAllBytes(), StandardCharsets.UTF_8);
            boolean ok = response.contains("\"ok\":true") || response.contains("\"ok\": true");
            if (!ok) {
                String error = response.replaceAll(".*\"error\"\\s*:\\s*([^,}]+).*", "$1");
                if (status == 429 && attempt < 3) {
                    long wait = (1L << attempt) * 500L;
                    String retryAfter = connection.getHeaderField("Retry-After");
                    if (retryAfter != null) try { wait = Long.parseLong(retryAfter) * 1000L; } catch (NumberFormatException ignored) { }
                    try { Thread.sleep(wait); } catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
                    attempt++;
                    continue;
                }
                throw new InfraiException(status, error, response);
            }
            if (status >= 500) throw new IOException("Infrai transport failure: " + status);
            return response;
        }
    }

    public static final class InfraiException extends IOException {
        public final int status;
        public final String error;
        public InfraiException(int status, String error, String response) {
            super("Infrai request rejected (" + status + "): " + error);
            this.status = status;
            this.error = error;
        }
    }
}
