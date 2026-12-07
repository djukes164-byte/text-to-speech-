package dev.voicebridge.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VoiceBridgeClient implements ClientModInitializer {
    public static final String MOD_ID = "voicebridge";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        BridgeConfig.load();
        ChatForwarder.connect();

        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
            if (!BridgeConfig.CONFIG.enabled || sender == null) {
                return;
            }

            String username = sender.getName();
            if (!BridgeConfig.isAllowed(username)) {
                return;
            }

            // Prefer the message text exposed by Fabric's client chat event.
            String text = message.getString().trim();
            if (text.isEmpty() || text.length() > BridgeConfig.CONFIG.maxMessageLength) {
                return;
            }

            ChatForwarder.forward(username, sender.getId().toString(), text);
        });

        LOGGER.info("VoiceBridge client initialised. Approved players: {}", BridgeConfig.CONFIG.players.size());
    }
}
