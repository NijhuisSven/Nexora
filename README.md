# Nexora

A Minecraft plugin that hosts a Discord bot directly inside your server, enabling account linking between Discord and Minecraft with automatic role synchronization through LuckPerms.

Built for **Paper** and **Folia**.

---

## Features

- **In-game Discord linking** — Players run `/link` in Minecraft to get a one-time code, then use `/link <code>` on Discord to connect their accounts.
- **Unlink support** — Players can remove their link at any time with `/unlink`.
- **Automatic role sync** — Discord roles are mapped to LuckPerms groups. When a player has a specific Discord role, they automatically receive the corresponding in-game group.
- **Periodic sync** — Roles are re-synced every 60 seconds for all online players, keeping permissions up to date even when Discord roles change.
- **Join sync** — Roles are also synced when a linked player joins the server.
- **Folia support** — Fully compatible with both Paper and Folia servers.

## Requirements

- **Paper 1.21+** or **Folia 1.21+**
- **LuckPerms** (required)
- **MongoDB** database
- A **Discord bot** token ([create one here](https://discord.com/developers/applications))

## Setup

1. Drop the `Nexora.jar` into your server's `plugins/` folder.
2. Start the server once to generate `config.yml`.
3. Configure the file:

```yaml
database:
  # Option A: use a full connection string
  connection-string: "mongodb+srv://user:pass@cluster.mongodb.net"
  # Option B: leave connection-string empty and use individual fields
  host: "127.0.0.1"
  port: 27017
  username: "admin"
  password: "password"

discord:
  token: "YOUR_BOT_TOKEN_HERE"
  guild-id: 123456789012345678

role-sync:
  # Discord Role ID -> LuckPerms group name
  111111111111111111: "admin"
  222222222222222222: "moderator"
```

4. Restart the server.

## Commands

| Command | Description |
|---------|-------------|
| `/link` | Generates a 5-digit code to link your Discord account |
| `/unlink` | Removes the link between your Discord and Minecraft account |

### Discord

| Command | Description |
|---------|-------------|
| `/link <code>` | Links your Discord account using the code from in-game |

## How it works

```
Player runs /link in Minecraft
        │
        ▼
  Gets a 5-digit code (expires in 5 min)
        │
        ▼
Player runs /link <code> on Discord
        │
        ▼
  Accounts are linked in MongoDB
        │
        ▼
  Roles are synced via LuckPerms
  (on link, on join, every 60s)
```

## Role Sync

The `role-sync` section in `config.yml` maps **Discord role IDs** to **LuckPerms group names**. The sync is bidirectional in the sense that:

- If a player **has** a Discord role, the corresponding LuckPerms group is **added**.
- If a player **loses** a Discord role, the corresponding LuckPerms group is **removed**.

To get a Discord role ID, enable Developer Mode in Discord settings, then right-click a role and select "Copy Role ID".

## Building

```bash
./gradlew shadowJar
```

The output jar will be in `build/libs/`.

## Tech Stack

- **Paper API** — Minecraft server API
- **JDA** — Discord bot framework
- **LuckPerms API** — Permission/group management
- **MongoDB** (Reactive Streams) — Data storage
- **Lamp** — Command framework
- **Configurate** — YAML configuration

## License

All rights reserved.
