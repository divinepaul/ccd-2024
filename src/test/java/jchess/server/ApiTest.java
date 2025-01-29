package jchess.server;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.function.Predicate;

public abstract class ApiTest {
    private static final Gson GSON = new Gson();
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .connectTimeout(Duration.ofMillis(10_000))
            .build();
    private static final URI HTTP_HOST = URI.create("http://localhost:8080");
    private static final URI WS_HOST = URI.create("ws://localhost:8080");
    private static final String JSON_CONTENT = "application/json";

    protected String uniqueSuffix = "";

    /**
     * Skip the backend integration tests if the server is not currently running.
     */
    @BeforeEach
    void prelude() {
        skipIfServerIsDown();
        this.uniqueSuffix = String.valueOf(System.currentTimeMillis());
    }

    private void skipIfServerIsDown() {
        try {
            final HttpRequest request = HttpRequest.newBuilder(HTTP_HOST)
                    .build();

            final boolean serverIsRunning = CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
            Assumptions.assumeTrue(serverIsRunning, "Test aborted because server is not running.");
        } catch (final IOException | InterruptedException e) {
            e.printStackTrace();
            Assumptions.abort("Test aborted because server is not running.");
        }
    }

    <T> T testRequest(final RequestConfig requestConfig, final ExpectedResponse<T> expected) {
        final URI uri = HTTP_HOST.resolve(requestConfig.url());
        System.out.println(requestConfig.method() + " " + uri + ": " + requestConfig.body().map(JsonObject::toString).orElse(""));
        final HttpRequest request = HttpRequest.newBuilder(uri)
                .setHeader("Content-Type", JSON_CONTENT)
                .method(requestConfig.method().name(), requestConfig.method().bodyPublisher.apply(requestConfig.body()))
                .build();

        try {
            final HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("\t==> [" + response.statusCode() + "]: " + response.body());

            validateStatusCode(response.statusCode(), expected.statusCode());
            if (response.statusCode() != 200) {
                return null;
            }

            validateContentType(response.headers().firstValue("Content-Type"));

            return validateBody(response.body(), expected.bodyClass(), expected.predicates());

        } catch (final IOException | InterruptedException e) {
            Assertions.fail("Request \"" + requestConfig.method().name() + ": " + uri + "\" caused an exception.", e);
        }

        return null;
    }

    private static void validateStatusCode(final int actual, final int expected) {
        Assertions.assertEquals(expected, actual, getAssertionMessage("status code", expected, actual));
    }

    private static void validateContentType(final Optional<String> actual) {
        actual.ifPresentOrElse(contentType -> Assertions.assertEquals(JSON_CONTENT, contentType, getAssertionMessage("Content-Type", JSON_CONTENT, contentType)),
                () -> Assertions.fail(getAssertionMessage("Content-Type", JSON_CONTENT, "not present")));

    }

    private static <T> T validateBody(final String actual, final Class<T> responseClass, final List<Predicate<T>> predicates) {
        try {
            final T actualJson = GSON.fromJson(actual, responseClass);

            for (int i = 0; i < predicates.size(); i++) {
                Assertions.assertTrue(predicates.get(i).test(actualJson), getAssertionMessage("predicate #" + i, "true", "false"));
            }

            return actualJson;
        } catch (final JsonSyntaxException e) {
            Assertions.fail(getAssertionMessage("body", responseClass.getSimpleName(), actual), e);
            return null;
        }
    }

    private static String getAssertionMessage(final String attribute, final Object expected, final Object actual) {
        return String.format("Expected %s to be %s, but was %s.", attribute, expected, actual);
    }

    TestSocket openTestSocket(final String url) {
        final TestSocketListener listener = new TestSocketListener();

        final WebSocket socket = CLIENT.newWebSocketBuilder()
                .connectTimeout(Duration.ofMillis(1_000))
                .buildAsync(WS_HOST.resolve(url), listener)
                .join();


        Assertions.assertTrue(listener.isConnected(), getAssertionMessage("websocket", "connected", "not"));
        return new TestSocket(socket, listener);
    }

    static class TestSocket {
        private final WebSocket webSocket;
        private final TestSocketListener listener;

        TestSocket(final WebSocket webSocket, final TestSocketListener listener) {
            this.webSocket = webSocket;
            this.listener = listener;
        }

        Future<String> getNextMessage() {
            return this.listener.getNextMessage();
        }

        String getMessage() {
            return this.listener.message;
        }

        void onTestEnd() {
            this.webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Test complete.");
        }

        <T> T validateMessageBlocking(final Future<String> messageFuture, final Class<T> messageClass, final List<Predicate<T>> predicates) {
            try {
                final String message = messageFuture.get(2_000, TimeUnit.MILLISECONDS);
                return validateBody(message, messageClass, predicates);
            } catch (final InterruptedException | ExecutionException | TimeoutException e) {
                messageFuture.cancel(true);
                Assertions.fail("Test failed because websocket caused timeout.", e);
                return null;
            }
        }
    }

    static class TestSocketListener implements WebSocket.Listener {
        private StringBuilder messageBuilder = new StringBuilder();
        private String message;
        private boolean connected = false;
        private final List<CompletableFuture<String>> pendingFutures = new ArrayList<>();

        @Override
        public void onOpen(final WebSocket webSocket) {
            System.out.println("WS opened");
            this.connected = true;
            WebSocket.Listener.super.onOpen(webSocket);
        }

        @Override
        public CompletionStage<?> onText(final WebSocket webSocket, final CharSequence data, final boolean last) {
            messageBuilder.append(data);

            if (last) {
                this.message = messageBuilder.toString();
                System.out.println("WS text: " + message);
                messageBuilder = new StringBuilder();
                pendingFutures.forEach(future -> future.complete(message));
                pendingFutures.clear();
            }

            return WebSocket.Listener.super.onText(webSocket, data, last);
        }

        @Override
        public void onError(final WebSocket webSocket, final Throwable error) {
            System.out.println("WS error: " + error);
            WebSocket.Listener.super.onError(webSocket, error);
        }

        @Override
        public CompletionStage<?> onClose(final WebSocket webSocket, final int statusCode, final String reason) {
            System.out.println("WS closed: " + reason);
            return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
        }

        boolean isConnected() {
            return this.connected;
        }

        Future<String> getNextMessage() {
            final CompletableFuture<String> future = new CompletableFuture<>();
            pendingFutures.add(future);

            return future;
        }
    }

    public class EchoListener implements WebSocket.Listener {
        private boolean connected = false;
        private StringBuilder buffer = new StringBuilder();
        private String message = null;

        @Override
        public void onOpen(final WebSocket webSocket) {
            System.out.println("CONNECTED");
            connected = true;
            WebSocket.Listener.super.onOpen(webSocket);
        }

        @Override
        public CompletionStage<?> onText(final WebSocket webSocket, final CharSequence data, final boolean last) {
            System.out.println("Receiving Message -->");
            System.out.printf("onText received a data: %s%n", data);
            buffer.append(data);
            if (last) {
                message = buffer.toString();
                buffer = new StringBuilder();
            }
            return WebSocket.Listener.super.onText(webSocket, data, last);
        }

        public String getMessage() {
            return message;
        }

        @Override
        public void onError(final WebSocket webSocket, final Throwable error) {
            System.out.println("Error!" + webSocket.toString());
            WebSocket.Listener.super.onError(webSocket, error);
        }

        @Override
        public CompletionStage<?> onClose(final WebSocket webSocket, final int statusCode, final String reason) {
            System.out.println("CLOSING");
            connected = false;
            System.out.printf("Closed with status %d, and reason: %s%n", statusCode, reason);
            return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
        }

        public boolean isConnected() {
            return connected;
        }
    }
}
