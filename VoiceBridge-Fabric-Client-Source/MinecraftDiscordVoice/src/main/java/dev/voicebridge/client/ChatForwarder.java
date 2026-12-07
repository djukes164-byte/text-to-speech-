package dev.voicebridge.client;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ChatForwarder {
    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static volatile WebSocket socket;
    private static final AtomicBoolean connecting = new AtomicBoolean(false);

    private ChatForwarder() {}

    public static void connect() {
        if (!BridgeConfig.CONFIG.enabled || !connecting.compareAndSet(false, true)) return;

        try {
            HTTP.newWebSocketBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .buildAsync(URI.create(BridgeConfig.CONFIG.websocketUri), new WebSocket.Listener() {
                        @Override
                        public void onOpen(WebSocket webSocket) {
                            socket = webSocket;
                            connecting.set(false);
                            VoiceBridgeClient.LOGGER.info("Connected to local VoiceBridge bot.");
                            webSocket.request(1);
                        }

                        @Override
                        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                            webSocket.request(1);
                            return null;
                        }

                        @Override
                        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                            socket = null;
                            connecting.set(false);
                            VoiceBridgeClient.LOGGER.warn("VoiceBridge connection closed: {}", reason);
                            return null;
                        }

                        @Override
                        public void onError(WebSocket webSocket, Throwable error) {
                            socket = null;
                            connecting.set(false);
                            VoiceBridgeClient.LOGGER.warn("VoiceBridge connection error: {}", error.getMessage());
                        }
                    }).exceptionally(error -> {
                        connecting.set(false);
                        VoiceBridgeClient.LOGGER.warn("Could not connect to VoiceBridge bot at {}: {}",
                                BridgeConfig.CONFIG.websocketUri, error.getMessage());
                        return null;
                    });
        } catch (Exception e) {
            connecting.set(false);
            VoiceBridgeClient.LOGGER.warn("Invalid VoiceBridge WebSocket address.", e);
        }
    }

    public static void forward(String username, String uuid, String message) {
        WebSocket current = socket;
        if (current == null) {
            connect();
            VoiceBridgeClient.LOGGER.debug("Not connected to VoiceBridge; message not forwarded.");
            return;
        }

        JsonObject packet = new JsonObject();
        packet.addProperty("type", "chat");
        packet.addProperty("secret", BridgeConfig.CONFIG.sharedSecret);
        packet.addProperty("username", username);
        packet.addProperty("uuid", uuid);
        packet.addProperty("message", message);
        packet.addProperty("source", "minecraft-client");

        current.sendText(GSON.toJson(packet), true).exceptionally(error -> {
            VoiceBridgeClient.LOGGER.warn("Failed to forward chat message: {}", error.getMessage());
            return null;
        });
    }
}
