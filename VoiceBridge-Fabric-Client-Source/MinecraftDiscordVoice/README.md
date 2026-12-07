# VoiceBridge Client — Fabric 1.21.11

This is a **client-only** Fabric mod. Install it only in your own Minecraft client; do not put it on a public server.

It listens to the Fabric client chat event and forwards messages from usernames listed in `config/voicebridge.json` to a WebSocket service on the same computer. That service is intended to be the Discord/TTS bot.

## Requirements

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.x or compatible
- Fabric API for 1.21.11
- Java 21
- Gradle (or IntelliJ IDEA with Gradle support)

## Build the mod

1. Open this folder in IntelliJ IDEA as a Gradle project.
2. Set the Gradle JVM and project SDK to Java 21.
3. Allow Gradle to download dependencies.
4. Run the Gradle task `build`.
5. The mod JAR will be created under `build/libs/voicebridge-client-1.0.0.jar` (there may also be a `-sources.jar`; do not install that one).

This source project does not include a prebuilt JAR. Build it locally so Gradle can resolve the exact Minecraft/Fabric dependencies for your environment.

## Install

1. Make sure your Minecraft launcher profile uses Fabric for Minecraft 1.21.11.
2. Press Win+R and enter `%appdata%\\.minecraft\\mods`.
3. Copy `voicebridge-client-1.0.0.jar` into that `mods` folder.
4. Launch the Fabric 1.21.11 profile.

The first launch creates:
`%appdata%\\.minecraft\\config\\voicebridge.json`

Edit it while Minecraft is closed:

```json
{
  "enabled": true,
  "websocketUri": "ws://127.0.0.1:8765",
  "sharedSecret": "REPLACE_WITH_A_LONG_RANDOM_SECRET",
  "maxMessageLength": 300,
  "players": [
    "YourMinecraftName",
    "FriendMinecraftName"
  ]
}
```

Replace the example names with the exact Minecraft usernames to read aloud. Restart Minecraft after changing the config.

## Bot connection contract

The client sends one JSON packet for each matching incoming chat message:

```json
{
  "type": "chat",
  "secret": "same-secret-as-config",
  "username": "PlayerName",
  "uuid": "player-uuid",
  "message": "Hello",
  "source": "minecraft-client"
}
```

The bot should listen on `127.0.0.1:8765` and reject packets with the wrong secret. The mod is configured for localhost because you said the bot will run on the same PC.

## Important limitations

- This uses Fabric's `ClientReceiveMessageEvents.CHAT`, which is for player chat with a sender profile. Server-specific chat formats, plugins, overlays, or custom chat implementations may not expose a sender through this event.
- It only forwards messages your client receives while the mod is running.
- It does not read private messages unless they are delivered as normal player chat with a sender profile.
- Only usernames in the allow-list are forwarded. The mod does not forward every player's chat by default.
- This starter mod forwards text only. The Discord bot and AI speech service are a separate component and must be running for voice playback.
- Use only where permitted by the server's rules and let participants know their chat may be relayed to Discord and an external speech provider.

## Troubleshooting

- `Could not connect`: start the local bot first and check that it listens on port 8765.
- No messages forwarded: check the exact username in `players`; some servers use custom chat systems that need a server-specific adapter.
- Mod fails to load: verify Minecraft 1.21.11, Fabric Loader, Fabric API, and Java 21 all match.
