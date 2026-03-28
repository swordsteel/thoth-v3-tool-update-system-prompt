# 𓁟 Thoth Tool — Update System Prompt

A plugin tool that allows Thoth agents to dynamically modify their own system prompt during execution. This enables self-directed task management, progress tracking, and adaptive behavior without restarting the agent loop.

## Requirements

- Java 25+ (JDK)
- Thoth 0.1.0+ (with plugin system)

### 1. Configure Thoth

Add the tool to your `thoth.conf`:

```json
{
  ...,
  "tool": [
    {
      "name": "update-system-prompt",
      "version": "0.1.0-SNAPSHOT",
      "enabled": true
    },
    ...
  ]
}
```

### 2. Place the JAR

Copy `build/libs/update-system-prompt-0.1.0-SNAPSHOT.jar` into Thoth's plugin directory `providers/`.

## Usage

Once installed and configured, Thoth will automatically discover and load the Update System Prompt tool. You can verify it's active via Thoth's monitoring socket or logs.

## License

GNU General Public License v3.0 — see [LICENSE](LICENSE).
