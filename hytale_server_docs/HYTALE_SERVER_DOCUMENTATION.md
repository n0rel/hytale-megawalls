# Hytale Game Server - Complete Technical Documentation

## Executive Summary

This document provides comprehensive technical documentation for the **Hytale Game Server**, a decompiled multiplayer/singleplayer voxel game server developed by **Hypixel Studios**. The server is built with **Java 21** and employs a sophisticated **Entity Component System (ECS)** architecture with a plugin-based modular design.

The codebase contains **7,153 Java files** organized across 18 top-level packages, using **Netty** for networking with support for both TCP and QUIC protocols. The server runs at **30 TPS** (ticks per second) and listens on port **5520** by default.

---

## Server Metadata

| Property | Value |
|----------|-------|
| **Server Type** | Multiplayer/Singleplayer Voxel Game Server |
| **Developer** | Hypixel Studios |
| **Java Version** | 21 (Class file version 65.0) |
| **Total Classes** | 7,153 |
| **Network Protocol** | TCP + QUIC via Netty |
| **Default Port** | 5520 |
| **Config Format** | JSON/BSON |
| **Tick Rate** | 30 TPS (configurable) |
| **Key Dependencies** | Netty, BSON/MongoDB, Gson, Guava, FastUtil, Sentry |

---

## Architecture Diagram

```
                                    HYTALE SERVER ARCHITECTURE
    ================================================================================

                                      +-----------------+
                                      |   Main.java     |
                                      |  Entry Point    |
                                      +--------+--------+
                                               |
                                      +--------v--------+
                                      |  LateMain.java  |
                                      |  Bootstrapping  |
                                      +--------+--------+
                                               |
    +==========================================================================================+
    |                                   CORE SERVER LAYER                                      |
    +==========================================================================================+
    |                                                                                          |
    |  +------------------+     +------------------+     +------------------+                  |
    |  |  HytaleServer    |---->|   PluginManager  |---->|   EventBus       |                  |
    |  |  (Singleton)     |     |   (Extensions)   |     |   (Pub/Sub)      |                  |
    |  +--------+---------+     +------------------+     +------------------+                  |
    |           |                                                                              |
    |  +--------v---------+     +------------------+     +------------------+                  |
    |  |  ServerManager   |---->|   PacketHandler  |---->| CommandManager   |                  |
    |  |  (Networking)    |     |   (Protocol)     |     |   (Commands)     |                  |
    |  +------------------+     +------------------+     +------------------+                  |
    |                                                                                          |
    +==========================================================================================+
                                               |
    +==========================================================================================+
    |                                   NETWORKING LAYER                                       |
    +==========================================================================================+
    |                                                                                          |
    |  +------------------+     +------------------+     +------------------+                  |
    |  |  TCPTransport    |     |  QUICTransport   |     | RateLimitHandler |                  |
    |  +--------+---------+     +--------+---------+     +------------------+                  |
    |           |                        |                                                     |
    |           +----------+-------------+                                                     |
    |                      |                                                                   |
    |           +----------v-----------+                                                       |
    |           | HytaleChannelInit    |                                                       |
    |           | (Netty Pipeline)     |                                                       |
    |           +----------+-----------+                                                       |
    |                      |                                                                   |
    |  +-------------------+-------------------+-------------------+-------------------+       |
    |  |                   |                   |                   |                   |       |
    |  v                   v                   v                   v                   v       |
    |  InitialHandler  AuthHandler    SetupHandler    GameHandler   InventoryHandler  |       |
    |                                                                                          |
    +==========================================================================================+
                                               |
    +==========================================================================================+
    |                              ENTITY COMPONENT SYSTEM (ECS)                               |
    +==========================================================================================+
    |                                                                                          |
    |  +------------------+     +------------------+     +------------------+                  |
    |  |   Component      |     |   ComponentType  |     |   ArchetypeChunk |                  |
    |  |   (Data)         |     |   (Registry)     |     |   (Storage)      |                  |
    |  +------------------+     +------------------+     +------------------+                  |
    |                                                                                          |
    |  +------------------+     +------------------+     +------------------+                  |
    |  |   ISystem        |     |  TickingSystem   |     |   EcsEvent       |                  |
    |  |   (Logic)        |     |  (30 TPS Loop)   |     |   (Events)       |                  |
    |  +------------------+     +------------------+     +------------------+                  |
    |                                                                                          |
    +==========================================================================================+
                                               |
    +==========================================================================================+
    |                                   GAME SYSTEMS                                           |
    +==========================================================================================+
    |                                                                                          |
    |  UNIVERSE/WORLD           ENTITIES              COMBAT                INVENTORY         |
    |  +--------------+        +--------------+      +--------------+      +--------------+   |
    |  | Universe     |        | Player       |      | Damage       |      | Inventory    |   |
    |  | World        |        | LivingEntity |      | DamageCause  |      | ItemStack    |   |
    |  | ChunkColumn  |        | NPCEntity    |      | DamageSource |      | ItemContainer|   |
    |  | WorldChunk   |        | Projectile   |      | Knockback    |      | HotbarManager|   |
    |  | ChunkSection |        | Flock        |      | Combat AI    |      | WindowManager|   |
    |  +--------------+        +--------------+      +--------------+      +--------------+   |
    |                                                                                          |
    |  WORLD GENERATION         NPC SYSTEMS           INTERACTIONS         PHYSICS            |
    |  +--------------+        +--------------+      +--------------+      +--------------+   |
    |  | Biome        |        | NPCSystems   |      | Interaction  |      | Collision    |   |
    |  | Climate      |        | Navigation   |      | BlockTrack   |      | Hitbox       |   |
    |  | Density      |        | DecisionMkr  |      | Crafting     |      | Repulsion    |   |
    |  | Prefab       |        | StateTransit |      | Portals      |      | Velocity     |   |
    |  | Cave         |        | Blackboard   |      | Teleport     |      | Movement     |   |
    |  +--------------+        +--------------+      +--------------+      +--------------+   |
    |                                                                                          |
    +==========================================================================================+
                                               |
    +==========================================================================================+
    |                                   PERSISTENCE LAYER                                      |
    +==========================================================================================+
    |                                                                                          |
    |  +------------------+     +------------------+     +------------------+                  |
    |  | DataStoreProvider|     |  PlayerStorage   |     |   ChunkStore     |                  |
    |  | (BSON Files)     |     |  (Player Data)   |     |   (World Data)   |                  |
    |  +------------------+     +------------------+     +------------------+                  |
    |                                                                                          |
    +==========================================================================================+
                                               |
    +==========================================================================================+
    |                                   PROTOCOL LAYER (737 Packets)                           |
    +==========================================================================================+
    |                                                                                          |
    |  auth (9)    connection (7)   player (20)    entities (7)    world (35)                 |
    |  inventory (10)   interface (41)   buildertools (46)   asseteditor (72)                 |
    |  assets (46)   camera (4)   interaction (6)   machinima (4)   serveraccess (4)          |
    |  setup (16)   window (16)   worldmap (11)                                               |
    |                                                                                          |
    +==========================================================================================+
```

---

## Package Distribution

| Package | File Count | Percentage | Description |
|---------|------------|------------|-------------|
| `server/` | 3,807 | 53.2% | Core server implementation |
| `builtin/` | 1,757 | 24.6% | Built-in game modules and features |
| `protocol/` | 737 | 10.3% | Network protocol packets |
| `procedurallib/` | 257 | 3.6% | Procedural generation library |
| `codec/` | 165 | 2.3% | Serialization/deserialization |
| `component/` | 106 | 1.5% | ECS component framework |
| `math/` | 95 | 1.3% | Mathematical utilities |
| `common/` | 62 | 0.9% | Shared utilities |
| `assetstore/` | 52 | 0.7% | Asset management |
| `function/` | 34 | 0.5% | Functional interfaces |
| `event/` | 23 | 0.3% | Event system core |
| `logger/` | 17 | 0.2% | Logging infrastructure |
| `metrics/` | 15 | 0.2% | Performance metrics |
| `sneakythrow/` | 10 | 0.1% | Exception utilities |
| `storage/` | 7 | 0.1% | Storage abstractions |
| `plugin/` | 3 | 0.04% | Plugin early loading |
| `registry/` | 3 | 0.04% | Registry utilities |
| `unsafe/` | 1 | 0.01% | Unsafe memory operations |
| *Root* | 2 | 0.03% | Entry points (Main, LateMain) |
| **Total** | **7,153** | **100%** | |

---

## Package Hierarchy (Top 50 by File Count)

| Rank | Package Path | Files | System Category |
|------|-------------|-------|-----------------|
| 1 | `protocol` | 371 | Protocol Base |
| 2 | `procedurallib/json` | 74 | JSON Utilities |
| 3 | `server/npc/systems` | 72 | NPC Systems |
| 4 | `server/core/modules/entity/damage` | 72 | Damage System |
| 5 | `protocol/packets/asseteditor` | 72 | Asset Editor Packets |
| 6 | `builtin/hytalegenerator/assets/density` | 71 | World Gen Density |
| 7 | `builtin/hytalegenerator/density/nodes` | 69 | Density Nodes |
| 8 | `server/core/modules/entity/system` | 62 | Entity Systems |
| 9 | `server/core/command/system/arguments/types` | 62 | Command Argument Types |
| 10 | `builtin/buildertools/commands` | 62 | Builder Tool Commands |
| 11 | `server/npc/asset/builder/validators` | 58 | NPC Asset Validators |
| 12 | `server/core/modules/entity/player` | 57 | Player Module |
| 13 | `server/npc/asset/builder` | 51 | NPC Asset Builder |
| 14 | `server/npc/commands` | 50 | NPC Commands |
| 15 | `procedurallib/property` | 47 | Property System |
| 16 | `protocol/packets/buildertools` | 46 | Builder Tools Packets |
| 17 | `protocol/packets/assets` | 46 | Asset Packets |
| 18 | `protocol/packets/interface_` | 41 | Interface Packets |
| 19 | `procedurallib/logic` | 40 | Logic Processing |
| 20 | `server/core/asset/type/blocktype/config` | 38 | Block Type Config |
| 21 | `server/core/modules/interaction/interaction/config/client` | 36 | Client Interaction Config |
| 22 | `protocol/packets/world` | 35 | World Packets |
| 23 | `server/npc/corecomponents/world` | 34 | NPC World Components |
| 24 | `server/core/modules/interaction/interaction/config/server` | 32 | Server Interaction Config |
| 25 | `server/core/asset/type/item/config` | 32 | Item Config |
| 26 | `component` | 32 | ECS Core |
| 27 | `server/core/modules/collision` | 30 | Collision System |
| 28 | `server/worldgen/loader/container` | 29 | World Gen Loaders |
| 29 | `server/core/auth` | 28 | Authentication |
| 30 | `server/core/modules/entity/component` | 27 | Entity Components |
| 31 | `codec/validation/validator` | 27 | Validation |
| 32 | `builtin/mounts` | 27 | Mounts System |
| 33 | `server/core/modules/entity` | 26 | Entity Module |
| 34 | `common/util` | 26 | Common Utilities |
| 35 | `builtin/buildertools` | 26 | Builder Tools Core |
| 36 | `server/worldgen/loader/cave` | 25 | Cave Generation |
| 37 | `server/npc/corecomponents/world/builders` | 25 | NPC World Builders |
| 38 | `server/npc/corecomponents/utility/builders` | 25 | NPC Utility Builders |
| 39 | `codec/schema/metadata/ui` | 25 | UI Schema |
| 40 | `builtin/path/commands` | 25 | Pathfinding Commands |
| 41 | `server/npc/util` | 24 | NPC Utilities |
| 42 | `server/npc/corecomponents/movement` | 24 | NPC Movement |
| 43 | `server/core/util` | 24 | Core Utilities |
| 44 | `server/core/entity` | 24 | Entity Core |
| 45 | `procedurallib/condition` | 24 | Conditions |
| 46 | `assetstore` | 24 | Asset Store |
| 47 | `server/worldgen/container` | 23 | World Gen Containers |
| 48 | `server/npc/corecomponents/utility` | 23 | NPC Utilities |
| 49 | `server/core` | 23 | Core Root |
| 50 | `event` | 23 | Event System |

---

# CLASS REFERENCE

This section provides a complete listing of all 7,153 classes organized by system/package.

---

## 1. ROOT LEVEL (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Main` | class | Primary entry point - initializes class loaders and delegates to LateMain |
| `LateMain` | class | Secondary bootstrapping - initializes HytaleServer singleton |

---

## 2. SERVER PACKAGE (3,807 classes)

The `server` package contains the core server implementation split into four major subsystems:
- `server/core/` - Core server infrastructure (2,272 classes)
- `server/npc/` - NPC behavior and AI systems (956 classes)
- `server/worldgen/` - World generation (387 classes)
- `server/spawning/` - Entity spawning systems (138 classes)
- `server/flock/` - Flocking behavior (53 classes)
- `server/migrations/` - Data migrations (1 class)

### 2.1 SERVER/CORE (2,272 classes)

#### 2.1.1 Core Root (23 classes)
| Class | Type | Description |
|-------|------|-------------|
| `HytaleServer` | class | Main server singleton - coordinates all systems |
| `HytaleServerConfig` | class | Server configuration (v3) with nested configs |
| `HytaleServerConfig$ConnectionTimeouts` | class | Connection timeout settings |
| `HytaleServerConfig$RateLimitConfig` | class | Rate limiting configuration |
| `Options` | class | CLI argument parsing |
| `Constants` | class | Server constants and defaults |
| `ShutdownReason` | enum | Shutdown cause enumeration |
| `ServerRuntimeException` | class | Server runtime exception |
| `ServerState` | enum | Server lifecycle states |
| `GameMode` | enum | Player game modes (Creative/Survival/etc.) |
| ... | ... | ... |

#### 2.1.2 Networking - server/core/io (12 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ServerManager` | class | Network listener management |
| `PacketHandler` | class | Base packet handler with channel management |
| `Connection` | interface | Network connection interface |
| `ConnectionImpl` | class | Connection implementation |
| `PacketEncoder` | class | Packet serialization |
| `PacketDecoder` | class | Packet deserialization |
| ... | ... | ... |

#### 2.1.3 Netty Pipeline - server/core/io/netty (12 classes)
| Class | Type | Description |
|-------|------|-------------|
| `HytaleChannelInitializer` | class | Netty channel pipeline setup |
| `NettyUtil` | class | Netty utilities |
| `RateLimitHandler` | class | Rate limiting Netty handler |
| `LatencySimulationHandler` | class | Debug latency simulation |
| `CompressionHandler` | class | Packet compression |
| ... | ... | ... |

#### 2.1.4 Transport - server/core/io/transport (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Transport` | interface | Transport abstraction |
| `TCPTransport` | class | TCP transport implementation |
| `QUICTransport` | class | QUIC transport implementation |
| `TransportConfig` | class | Transport configuration |
| ... | ... | ... |

#### 2.1.5 Packet Handlers - server/core/io/handlers (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `IPacketHandler` | interface | Packet handler interface |
| `InitialPacketHandler` | class | Initial connection handler |
| ... | ... | ... |

#### 2.1.6 Login Handlers - server/core/io/handlers/login (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AuthenticationPacketHandler` | class | Authentication flow handler |
| `PasswordPacketHandler` | class | Password authentication |
| `HandshakeHandler` | class | Handshake processing |
| ... | ... | ... |

#### 2.1.7 Game Handlers - server/core/io/handlers/game (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `GamePacketHandler` | class | Main game packet processing |
| `InventoryPacketHandler` | class | Inventory packet handling |
| ... | ... | ... |

#### 2.1.8 Authentication - server/core/auth (28 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ServerAuthManager` | class | Authentication manager |
| `SessionServiceClient` | class | Session service communication |
| `JWTValidator` | class | JWT token validation |
| `PlayerAuthentication` | class | Player auth state |
| `AuthToken` | class | Authentication token |
| `AuthResult` | enum | Authentication result |
| ... | ... | ... |

#### 2.1.9 OAuth - server/core/auth/oauth (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `OAuthProvider` | interface | OAuth provider interface |
| `OAuthConfig` | class | OAuth configuration |
| ... | ... | ... |

#### 2.1.10 Universe - server/core/universe (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Universe` | class | Multi-world management singleton |
| `UniverseConfig` | class | Universe configuration |
| ... | ... | ... |

#### 2.1.11 Universe/World - server/core/universe/world (22 classes)
| Class | Type | Description |
|-------|------|-------------|
| `World` | class | Single world instance |
| `WorldConfig` | class | World configuration |
| `WorldInfo` | class | World metadata |
| `WorldLoader` | class | World loading logic |
| `WorldSaver` | class | World persistence |
| ... | ... | ... |

#### 2.1.12 Chunk System - server/core/universe/world/chunk (15 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ChunkColumn` | class | Vertical column of chunks |
| `WorldChunk` | class | Single chunk instance |
| `BlockChunk` | class | Block data storage |
| `ChunkState` | enum | Chunk loading states |
| `ChunkLoader` | class | Chunk loading logic |
| ... | ... | ... |

#### 2.1.13 Chunk Sections - server/core/universe/world/chunk/section (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ChunkSection` | class | 16x16x16 block section |
| `SectionData` | class | Section block data |
| ... | ... | ... |

#### 2.1.14 Chunk Palette - server/core/universe/world/chunk/section/palette (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Palette` | interface | Block palette abstraction |
| `ArrayPalette` | class | Array-based palette |
| `HashPalette` | class | Hash-based palette |
| ... | ... | ... |

#### 2.1.15 Chunk Storage - server/core/universe/world/storage (14 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ChunkStore` | class | Chunk persistence |
| `ChunkStoreProvider` | interface | Storage provider interface |
| `RegionFile` | class | Region file format |
| ... | ... | ... |

#### 2.1.16 World Gen Provider - server/core/universe/world/worldgen (12 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WorldGenerator` | interface | World generator interface |
| `WorldGenConfig` | class | Generation configuration |
| ... | ... | ... |

#### 2.1.17 World Map - server/core/universe/world/worldmap (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WorldMap` | class | World map data |
| `WorldMapMarker` | class | Map markers |
| ... | ... | ... |

#### 2.1.18 Connected Blocks - server/core/universe/world/connectedblocks (19 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ConnectedBlockManager` | class | Connected block state management |
| `ConnectedBlockType` | interface | Connected block type |
| ... | ... | ... |

#### 2.1.19 World Events - server/core/universe/world/events (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WorldEvent` | class | World event base |
| `BlockChangeEvent` | class | Block modification event |
| ... | ... | ... |

#### 2.1.20 Lighting - server/core/universe/world/lighting (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `LightEngine` | class | Lighting calculation |
| `LightData` | class | Light level storage |
| ... | ... | ... |

#### 2.1.21 Player Data - server/core/universe/playerdata (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PlayerStorage` | class | Player data persistence |
| `PlayerData` | class | Player save data |
| ... | ... | ... |

#### 2.1.22 Data Store - server/core/universe/datastore (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `DataStoreProvider` | interface | Data store abstraction |
| `DiskDataStoreProvider` | class | Disk-based storage |
| `MemoryDataStoreProvider` | class | In-memory storage |
| ... | ... | ... |

#### 2.1.23 Entity Core - server/core/entity (24 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Entity` | class | Base entity class |
| `LivingEntity` | class | Living entity with health |
| `EntityManager` | class | Entity lifecycle management |
| `EntityFactory` | class | Entity creation |
| `EntityType` | class | Entity type definition |
| ... | ... | ... |

#### 2.1.24 Player Entity - server/core/entity/entities/player (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Player` | class | Player entity implementation |
| `PlayerConnection` | class | Player network connection |
| ... | ... | ... |

#### 2.1.25 Player Windows - server/core/entity/entities/player/windows (11 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WindowManager` | class | UI window management |
| `Window` | class | UI window base |
| ... | ... | ... |

#### 2.1.26 Player Pages - server/core/entity/entities/player/pages (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PageManager` | class | Page navigation |
| `Page` | class | UI page base |
| ... | ... | ... |

#### 2.1.27 Player Movement - server/core/entity/entities/player/movement (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `MovementHandler` | class | Player movement processing |
| `MovementValidator` | class | Movement validation |
| ... | ... | ... |

#### 2.1.28 Player Data - server/core/entity/entities/player/data (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PlayerDataComponent` | class | Player data storage |
| ... | ... | ... |

#### 2.1.29 Entity Movement - server/core/entity/movement (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `MovementController` | class | Entity movement control |
| ... | ... | ... |

#### 2.1.30 Entity Knockback - server/core/entity/knockback (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `KnockbackHandler` | class | Knockback calculation |
| ... | ... | ... |

#### 2.1.31 Entity Effects - server/core/entity/effect (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `EntityEffect` | class | Status effect base |
| ... | ... | ... |

#### 2.1.32 Entity Reference - server/core/entity/reference (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `EntityRef` | class | Weak entity reference |
| ... | ... | ... |

#### 2.1.33 Nameplate - server/core/entity/nameplate (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Nameplate` | class | Entity nameplate |
| ... | ... | ... |

#### 2.1.34 Inventory Core - server/core/inventory (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Inventory` | class | Inventory management |
| `ItemStack` | class | Item stack representation |
| `HotbarManager` | class | Hotbar management |
| ... | ... | ... |

#### 2.1.35 Inventory Container - server/core/inventory/container (19 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ItemContainer` | class | Item container base |
| `SlotContainer` | class | Slotted container |
| ... | ... | ... |

#### 2.1.36 Container Filters - server/core/inventory/container/filter (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ItemFilter` | interface | Item filtering |
| ... | ... | ... |

#### 2.1.37 Inventory Transactions - server/core/inventory/transaction (16 classes)
| Class | Type | Description |
|-------|------|-------------|
| `InventoryTransaction` | class | Inventory transaction |
| `TransactionManager` | class | Transaction processing |
| ... | ... | ... |

#### 2.1.38 Command System - server/core/command/system (16 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CommandManager` | class | Command registration and dispatch |
| `AbstractCommand` | class | Command base class |
| `CommandContext` | class | Command execution context |
| `CommandSender` | interface | Command sender interface |
| ... | ... | ... |

#### 2.1.39 Command Arguments - server/core/command/system/arguments/types (62 classes)
| Class | Type | Description |
|-------|------|-------------|
| `IntegerArgument` | class | Integer argument type |
| `StringArgument` | class | String argument type |
| `PlayerArgument` | class | Player argument type |
| `WorldArgument` | class | World argument type |
| `BlockTypeArgument` | class | Block type argument |
| `ItemArgument` | class | Item argument type |
| `PositionArgument` | class | Position argument type |
| ... | ... | ... |

#### 2.1.40 Base Commands - server/core/command/system/basecommands (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BaseCommand` | class | Base command utilities |
| ... | ... | ... |

#### 2.1.41 Command Pages - server/core/command/system/pages (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CommandPageManager` | class | Paginated command output |
| ... | ... | ... |

#### 2.1.42 Player Commands - server/core/command/commands/player (23 classes)
| Class | Type | Description |
|-------|------|-------------|
| `GameModeCommand` | class | Game mode switching |
| `TeleportCommand` | class | Player teleportation |
| `GiveCommand` | class | Give items to player |
| `KillCommand` | class | Kill entities |
| ... | ... | ... |

#### 2.1.43 Debug Commands - server/core/command/commands/debug (20 classes)
| Class | Type | Description |
|-------|------|-------------|
| `DebugCommand` | class | Debug utilities |
| `ProfileCommand` | class | Performance profiling |
| ... | ... | ... |

#### 2.1.44 World Commands - server/core/command/commands/world (1 class)
| Class | Type | Description |
|-------|------|-------------|
| `WorldCommand` | class | World management commands |

#### 2.1.45 Server Commands - server/core/command/commands/server (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `StopCommand` | class | Server shutdown |
| `ReloadCommand` | class | Config reload |
| ... | ... | ... |

#### 2.1.46 Auth Commands - server/core/command/commands/server/auth (16 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BanCommand` | class | Player banning |
| `KickCommand` | class | Player kicking |
| `WhitelistCommand` | class | Whitelist management |
| ... | ... | ... |

#### 2.1.47 Utility Commands - server/core/command/commands/utility (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `HelpCommand` | class | Help display |
| ... | ... | ... |

#### 2.1.48 Plugin System - server/core/plugin (12 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PluginManager` | class | Plugin lifecycle management |
| `PluginBase` | class | Plugin base class |
| `PluginClassLoader` | class | Isolated class loading |
| `PluginConfig` | class | Plugin configuration |
| `PluginInfo` | class | Plugin metadata |
| ... | ... | ... |

#### 2.1.49 Plugin Commands - server/core/plugin/commands (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PluginCommand` | class | Plugin management commands |
| ... | ... | ... |

#### 2.1.50 Plugin Registry - server/core/plugin/registry (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PluginRegistry` | class | Plugin registration |
| ... | ... | ... |

#### 2.1.51 Permissions - server/core/permissions (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PermissionsModule` | class | Permission system |
| `PermissionHolder` | interface | Permission holder interface |
| `Permission` | class | Permission definition |
| ... | ... | ... |

#### 2.1.52 Permissions Commands - server/core/permissions/commands (14 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PermissionCommand` | class | Permission management |
| `OpCommand` | class | Operator management |
| ... | ... | ... |

#### 2.1.53 Events - server/core/event/events (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ServerEvent` | class | Server event base |
| ... | ... | ... |

#### 2.1.54 ECS Events - server/core/event/events/ecs (17 classes)
| Class | Type | Description |
|-------|------|-------------|
| `EntitySpawnEvent` | class | Entity spawn event |
| `EntityDespawnEvent` | class | Entity despawn event |
| ... | ... | ... |

#### 2.1.55 Player Events - server/core/event/events/player (15 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PlayerJoinEvent` | class | Player join event |
| `PlayerQuitEvent` | class | Player quit event |
| `PlayerChatEvent` | class | Chat event |
| `PlayerMoveEvent` | class | Movement event |
| ... | ... | ... |

#### 2.1.56 Entity Events - server/core/event/events/entity (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `EntityEvent` | class | Entity event base |
| ... | ... | ... |

#### 2.1.57 Permission Events - server/core/event/events/permissions (11 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PermissionChangeEvent` | class | Permission change event |
| ... | ... | ... |

#### 2.1.58 Module: Entity (26 classes)
| Class | Type | Description |
|-------|------|-------------|
| `EntityModule` | class | Entity module coordinator |
| ... | ... | ... |

#### 2.1.59 Module: Entity System (62 classes)
| Class | Type | Description |
|-------|------|-------------|
| `EntitySystem` | class | Entity system base |
| `EntityTickSystem` | class | Entity tick processing |
| `EntitySyncSystem` | class | Entity synchronization |
| ... | ... | ... |

#### 2.1.60 Module: Entity Component (27 classes)
| Class | Type | Description |
|-------|------|-------------|
| `HealthComponent` | class | Entity health |
| `PositionComponent` | class | Entity position |
| `VelocityComponent` | class | Entity velocity |
| ... | ... | ... |

#### 2.1.61 Module: Entity Player (57 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PlayerModule` | class | Player-specific systems |
| ... | ... | ... |

#### 2.1.62 Module: Damage (72 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Damage` | class | Damage event (CancellableEcsEvent) |
| `DamageSystems` | class | Damage processing systems |
| `DamageCause` | enum | Damage cause types |
| `DamageModule` | class | Damage module coordinator |
| `DamageSource` | interface | Damage source interface |
| `EntitySource` | class | Entity-caused damage |
| `ProjectileSource` | class | Projectile-caused damage |
| `EnvironmentSource` | class | Environment damage (fall, lava, etc.) |
| `CommandSource` | class | Command-caused damage |
| ... | ... | ... |

#### 2.1.63 Module: Entity Tracker (20 classes)
| Class | Type | Description |
|-------|------|-------------|
| `EntityTracker` | class | Entity visibility tracking |
| ... | ... | ... |

#### 2.1.64 Module: Collision (30 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CollisionModule` | class | Collision detection |
| `CollisionBox` | class | Axis-aligned bounding box |
| `CollisionSystem` | class | Collision processing |
| ... | ... | ... |

#### 2.1.65 Module: Physics (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PhysicsModule` | class | Physics simulation |
| ... | ... | ... |

#### 2.1.66 Module: Interaction (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `InteractionModule` | class | Interaction handling |
| ... | ... | ... |

#### 2.1.67 Module: Entity Stats (18 classes)
| Class | Type | Description |
|-------|------|-------------|
| `EntityStatsModule` | class | Entity statistics |
| `StatModifier` | class | Stat modification |
| ... | ... | ... |

#### 2.1.68 Module: Time (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `TimeModule` | class | World time management |
| `DayNightCycle` | class | Day/night cycle |
| ... | ... | ... |

#### 2.1.69 Module: Block (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BlockModule` | class | Block interactions |
| ... | ... | ... |

#### 2.1.70 Module: Block Health (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BlockHealthModule` | class | Destructible blocks |
| ... | ... | ... |

#### 2.1.71 Module: Projectile (1 class)
| Class | Type | Description |
|-------|------|-------------|
| `ProjectileModule` | class | Projectile management |

#### 2.1.72 Module: Projectile Component (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Projectile` | class | Projectile component |
| ... | ... | ... |

#### 2.1.73 Module: Projectile Config (11 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ProjectileConfig` | class | Projectile configuration |
| ... | ... | ... |

#### 2.1.74 Module: Access Control (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AccessControlModule` | class | Access control |
| ... | ... | ... |

#### 2.1.75 Module: Entity UI (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `EntityUIModule` | class | Entity UI rendering |
| ... | ... | ... |

#### 2.1.76 Module: Singleplayer (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SingleplayerModule` | class | Singleplayer mode |
| ... | ... | ... |

#### 2.1.77 Module: Prefab Spawner (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PrefabSpawnerModule` | class | Prefab spawning |
| ... | ... | ... |

#### 2.1.78 Module: I18n (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `I18nModule` | class | Internationalization |
| ... | ... | ... |

#### 2.1.79 Module: Debug (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `DebugModule` | class | Debug utilities |
| ... | ... | ... |

#### 2.1.80 Module: Camera (1 class)
| Class | Type | Description |
|-------|------|-------------|
| `CameraModule` | class | Camera control |

#### 2.1.81 Module: Block Set (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BlockSetModule` | class | Block set management |
| ... | ... | ... |

#### 2.1.82 Module: Migrations (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `MigrationManager` | class | Data migration handling |
| ... | ... | ... |

#### 2.1.83 Prefab System (18 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PrefabManager` | class | Prefab management |
| `Prefab` | class | Structure prefab |
| ... | ... | ... |

#### 2.1.84 Prefab Selection (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Selection` | class | Block selection |
| ... | ... | ... |

#### 2.1.85 Prefab Buffer (14 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SelectionBuffer` | class | Selection buffer |
| ... | ... | ... |

#### 2.1.86 Selection Mask (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SelectionMask` | class | Selection masking |
| ... | ... | ... |

#### 2.1.87 UI System (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `UIManager` | class | UI management |
| ... | ... | ... |

#### 2.1.88 UI Browser (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `UIBrowser` | class | Web browser integration |
| ... | ... | ... |

#### 2.1.89 Cosmetics (20 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CosmeticsModule` | class | Cosmetic items |
| ... | ... | ... |

#### 2.1.90 Block Type (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BlockType` | class | Block type definition |
| ... | ... | ... |

#### 2.1.91 Meta System (14 classes)
| Class | Type | Description |
|-------|------|-------------|
| `MetaStore` | class | Metadata storage |
| ... | ... | ... |

#### 2.1.92 Console (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ServerConsole` | class | Console interface |
| ... | ... | ... |

#### 2.1.93 Receiver (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PacketReceiver` | interface | Packet receiving |
| ... | ... | ... |

#### 2.1.94 Codec (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ServerCodec` | class | Server serialization |
| ... | ... | ... |

#### 2.1.95 Registry (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ServerRegistry` | class | Server-side registry |
| ... | ... | ... |

#### 2.1.96 Task (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ServerTask` | class | Scheduled task |
| ... | ... | ... |

#### 2.1.97 Utility Classes (24 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ThreadUtil` | class | Threading utilities |
| `MathUtil` | class | Math utilities |
| `StringUtil` | class | String utilities |
| `IOUtil` | class | IO utilities |
| ... | ... | ... |

#### 2.1.98 Asset System (11 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AssetManager` | class | Asset loading and caching |
| `Asset` | class | Asset base class |
| ... | ... | ... |

#### 2.1.99 Asset Types - Block Type Config (38 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BlockTypeConfig` | class | Block configuration |
| `BlockProperties` | class | Block properties |
| `BlockBehavior` | class | Block behavior |
| ... | ... | ... |

#### 2.1.100 Asset Types - Item Config (32 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ItemConfig` | class | Item configuration |
| `WeaponConfig` | class | Weapon configuration |
| `ArmorConfig` | class | Armor configuration |
| `ToolConfig` | class | Tool configuration |
| ... | ... | ... |

#### 2.1.101 Asset Types - Gameplay (16 classes)
| Class | Type | Description |
|-------|------|-------------|
| `GameplayConfig` | class | Gameplay configuration |
| ... | ... | ... |

#### 2.1.102 Asset Types - Model Config (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ModelConfig` | class | Model configuration |
| ... | ... | ... |

#### 2.1.103 Asset Types - Particle Config (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ParticleConfig` | class | Particle configuration |
| ... | ... | ... |

#### 2.1.104 Asset Types - Weather Config (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WeatherConfig` | class | Weather configuration |
| ... | ... | ... |

#### 2.1.105 Asset Common (18 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CommonAsset` | class | Common asset utilities |
| ... | ... | ... |

#### 2.1.106 Asset Monitor (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AssetMonitor` | class | Asset change monitoring |
| ... | ... | ... |

---

### 2.2 SERVER/NPC (956 classes)

The NPC subsystem implements sophisticated AI behavior using:
- Decision makers and state machines
- Blackboard architecture for knowledge sharing
- Navigation and pathfinding
- Sensor systems for perception
- Combat evaluation

#### 2.2.1 NPC Root (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCManager` | class | NPC lifecycle management |
| `NPCEntity` | class | NPC entity base |
| ... | ... | ... |

#### 2.2.2 NPC Systems (72 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCTickSystem` | class | NPC tick processing |
| `NPCBehaviorSystem` | class | Behavior execution |
| `NPCNavigationSystem` | class | Navigation processing |
| `NPCSensorSystem` | class | Sensor processing |
| `NPCCombatSystem` | class | Combat behavior |
| ... | ... | ... |

#### 2.2.3 NPC Commands (50 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCSpawnCommand` | class | Spawn NPCs |
| `NPCDebugCommand` | class | NPC debugging |
| ... | ... | ... |

#### 2.2.4 NPC Utilities (24 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCUtil` | class | NPC utilities |
| ... | ... | ... |

#### 2.2.5 NPC Expressions (20 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Expression` | class | Behavior expressions |
| `ExpressionCompiler` | class | Expression compilation |
| ... | ... | ... |

#### 2.2.6 NPC Asset Builder (51 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCAssetBuilder` | class | NPC asset construction |
| ... | ... | ... |

#### 2.2.7 NPC Asset Validators (58 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCValidator` | interface | NPC validation |
| ... | ... | ... |

#### 2.2.8 NPC Core Components (15 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCComponent` | class | NPC component base |
| ... | ... | ... |

#### 2.2.9 NPC World Components (34 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCWorldComponent` | class | World-aware components |
| ... | ... | ... |

#### 2.2.10 NPC Movement Components (24 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCMovementComponent` | class | Movement components |
| ... | ... | ... |

#### 2.2.11 NPC Entity Components (16 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCEntityComponent` | class | Entity components |
| ... | ... | ... |

#### 2.2.12 NPC Entity Filters (22 classes)
| Class | Type | Description |
|-------|------|-------------|
| `EntityFilter` | interface | Entity filtering |
| ... | ... | ... |

#### 2.2.13 NPC Combat Components (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCCombatComponent` | class | Combat components |
| ... | ... | ... |

#### 2.2.14 NPC Timer Components (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCTimerComponent` | class | Timer components |
| ... | ... | ... |

#### 2.2.15 NPC Lifecycle Components (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCLifecycleComponent` | class | Lifecycle components |
| ... | ... | ... |

#### 2.2.16 NPC State Machine (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `StateMachine` | class | State machine |
| `State` | class | State definition |
| ... | ... | ... |

#### 2.2.17 NPC State Transition (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `StateTransition` | class | State transitions |
| ... | ... | ... |

#### 2.2.18 NPC Decision Maker (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `DecisionMaker` | class | Decision making |
| ... | ... | ... |

#### 2.2.19 NPC Decision Conditions (13 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Condition` | interface | Decision condition |
| ... | ... | ... |

#### 2.2.20 NPC Blackboard (1 class)
| Class | Type | Description |
|-------|------|-------------|
| `Blackboard` | class | Knowledge blackboard |

#### 2.2.21 NPC Blackboard Views (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BlackboardView` | interface | Blackboard view |
| `CombatView` | class | Combat knowledge view |
| `AttitudeView` | class | Attitude view |
| `EventView` | class | Event view |
| ... | ... | ... |

#### 2.2.22 NPC Navigation (14 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NavigationSystem` | class | Pathfinding |
| `NavMesh` | class | Navigation mesh |
| `PathFinder` | class | Path calculation |
| ... | ... | ... |

#### 2.2.23 NPC Movement Controllers (15 classes)
| Class | Type | Description |
|-------|------|-------------|
| `MovementController` | class | Movement control |
| ... | ... | ... |

#### 2.2.24 NPC Steering Forces (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SteeringForce` | class | Steering behavior |
| ... | ... | ... |

#### 2.2.25 NPC Sensor Info (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SensorInfo` | class | Sensor data |
| ... | ... | ... |

#### 2.2.26 NPC Instructions (11 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCInstruction` | class | NPC instructions |
| ... | ... | ... |

#### 2.2.27 NPC Interactions (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCInteraction` | class | NPC interactions |
| ... | ... | ... |

#### 2.2.28 NPC Role System (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCRole` | class | NPC roles |
| ... | ... | ... |

#### 2.2.29 NPC Value Store (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ValueStore` | class | Value storage |
| ... | ... | ... |

#### 2.2.30 NPC Messaging (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCMessage` | class | NPC messaging |
| ... | ... | ... |

#### 2.2.31 NPC Storage (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCStorage` | class | NPC persistence |
| ... | ... | ... |

#### 2.2.32 NPC Config (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCConfig` | class | NPC configuration |
| ... | ... | ... |

#### 2.2.33 NPC Entities (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCEntityType` | class | NPC entity type |
| ... | ... | ... |

#### 2.2.34 NPC Pages (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCPage` | class | NPC UI pages |
| ... | ... | ... |

---

### 2.3 SERVER/WORLDGEN (387 classes)

World generation subsystem implementing:
- Biome-based terrain generation
- Climate systems
- Cave generation
- Prefab placement
- Zone management

#### 2.3.1 World Gen Root (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WorldGenerator` | class | Main world generator |
| ... | ... | ... |

#### 2.3.2 Biome System (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Biome` | class | Biome definition |
| `BiomeProvider` | class | Biome selection |
| ... | ... | ... |

#### 2.3.3 Climate System (18 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Climate` | class | Climate data |
| `ClimateProvider` | class | Climate generation |
| `Temperature` | class | Temperature data |
| `Humidity` | class | Humidity data |
| ... | ... | ... |

#### 2.3.4 Cave Generation (19 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CaveGenerator` | class | Cave generation |
| `CaveShape` | class | Cave shapes |
| ... | ... | ... |

#### 2.3.5 Cave Shapes (20 classes)
| Class | Type | Description |
|-------|------|-------------|
| `TunnelShape` | class | Tunnel generation |
| `CavernShape` | class | Cavern generation |
| ... | ... | ... |

#### 2.3.6 Prefab System (13 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WorldPrefab` | class | World prefabs |
| `PrefabPlacer` | class | Prefab placement |
| ... | ... | ... |

#### 2.3.7 Zone System (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Zone` | class | World zones |
| `ZoneProvider` | class | Zone generation |
| ... | ... | ... |

#### 2.3.8 Chunk Generation (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ChunkGenerator` | class | Chunk generation |
| ... | ... | ... |

#### 2.3.9 Container System (23 classes)
| Class | Type | Description |
|-------|------|-------------|
| `GeneratorContainer` | class | Generator containers |
| ... | ... | ... |

#### 2.3.10 Loaders (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WorldGenLoader` | class | World gen asset loading |
| ... | ... | ... |

#### 2.3.11 Loader/Biome (18 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BiomeLoader` | class | Biome loading |
| ... | ... | ... |

#### 2.3.12 Loader/Climate (21 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ClimateLoader` | class | Climate loading |
| ... | ... | ... |

#### 2.3.13 Loader/Cave (25 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CaveLoader` | class | Cave loading |
| ... | ... | ... |

#### 2.3.14 Loader/Container (29 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ContainerLoader` | class | Container loading |
| ... | ... | ... |

#### 2.3.15 Loader/Zone (12 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ZoneLoader` | class | Zone loading |
| ... | ... | ... |

#### 2.3.16 Loader/Context (12 classes)
| Class | Type | Description |
|-------|------|-------------|
| `LoaderContext` | class | Loading context |
| ... | ... | ... |

#### 2.3.17 Loader/Prefab (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PrefabLoader` | class | Prefab loading |
| ... | ... | ... |

#### 2.3.18 Loader/Util (11 classes)
| Class | Type | Description |
|-------|------|-------------|
| `LoaderUtil` | class | Loader utilities |
| ... | ... | ... |

#### 2.3.19 Utilities (12 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WorldGenUtil` | class | World gen utilities |
| ... | ... | ... |

#### 2.3.20 Cache System (18 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WorldGenCache` | class | Generation caching |
| ... | ... | ... |

#### 2.3.21 Zoom System (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ZoomLayer` | class | Zoom interpolation |
| ... | ... | ... |

#### 2.3.22 Map System (1 class)
| Class | Type | Description |
|-------|------|-------------|
| `WorldGenMap` | class | Generation maps |

#### 2.3.23 Benchmark (1 class)
| Class | Type | Description |
|-------|------|-------------|
| `WorldGenBenchmark` | class | Performance benchmarks |

---

### 2.4 SERVER/SPAWNING (138 classes)

Entity spawning system with:
- Spawn rules and conditions
- Suppression zones
- Spawn markers
- Controllers

#### 2.4.1 Spawning Root (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SpawnManager` | class | Spawn management |
| `SpawnRule` | class | Spawn rules |
| ... | ... | ... |

#### 2.4.2 Spawning Commands (16 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SpawnCommand` | class | Spawn commands |
| ... | ... | ... |

#### 2.4.3 Spawn Markers (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SpawnMarker` | class | Spawn markers |
| ... | ... | ... |

#### 2.4.4 Beacons (11 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SpawnBeacon` | class | Spawn beacons |
| ... | ... | ... |

#### 2.4.5 Suppression (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SpawnSuppression` | class | Spawn suppression |
| ... | ... | ... |

#### 2.4.6 Controllers (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SpawnController` | class | Spawn control |
| ... | ... | ... |

#### 2.4.7 Local Spawning (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `LocalSpawner` | class | Local spawning |
| ... | ... | ... |

#### 2.4.8 World Systems (12 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WorldSpawnSystem` | class | World spawn system |
| ... | ... | ... |

#### 2.4.9 Block States (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SpawnBlockState` | class | Block state spawning |
| ... | ... | ... |

#### 2.4.10 Utilities (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SpawnUtil` | class | Spawn utilities |
| ... | ... | ... |

---

### 2.5 SERVER/FLOCK (53 classes)

Flocking behavior simulation for group AI:

#### 2.5.1 Flock Root (22 classes)
| Class | Type | Description |
|-------|------|-------------|
| `FlockManager` | class | Flock management |
| `Flock` | class | Flock instance |
| `FlockMember` | class | Flock member |
| ... | ... | ... |

#### 2.5.2 Flock Core Components (12 classes)
| Class | Type | Description |
|-------|------|-------------|
| `FlockComponent` | class | Flock components |
| ... | ... | ... |

#### 2.5.3 Flock Commands (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `FlockCommand` | class | Flock commands |
| ... | ... | ... |

#### 2.5.4 Flock Config (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `FlockConfig` | class | Flock configuration |
| ... | ... | ... |

---

### 2.6 SERVER/MIGRATIONS (1 class)

| Class | Type | Description |
|-------|------|-------------|
| `ServerMigration` | class | Server data migrations |

---

## 3. BUILTIN PACKAGE (1,757 classes)

The `builtin` package contains game feature implementations:

### 3.1 Hytale Generator (683 classes)

Terrain generation system:

#### 3.1.1 Generator Root (12 classes)
| Class | Type | Description |
|-------|------|-------------|
| `HytaleGenerator` | class | Main terrain generator |
| ... | ... | ... |

#### 3.1.2 Density System (140 classes)
| Class | Type | Description |
|-------|------|-------------|
| `DensityFunction` | interface | Density calculation |
| `DensityNode` | class | Density graph node |
| ... | ... | ... |

#### 3.1.3 Material Providers (19 classes)
| Class | Type | Description |
|-------|------|-------------|
| `MaterialProvider` | interface | Material selection |
| ... | ... | ... |

#### 3.1.4 Position Providers (17 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PositionProvider` | interface | Position generation |
| ... | ... | ... |

#### 3.1.5 Patterns (20 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Pattern` | class | Block patterns |
| ... | ... | ... |

#### 3.1.6 Props (17 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PropPlacer` | class | Prop placement |
| ... | ... | ... |

#### 3.1.7 Fields (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Field` | class | Value fields |
| ... | ... | ... |

#### 3.1.8 Biome (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BiomeGenerator` | class | Biome generation |
| ... | ... | ... |

#### 3.1.9 Scanners (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Scanner` | class | Terrain scanning |
| ... | ... | ... |

#### 3.1.10 Framework (18 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Framework` | class | Generator framework |
| ... | ... | ... |

#### 3.1.11 Data Structures (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `VoxelSpace` | class | Voxel storage |
| ... | ... | ... |

#### 3.1.12 Assets (200+ classes)
Density, pattern, material provider, and other asset definitions.

---

### 3.2 Builder Tools (280 classes)

Creative mode building tools:

#### 3.2.1 Builder Tools Root (26 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BuilderToolsModule` | class | Builder tools module |
| `BuilderTool` | class | Builder tool base |
| ... | ... | ... |

#### 3.2.2 Commands (62 classes)
| Class | Type | Description |
|-------|------|-------------|
| `FillCommand` | class | Fill blocks |
| `ReplaceCommand` | class | Replace blocks |
| `CopyCommand` | class | Copy selection |
| `PasteCommand` | class | Paste selection |
| `UndoCommand` | class | Undo operation |
| `RedoCommand` | class | Redo operation |
| ... | ... | ... |

#### 3.2.3 Scripted Brushes (23 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ScriptedBrush` | class | Scripted brush |
| ... | ... | ... |

#### 3.2.4 Brush Operations (50+ classes)
| Class | Type | Description |
|-------|------|-------------|
| `BrushOperation` | interface | Brush operation |
| `FillOperation` | class | Fill operation |
| `ReplaceOperation` | class | Replace operation |
| ... | ... | ... |

#### 3.2.5 Prefab Editor (16 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PrefabEditor` | class | Prefab editing |
| ... | ... | ... |

#### 3.2.6 Tool Operations (13 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ToolOperation` | interface | Tool operations |
| ... | ... | ... |

#### 3.2.7 Snapshot System (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Snapshot` | class | World snapshots |
| ... | ... | ... |

#### 3.2.8 OBJ Import (14 classes)
| Class | Type | Description |
|-------|------|-------------|
| `OBJImporter` | class | OBJ model import |
| ... | ... | ... |

#### 3.2.9 Image Import (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ImageImporter` | class | Image import |
| ... | ... | ... |

#### 3.2.10 Prefab List (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PrefabList` | class | Prefab listing |
| ... | ... | ... |

#### 3.2.11 Utils (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BuilderUtil` | class | Builder utilities |
| ... | ... | ... |

---

### 3.3 Adventure (274 classes)

Adventure mode features:

#### 3.3.1 Objectives System (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ObjectiveManager` | class | Quest objectives |
| `Objective` | class | Objective definition |
| ... | ... | ... |

#### 3.3.2 Objective Commands (15 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ObjectiveCommand` | class | Objective commands |
| ... | ... | ... |

#### 3.3.3 Objective Config (30+ classes)
| Class | Type | Description |
|-------|------|-------------|
| `ObjectiveConfig` | class | Objective configuration |
| ... | ... | ... |

#### 3.3.4 Objective Tasks (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ObjectiveTask` | class | Task tracking |
| ... | ... | ... |

#### 3.3.5 Shop System (18 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Shop` | class | Shop system |
| `Barter` | class | Barter trading |
| ... | ... | ... |

#### 3.3.6 Farming (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `FarmingSystem` | class | Crop farming |
| ... | ... | ... |

#### 3.3.7 Reputation (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ReputationSystem` | class | NPC reputation |
| ... | ... | ... |

#### 3.3.8 Memories (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `MemorySystem` | class | NPC memories |
| ... | ... | ... |

#### 3.3.9 Camera Effects (15 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CameraEffect` | class | Camera effects |
| ... | ... | ... |

#### 3.3.10 NPC Objectives (20+ classes)
| Class | Type | Description |
|-------|------|-------------|
| `NPCObjective` | class | NPC-related objectives |
| ... | ... | ... |

#### 3.3.11 Teleporter (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Teleporter` | class | Teleportation |
| ... | ... | ... |

#### 3.3.12 Stash (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Stash` | class | Player stash |
| ... | ... | ... |

---

### 3.4 Portals (75 classes)

Portal system:

#### 3.4.1 Portal Root (varies)
| Class | Type | Description |
|-------|------|-------------|
| `PortalManager` | class | Portal management |
| `Portal` | class | Portal instance |
| ... | ... | ... |

#### 3.4.2 Portal UI (16 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PortalUI` | class | Portal UI |
| ... | ... | ... |

#### 3.4.3 Portal Systems (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PortalSystem` | class | Portal systems |
| ... | ... | ... |

#### 3.4.4 Void Events (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `VoidEvent` | class | Void fall handling |
| ... | ... | ... |

#### 3.4.5 Portal Utils (varies)
| Class | Type | Description |
|-------|------|-------------|
| `PortalUtil` | class | Portal utilities |
| ... | ... | ... |

#### 3.4.6 Portal Interactions (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PortalInteraction` | class | Portal interactions |
| ... | ... | ... |

#### 3.4.7 Portal Commands (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PortalCommand` | class | Portal commands |
| ... | ... | ... |

#### 3.4.8 Portal Integrations (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PortalIntegration` | class | Portal integrations |
| ... | ... | ... |

---

### 3.5 Path System (47 classes)

Pathfinding and waypoints:

#### 3.5.1 Path Root (15 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PathModule` | class | Path module |
| `PathNode` | class | Path node |
| ... | ... | ... |

#### 3.5.2 Path Commands (25 classes)
| Class | Type | Description |
|-------|------|-------------|
| `PathCommand` | class | Path commands |
| ... | ... | ... |

#### 3.5.3 Path/Path (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Path` | class | Path definition |
| ... | ... | ... |

#### 3.5.4 Waypoint (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `Waypoint` | class | Waypoint |
| ... | ... | ... |

---

### 3.6 NPC Combat Action Evaluator (45 classes)

Combat AI evaluation:

#### 3.6.1 Evaluator Root (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CombatActionEvaluator` | class | Combat evaluation |
| ... | ... | ... |

#### 3.6.2 Combat Actions (9 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CombatAction` | interface | Combat actions |
| `AttackAction` | class | Attack action |
| `DefendAction` | class | Defend action |
| ... | ... | ... |

#### 3.6.3 Conditions (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CombatCondition` | interface | Combat conditions |
| ... | ... | ... |

#### 3.6.4 Memory (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CombatMemory` | class | Combat memory |
| ... | ... | ... |

#### 3.6.5 Core Components (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CombatComponent` | class | Combat components |
| ... | ... | ... |

---

### 3.7 Asset Editor (41 classes)

In-game asset editing:

#### 3.7.1 Editor Root (18 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AssetEditor` | class | Asset editing |
| ... | ... | ... |

#### 3.7.2 Editor Events (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AssetEditorEvent` | class | Editor events |
| ... | ... | ... |

#### 3.7.3 Type Handlers (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AssetTypeHandler` | interface | Asset type handling |
| ... | ... | ... |

#### 3.7.4 Data Sources (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AssetDataSource` | interface | Asset data |
| ... | ... | ... |

#### 3.7.5 Utils (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AssetEditorUtil` | class | Editor utilities |
| ... | ... | ... |

---

### 3.8 Instances (40 classes)

World instances/dungeons:

#### 3.8.1 Instance Root (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `InstanceManager` | class | Instance management |
| `Instance` | class | World instance |
| ... | ... | ... |

#### 3.8.2 Instance Commands (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `InstanceCommand` | class | Instance commands |
| ... | ... | ... |

#### 3.8.3 Instance Pages (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `InstancePage` | class | Instance UI |
| ... | ... | ... |

#### 3.8.4 Instance Removal (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `InstanceRemoval` | class | Instance cleanup |
| ... | ... | ... |

#### 3.8.5 Instance Config (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `InstanceConfig` | class | Instance config |
| ... | ... | ... |

#### 3.8.6 Instance Interactions (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `InstanceInteraction` | class | Instance interactions |
| ... | ... | ... |

#### 3.8.7 Instance Blocks (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `InstanceBlock` | class | Instance blocks |
| ... | ... | ... |

#### 3.8.8 Instance Events (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `InstanceEvent` | class | Instance events |
| ... | ... | ... |

---

### 3.9 Mounts (37 classes)

Mount system:

#### 3.9.1 Mounts Root (27 classes)
| Class | Type | Description |
|-------|------|-------------|
| `MountManager` | class | Mount management |
| `Mount` | class | Mount entity |
| ... | ... | ... |

#### 3.9.2 Mount Commands (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `MountCommand` | class | Mount commands |
| ... | ... | ... |

#### 3.9.3 Mount Interactions (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `MountInteraction` | class | Mount interactions |
| ... | ... | ... |

---

### 3.10 Teleport (31 classes)

Teleportation system:

#### 3.10.1 Teleport Root (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `TeleportManager` | class | Teleport management |
| ... | ... | ... |

#### 3.10.2 Teleport Commands (12 classes)
| Class | Type | Description |
|-------|------|-------------|
| `TeleportCommand` | class | Teleport commands |
| ... | ... | ... |

#### 3.10.3 Warp Commands (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WarpCommand` | class | Warp commands |
| ... | ... | ... |

#### 3.10.4 Teleport Components (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `TeleportComponent` | class | Teleport components |
| ... | ... | ... |

---

### 3.11 Crafting (30 classes)

Crafting system:

#### 3.11.1 Crafting Root (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CraftingModule` | class | Crafting module |
| ... | ... | ... |

#### 3.11.2 Crafting Commands (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CraftingCommand` | class | Crafting commands |
| ... | ... | ... |

#### 3.11.3 Crafting Window (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CraftingWindow` | class | Crafting UI |
| ... | ... | ... |

#### 3.11.4 Crafting Interactions (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CraftingInteraction` | class | Crafting interactions |
| ... | ... | ... |

#### 3.11.5 Crafting Components (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CraftingComponent` | class | Crafting components |
| ... | ... | ... |

#### 3.11.6 Crafting State (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CraftingState` | class | Crafting state |
| ... | ... | ... |

#### 3.11.7 Crafting System (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `CraftingSystem` | class | Crafting system |
| ... | ... | ... |

---

### 3.12 Beds (28 classes)

Bed/sleep system:

#### 3.12.1 Sleep Components (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SleepComponent` | class | Sleep state |
| ... | ... | ... |

#### 3.12.2 Sleep Systems (10 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SleepSystem` | class | Sleep processing |
| ... | ... | ... |

#### 3.12.3 Sleep Resources (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `SleepResource` | class | Sleep resources |
| ... | ... | ... |

#### 3.12.4 Respawn (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `RespawnManager` | class | Respawn handling |
| ... | ... | ... |

---

### 3.13 Deployables (24 classes)

Deployable objects:

#### 3.13.1 Deployables Root (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `DeployableManager` | class | Deployable management |
| ... | ... | ... |

#### 3.13.2 Deployable Config (11 classes)
| Class | Type | Description |
|-------|------|-------------|
| `DeployableConfig` | class | Deployable config |
| ... | ... | ... |

#### 3.13.3 Deployable Components (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `DeployableComponent` | class | Deployable components |
| ... | ... | ... |

#### 3.13.4 Deployable System (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `DeployableSystem` | class | Deployable system |
| ... | ... | ... |

#### 3.13.5 Deployable Interactions (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `DeployableInteraction` | class | Interactions |
| ... | ... | ... |

---

### 3.14 Ambience (17 classes)

Ambient effects:

#### 3.14.1 Ambience Root (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AmbienceModule` | class | Ambience module |
| ... | ... | ... |

#### 3.14.2 Ambience Systems (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AmbienceSystem` | class | Ambience systems |
| ... | ... | ... |

#### 3.14.3 Ambience Commands (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AmbienceCommand` | class | Ambience commands |
| ... | ... | ... |

#### 3.14.4 Ambience Components (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `AmbienceComponent` | class | Ambience components |
| ... | ... | ... |

---

### 3.15 Fluid (14 classes)

Fluid simulation:

| Class | Type | Description |
|-------|------|-------------|
| `FluidModule` | class | Fluid module |
| `FluidSimulation` | class | Fluid physics |
| `FluidBlock` | class | Fluid blocks |
| ... | ... | ... |

---

### 3.16 Weather (12 classes)

Weather system:

#### 3.16.1 Weather Systems (5 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WeatherSystem` | class | Weather processing |
| ... | ... | ... |

#### 3.16.2 Weather Commands (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `WeatherCommand` | class | Weather commands |
| ... | ... | ... |

---

### 3.17 Block Physics (12 classes)

Block physics simulation:

| Class | Type | Description |
|-------|------|-------------|
| `BlockPhysicsModule` | class | Block physics |
| `FallingBlock` | class | Falling blocks |
| ... | ... | ... |

---

### 3.18 Block Spawner (11 classes)

Block-triggered spawning:

#### 3.18.1 Spawner Root (8 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BlockSpawner` | class | Block spawner |
| ... | ... | ... |

#### 3.18.2 Spawner Commands (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BlockSpawnerCommand` | class | Spawner commands |
| ... | ... | ... |

---

### 3.19 Command Macro (10 classes)

Command macros:

| Class | Type | Description |
|-------|------|-------------|
| `CommandMacro` | class | Command macros |
| `MacroManager` | class | Macro management |
| ... | ... | ... |

---

### 3.20 Parkour (10 classes)

Parkour system:

#### 3.20.1 Parkour Root (7 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ParkourModule` | class | Parkour module |
| `ParkourCheckpoint` | class | Checkpoints |
| ... | ... | ... |

#### 3.20.2 Parkour Commands (3 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ParkourCommand` | class | Parkour commands |
| ... | ... | ... |

---

### 3.21 Block Tick (7 classes)

Block tick processing:

#### 3.21.1 Block Tick System (4 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BlockTickSystem` | class | Block ticking |
| ... | ... | ... |

#### 3.21.2 Block Tick Procedures (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `BlockTickProcedure` | class | Tick procedures |
| ... | ... | ... |

---

### 3.22 Model System (9 classes)

Model commands and pages:

#### 3.22.1 Model Commands (6 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ModelCommand` | class | Model commands |
| ... | ... | ... |

#### 3.22.2 Model Pages (2 classes)
| Class | Type | Description |
|-------|------|-------------|
| `ModelPage` | class | Model pages |
| ... | ... | ... |

---

### 3.23 Tag Set (4 classes)

Tag management:

| Class | Type | Description |
|-------|------|-------------|
| `TagSet` | class | Tag sets |
| `TagManager` | class | Tag management |
| ... | ... | ... |

---

### 3.24 Land Discovery (3 classes)

Land discovery system:

| Class | Type | Description |
|-------|------|-------------|
| `LandDiscovery` | class | Land discovery |
| ... | ... | ... |

---

### 3.25 NPC Editor (2 classes)

NPC editing tools:

| Class | Type | Description |
|-------|------|-------------|
| `NPCEditor` | class | NPC editor |
| ... | ... | ... |

---

### 3.26 Creative Hub (2 classes)

Creative hub configuration:

| Class | Type | Description |
|-------|------|-------------|
| `CreativeHubConfig` | class | Hub config |
| ... | ... | ... |

---

## 4. PROTOCOL PACKAGE (737 classes)

Network protocol definitions:

### 4.1 Protocol Root (371 classes)

Base protocol classes including:

| Class | Type | Description |
|-------|------|-------------|
| `Packet` | interface | Packet interface |
| `PacketId` | annotation | Packet ID annotation |
| `ItemBase` | class | Base item protocol |
| `ItemWeapon` | class | Weapon item protocol |
| `ItemArmor` | class | Armor item protocol |
| `ItemTool` | class | Tool item protocol |
| `EntityData` | class | Entity data protocol |
| `BlockData` | class | Block data protocol |
| ... | ... | ... |

### 4.2 Protocol IO (12 classes)

| Class | Type | Description |
|-------|------|-------------|
| `PacketReader` | class | Packet reading |
| `PacketWriter` | class | Packet writing |
| `BinaryReader` | class | Binary reading |
| `BinaryWriter` | class | Binary writing |
| ... | ... | ... |

### 4.3 Protocol IO Netty (3 classes)

| Class | Type | Description |
|-------|------|-------------|
| `NettyPacketReader` | class | Netty packet reading |
| `NettyPacketWriter` | class | Netty packet writing |
| ... | ... | ... |

### 4.4 Packets - Auth (9 classes)

| Class | Type | Description |
|-------|------|-------------|
| `AuthRequestPacket` | class | C→S: Auth request |
| `AuthResponsePacket` | class | S→C: Auth response |
| `AuthSuccessPacket` | class | S→C: Auth success |
| `AuthFailedPacket` | class | S→C: Auth failure |
| `SessionTicketPacket` | class | Session validation |
| ... | ... | ... |

### 4.5 Packets - Connection (7 classes)

| Class | Type | Description |
|-------|------|-------------|
| `PingPacket` | class | Ping request |
| `PongPacket` | class | Pong response |
| `DisconnectPacket` | class | Disconnect notification |
| `KickPacket` | class | Kick notification |
| ... | ... | ... |

### 4.6 Packets - Player (20 classes)

| Class | Type | Description |
|-------|------|-------------|
| `PlayerPositionPacket` | class | Position update |
| `PlayerMovementPacket` | class | Movement update |
| `PlayerRotationPacket` | class | Rotation update |
| `PlayerActionPacket` | class | Player action |
| `PlayerStatePacket` | class | State update |
| `PlayerChatPacket` | class | Chat message |
| `PlayerRespawnPacket` | class | Respawn |
| ... | ... | ... |

### 4.7 Packets - Entities (7 classes)

| Class | Type | Description |
|-------|------|-------------|
| `EntitySpawnPacket` | class | Entity spawn |
| `EntityDespawnPacket` | class | Entity despawn |
| `EntityMovePacket` | class | Entity movement |
| `EntityDataPacket` | class | Entity data sync |
| ... | ... | ... |

### 4.8 Packets - World (35 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ChunkDataPacket` | class | Chunk data |
| `ChunkUnloadPacket` | class | Chunk unload |
| `BlockChangePacket` | class | Block change |
| `MultiBlockChangePacket` | class | Multiple block changes |
| `LightUpdatePacket` | class | Light update |
| `WorldTimePacket` | class | Time sync |
| `WeatherPacket` | class | Weather update |
| ... | ... | ... |

### 4.9 Packets - Inventory (10 classes)

| Class | Type | Description |
|-------|------|-------------|
| `InventoryOpenPacket` | class | Open inventory |
| `InventoryClosePacket` | class | Close inventory |
| `InventorySlotPacket` | class | Slot update |
| `InventoryContentPacket` | class | Full content |
| `ItemPickupPacket` | class | Item pickup |
| `ItemDropPacket` | class | Item drop |
| ... | ... | ... |

### 4.10 Packets - Interface (41 classes)

| Class | Type | Description |
|-------|------|-------------|
| `UIOpenPacket` | class | Open UI |
| `UIClosePacket` | class | Close UI |
| `UIUpdatePacket` | class | Update UI |
| `UIActionPacket` | class | UI action |
| `DialogPacket` | class | Dialog display |
| `NotificationPacket` | class | Notification |
| ... | ... | ... |

### 4.11 Packets - Builder Tools (46 classes)

| Class | Type | Description |
|-------|------|-------------|
| `SelectionPacket` | class | Selection update |
| `BrushPacket` | class | Brush operation |
| `FillPacket` | class | Fill operation |
| `CopyPacket` | class | Copy operation |
| `PastePacket` | class | Paste operation |
| `UndoPacket` | class | Undo request |
| `RedoPacket` | class | Redo request |
| ... | ... | ... |

### 4.12 Packets - Asset Editor (72 classes)

| Class | Type | Description |
|-------|------|-------------|
| `AssetRequestPacket` | class | Asset request |
| `AssetDataPacket` | class | Asset data |
| `AssetUpdatePacket` | class | Asset update |
| `AssetListPacket` | class | Asset listing |
| ... | ... | ... |

### 4.13 Packets - Assets (46 classes)

| Class | Type | Description |
|-------|------|-------------|
| `AssetLoadPacket` | class | Load asset |
| `AssetUnloadPacket` | class | Unload asset |
| `AssetStreamPacket` | class | Stream asset |
| ... | ... | ... |

### 4.14 Packets - Camera (4 classes)

| Class | Type | Description |
|-------|------|-------------|
| `CameraPositionPacket` | class | Camera position |
| `CameraTargetPacket` | class | Camera target |
| ... | ... | ... |

### 4.15 Packets - Interaction (6 classes)

| Class | Type | Description |
|-------|------|-------------|
| `InteractPacket` | class | Interaction request |
| `InteractResultPacket` | class | Interaction result |
| ... | ... | ... |

### 4.16 Packets - Machinima (4 classes)

| Class | Type | Description |
|-------|------|-------------|
| `MachinimaCameraPacket` | class | Cinematic camera |
| `MachinimaRecordPacket` | class | Recording |
| ... | ... | ... |

### 4.17 Packets - Server Access (4 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ServerAccessPacket` | class | Access request |
| `PermissionPacket` | class | Permission update |
| ... | ... | ... |

### 4.18 Packets - Setup (16 classes)

| Class | Type | Description |
|-------|------|-------------|
| `SetupRequestPacket` | class | Setup request |
| `SetupResponsePacket` | class | Setup response |
| `WorldListPacket` | class | World listing |
| `JoinWorldPacket` | class | Join world |
| `SpawnPacket` | class | Player spawn |
| ... | ... | ... |

### 4.19 Packets - Window (16 classes)

| Class | Type | Description |
|-------|------|-------------|
| `WindowOpenPacket` | class | Open window |
| `WindowClosePacket` | class | Close window |
| `WindowDataPacket` | class | Window data |
| ... | ... | ... |

### 4.20 Packets - World Map (11 classes)

| Class | Type | Description |
|-------|------|-------------|
| `WorldMapDataPacket` | class | Map data |
| `WorldMapMarkerPacket` | class | Map markers |
| `WorldMapUpdatePacket` | class | Map update |
| ... | ... | ... |

---

## 5. PROCEDURALLIB PACKAGE (257 classes)

Procedural generation library:

### 5.1 JSON Utilities (74 classes)

| Class | Type | Description |
|-------|------|-------------|
| `JsonReader` | class | JSON parsing |
| `JsonWriter` | class | JSON writing |
| `JsonNode` | class | JSON nodes |
| ... | ... | ... |

### 5.2 Property System (47 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Property` | class | Property definition |
| `PropertyProvider` | interface | Property provider |
| `PropertyResolver` | class | Property resolution |
| ... | ... | ... |

### 5.3 Logic System (40 classes)

| Class | Type | Description |
|-------|------|-------------|
| `LogicNode` | class | Logic nodes |
| `LogicEvaluator` | class | Logic evaluation |
| ... | ... | ... |

### 5.4 Conditions (24 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Condition` | interface | Condition interface |
| `AndCondition` | class | AND logic |
| `OrCondition` | class | OR logic |
| `NotCondition` | class | NOT logic |
| ... | ... | ... |

### 5.5 Suppliers (22 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ValueSupplier` | interface | Value supplier |
| `ConstantSupplier` | class | Constant values |
| `RandomSupplier` | class | Random values |
| ... | ... | ... |

### 5.6 Random (7 classes)

| Class | Type | Description |
|-------|------|-------------|
| `RandomSource` | class | Random source |
| `SeededRandom` | class | Seeded random |
| ... | ... | ... |

### 5.7 Cell Logic (16 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Cell` | class | Cell data |
| `CellEvaluator` | class | Cell evaluation |
| ... | ... | ... |

### 5.8 Point Logic (7 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Point` | class | Point data |
| `PointProvider` | interface | Point provider |
| ... | ... | ... |

### 5.9 Root (5 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ProceduralLib` | class | Library entry |
| ... | ... | ... |

---

## 6. COMPONENT PACKAGE (106 classes)

ECS framework:

### 6.1 Component Root (32 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Component` | interface | Component interface |
| `ComponentType` | class | Component type registry |
| `Store` | class | Component storage |
| `Ref` | class | Entity reference |
| `Holder` | class | Component holder |
| `ArchetypeChunk` | class | Archetype storage |
| `Archetype` | class | Entity archetype |
| `World` | class | ECS world |
| ... | ... | ... |

### 6.2 System (28 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ISystem` | interface | System interface |
| `System` | class | System base |
| `SystemGroup` | class | System grouping |
| ... | ... | ... |

### 6.3 System/Tick (8 classes)

| Class | Type | Description |
|-------|------|-------------|
| `TickingSystem` | class | Tick-based system |
| `EntityTickingSystem` | class | Entity ticking |
| `ArchetypeTickingSystem` | class | Archetype ticking |
| ... | ... | ... |

### 6.4 Dependency (12 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Dependency` | class | System dependencies |
| `DependencyResolver` | class | Dependency resolution |
| ... | ... | ... |

### 6.5 Query (7 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Query` | class | Component query |
| `QueryBuilder` | class | Query building |
| ... | ... | ... |

### 6.6 Data (10 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ComponentData` | class | Component data |
| ... | ... | ... |

### 6.7 Event (3 classes)

| Class | Type | Description |
|-------|------|-------------|
| `EcsEvent` | class | ECS event base |
| `CancellableEcsEvent` | class | Cancellable ECS event |
| ... | ... | ... |

### 6.8 Spatial (9 classes)

| Class | Type | Description |
|-------|------|-------------|
| `SpatialHash` | class | Spatial hashing |
| `SpatialIndex` | class | Spatial indexing |
| ... | ... | ... |

### 6.9 Task (3 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ComponentTask` | class | Component tasks |
| ... | ... | ... |

### 6.10 Metric (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ComponentMetric` | class | Component metrics |
| ... | ... | ... |

---

## 7. CODEC PACKAGE (165 classes)

Serialization framework:

### 7.1 Codec Root (13 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Codec` | interface | Codec interface |
| `CodecRegistry` | class | Codec registry |
| `CodecContext` | class | Encoding context |
| ... | ... | ... |

### 7.2 Codecs (6 classes)

| Class | Type | Description |
|-------|------|-------------|
| `PrimitiveCodec` | class | Primitive types |
| `CollectionCodec` | class | Collections |
| ... | ... | ... |

### 7.3 Codecs/Simple (8 classes)

| Class | Type | Description |
|-------|------|-------------|
| `IntCodec` | class | Integer codec |
| `StringCodec` | class | String codec |
| `BooleanCodec` | class | Boolean codec |
| ... | ... | ... |

### 7.4 Codecs/Array (5 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ArrayCodec` | class | Array codec |
| ... | ... | ... |

### 7.5 Codecs/Map (12 classes)

| Class | Type | Description |
|-------|------|-------------|
| `MapCodec` | class | Map codec |
| ... | ... | ... |

### 7.6 Validation (12 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Validator` | interface | Validation interface |
| `ValidationResult` | class | Validation result |
| ... | ... | ... |

### 7.7 Validation/Validator (27 classes)

| Class | Type | Description |
|-------|------|-------------|
| `RangeValidator` | class | Range validation |
| `NotNullValidator` | class | Null checking |
| `PatternValidator` | class | Pattern matching |
| ... | ... | ... |

### 7.8 Schema (3 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Schema` | class | Schema definition |
| ... | ... | ... |

### 7.9 Schema/Config (18 classes)

| Class | Type | Description |
|-------|------|-------------|
| `SchemaConfig` | class | Schema configuration |
| ... | ... | ... |

### 7.10 Schema/Metadata (5 classes)

| Class | Type | Description |
|-------|------|-------------|
| `SchemaMetadata` | class | Schema metadata |
| ... | ... | ... |

### 7.11 Schema/Metadata/UI (25 classes)

| Class | Type | Description |
|-------|------|-------------|
| `UIMetadata` | class | UI metadata |
| ... | ... | ... |

### 7.12 Lookup (12 classes)

| Class | Type | Description |
|-------|------|-------------|
| `CodecLookup` | class | Codec lookup |
| ... | ... | ... |

### 7.13 Builder (9 classes)

| Class | Type | Description |
|-------|------|-------------|
| `CodecBuilder` | class | Codec building |
| ... | ... | ... |

### 7.14 Store (3 classes)

| Class | Type | Description |
|-------|------|-------------|
| `CodecStore` | class | Codec storage |
| ... | ... | ... |

### 7.15 Util (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `CodecUtil` | class | Codec utilities |
| ... | ... | ... |

### 7.16 Function (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `CodecFunction` | interface | Codec functions |
| ... | ... | ... |

### 7.17 Exception (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `CodecException` | class | Codec exceptions |
| ... | ... | ... |

---

## 8. MATH PACKAGE (95 classes)

Mathematical utilities:

### 8.1 Math Root (7 classes)

| Class | Type | Description |
|-------|------|-------------|
| `MathUtil` | class | Math utilities |
| `FastMath` | class | Fast math operations |
| ... | ... | ... |

### 8.2 Vector (13 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Vec2` | class | 2D vector |
| `Vec3` | class | 3D vector |
| `Vec3i` | class | Integer 3D vector |
| `Vec4` | class | 4D vector |
| `Matrix4` | class | 4x4 matrix |
| `Quaternion` | class | Quaternion |
| ... | ... | ... |

### 8.3 Vector/Relative (6 classes)

| Class | Type | Description |
|-------|------|-------------|
| `RelativeVec3` | class | Relative position |
| ... | ... | ... |

### 8.4 Shape (14 classes)

| Class | Type | Description |
|-------|------|-------------|
| `AABB` | class | Axis-aligned bounding box |
| `Sphere` | class | Sphere |
| `Box` | class | Box |
| `Cylinder` | class | Cylinder |
| `Capsule` | class | Capsule |
| ... | ... | ... |

### 8.5 Block (10 classes)

| Class | Type | Description |
|-------|------|-------------|
| `BlockPos` | class | Block position |
| `BlockFace` | enum | Block faces |
| `Direction` | enum | Directions |
| ... | ... | ... |

### 8.6 Iterator (11 classes)

| Class | Type | Description |
|-------|------|-------------|
| `BlockIterator` | class | Block iteration |
| `ChunkIterator` | class | Chunk iteration |
| `SphereIterator` | class | Sphere iteration |
| ... | ... | ... |

### 8.7 Util (10 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Interpolation` | class | Interpolation |
| `Noise` | class | Noise functions |
| ... | ... | ... |

### 8.8 Raycast (5 classes)

| Class | Type | Description |
|-------|------|-------------|
| `RaycastResult` | class | Raycast result |
| `Raycaster` | class | Raycasting |
| ... | ... | ... |

### 8.9 Hit Detection (5 classes)

| Class | Type | Description |
|-------|------|-------------|
| `HitDetection` | class | Hit detection |
| ... | ... | ... |

### 8.10 Range (3 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Range` | class | Numeric range |
| `IntRange` | class | Integer range |
| ... | ... | ... |

### 8.11 Codec (5 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Vec3Codec` | class | Vector codec |
| ... | ... | ... |

---

## 9. COMMON PACKAGE (62 classes)

Shared utilities:

### 9.1 Util (26 classes)

| Class | Type | Description |
|-------|------|-------------|
| `StringUtil` | class | String utilities |
| `CollectionUtil` | class | Collection utilities |
| `IOUtil` | class | IO utilities |
| `TimeUtil` | class | Time utilities |
| `ReflectionUtil` | class | Reflection utilities |
| ... | ... | ... |

### 9.2 Collection (7 classes)

| Class | Type | Description |
|-------|------|-------------|
| `FastList` | class | Fast list |
| `FastMap` | class | Fast map |
| ... | ... | ... |

### 9.3 Map (7 classes)

| Class | Type | Description |
|-------|------|-------------|
| `BiMap` | class | Bidirectional map |
| ... | ... | ... |

### 9.4 Semver (5 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Version` | class | Semantic versioning |
| `VersionRange` | class | Version range |
| ... | ... | ... |

### 9.5 Benchmark (4 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Benchmark` | class | Benchmarking |
| ... | ... | ... |

### 9.6 Plugin (4 classes)

| Class | Type | Description |
|-------|------|-------------|
| `PluginInfo` | class | Plugin info |
| ... | ... | ... |

### 9.7 Thread (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `HytaleForkJoinThreadFactory` | class | Thread factory |
| ... | ... | ... |

### 9.8 Tuple (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Pair` | class | Pair tuple |
| `Triple` | class | Triple tuple |

### 9.9 FastUtil (3 classes)

| Class | Type | Description |
|-------|------|-------------|
| `FastUtilWrapper` | class | FastUtil integration |
| ... | ... | ... |

---

## 10. ASSETSTORE PACKAGE (52 classes)

Asset management:

### 10.1 AssetStore Root (24 classes)

| Class | Type | Description |
|-------|------|-------------|
| `AssetStore` | class | Asset storage |
| `Asset` | class | Asset base |
| `AssetRef` | class | Asset reference |
| `AssetLoader` | class | Asset loading |
| ... | ... | ... |

### 10.2 Event (10 classes)

| Class | Type | Description |
|-------|------|-------------|
| `AssetEvent` | class | Asset events |
| `AssetLoadedEvent` | class | Load event |
| `AssetUnloadedEvent` | class | Unload event |
| ... | ... | ... |

### 10.3 Map (10 classes)

| Class | Type | Description |
|-------|------|-------------|
| `AssetMap` | class | Asset mapping |
| ... | ... | ... |

### 10.4 Codec (6 classes)

| Class | Type | Description |
|-------|------|-------------|
| `AssetCodec` | class | Asset serialization |
| ... | ... | ... |

### 10.5 Iterator (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `AssetIterator` | class | Asset iteration |
| ... | ... | ... |

---

## 11. EVENT PACKAGE (23 classes)

Event system core:

| Class | Type | Description |
|-------|------|-------------|
| `EventBus` | class | Event bus |
| `IEvent` | interface | Event interface |
| `EventRegistry` | class | Event registration |
| `EventHandler` | annotation | Handler annotation |
| `EventPriority` | enum | Handler priority |
| `Cancellable` | interface | Cancellable events |
| `EventListener` | interface | Event listener |
| `HandlerList` | class | Handler list |
| ... | ... | ... |

---

## 12. FUNCTION PACKAGE (34 classes)

Functional interfaces:

### 12.1 Consumer (10 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Consumer2` | interface | 2-arg consumer |
| `Consumer3` | interface | 3-arg consumer |
| `IntConsumer2` | interface | Int consumer |
| ... | ... | ... |

### 12.2 Function (10 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Function2` | interface | 2-arg function |
| `Function3` | interface | 3-arg function |
| ... | ... | ... |

### 12.3 Predicate (11 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Predicate2` | interface | 2-arg predicate |
| `Predicate3` | interface | 3-arg predicate |
| ... | ... | ... |

### 12.4 Supplier (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ThrowingSupplier` | interface | Throwing supplier |
| ... | ... | ... |

---

## 13. LOGGER PACKAGE (17 classes)

Logging infrastructure:

### 13.1 Logger Root (4 classes)

| Class | Type | Description |
|-------|------|-------------|
| `Logger` | class | Logger interface |
| `LogLevel` | enum | Log levels |
| `LogMessage` | class | Log message |
| ... | ... | ... |

### 13.2 Backend (8 classes)

| Class | Type | Description |
|-------|------|-------------|
| `LogBackend` | interface | Log backend |
| `ConsoleBackend` | class | Console logging |
| `FileBackend` | class | File logging |
| ... | ... | ... |

### 13.3 Sentry (3 classes)

| Class | Type | Description |
|-------|------|-------------|
| `SentryIntegration` | class | Sentry error tracking |
| ... | ... | ... |

### 13.4 Util (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `LogUtil` | class | Log utilities |
| ... | ... | ... |

---

## 14. METRICS PACKAGE (15 classes)

Performance metrics:

### 14.1 Metrics Root (10 classes)

| Class | Type | Description |
|-------|------|-------------|
| `MetricsManager` | class | Metrics management |
| `Metric` | class | Metric base |
| `Counter` | class | Counter metric |
| `Gauge` | class | Gauge metric |
| `Timer` | class | Timer metric |
| `Histogram` | class | Histogram metric |
| ... | ... | ... |

### 14.2 Metric Types (5 classes)

| Class | Type | Description |
|-------|------|-------------|
| `MetricType` | enum | Metric types |
| ... | ... | ... |

---

## 15. STORAGE PACKAGE (7 classes)

Storage abstractions:

| Class | Type | Description |
|-------|------|-------------|
| `Storage` | interface | Storage interface |
| `FileStorage` | class | File storage |
| `MemoryStorage` | class | Memory storage |
| `StorageKey` | class | Storage key |
| `StorageValue` | class | Storage value |
| ... | ... | ... |

---

## 16. SNEAKYTHROW PACKAGE (10 classes)

Exception utilities for checked exception handling:

| Class | Type | Description |
|-------|------|-------------|
| `SneakyThrow` | class | Sneaky throw utility |
| ... | ... | ... |

### 16.1 Consumer (4 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ThrowingConsumer` | interface | Throwing consumer |
| ... | ... | ... |

### 16.2 Function (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ThrowingFunction` | interface | Throwing function |
| ... | ... | ... |

### 16.3 Supplier (2 classes)

| Class | Type | Description |
|-------|------|-------------|
| `ThrowingSupplier` | interface | Throwing supplier |
| ... | ... | ... |

---

## 17. REGISTRY PACKAGE (3 classes)

Registry utilities:

| Class | Type | Description |
|-------|------|-------------|
| `Registry` | interface | Registry interface |
| `RegistryKey` | class | Registry key |
| `RegistryEntry` | class | Registry entry |

---

## 18. PLUGIN PACKAGE (3 classes)

Early plugin loading:

| Class | Type | Description |
|-------|------|-------------|
| `EarlyPluginLoader` | class | Early plugin loading |
| `EarlyPlugin` | interface | Early plugin interface |
| `EarlyPluginConfig` | class | Early plugin config |

---

## 19. UNSAFE PACKAGE (1 class)

Unsafe memory operations:

| Class | Type | Description |
|-------|------|-------------|
| `UnsafeAccess` | class | Unsafe memory access |

---

# SYSTEM ANALYSIS

## Phase 1: Server Lifecycle

### Initialization Sequence

1. **Main.java** - Entry point
   - Sets up class loaders
   - Calls LateMain

2. **LateMain.java** - Bootstrapping
   - Initializes logging
   - Loads early plugins
   - Creates HytaleServer instance

3. **HytaleServer.java** - Main Server
   - Parses Options (CLI arguments)
   - Loads HytaleServerConfig
   - Initializes EventBus
   - Initializes PluginManager
   - Initializes CommandManager
   - Initializes ServerManager (networking)
   - Initializes Universe (worlds)
   - Starts tick loop (30 TPS)
   - Registers shutdown hooks

### Shutdown Sequence

1. ShutdownReason is set
2. Scheduled executor shutdown
3. Player disconnection
4. World saving
5. Plugin unloading
6. Network shutdown
7. Final cleanup

---

## Phase 2: Networking Layer

### Connection State Machine

```
INITIAL → AUTH → SETUP → GAME
   │         │       │
   └─────────┴───────┴──→ DISCONNECTED
```

### Handler Hierarchy

- **InitialPacketHandler** - First connection
- **AuthenticationPacketHandler** - Authentication
- **PasswordPacketHandler** - Password auth (local)
- **HandshakeHandler** - Protocol handshake
- **SetupPacketHandler** - World selection
- **GamePacketHandler** - Main game
- **InventoryPacketHandler** - Inventory operations

### Transport Options

- **TCP** - Default reliable transport
- **QUIC** - Optional low-latency transport

---

## Phase 3: Game Loop

### Tick Rate

- Default: 30 TPS (33.33ms per tick)
- Configurable via config.json

### Tick Order

1. Network packet processing
2. Entity systems update
3. World systems update
4. NPC AI update
5. Physics simulation
6. Collision detection
7. Damage processing
8. Inventory sync
9. Chunk loading/unloading
10. Network packet sending

---

## Phase 4: Entity Component System

### Core Concepts

- **Component** - Data only, no logic
- **System** - Logic operating on components
- **Archetype** - Unique combination of component types
- **Store** - Component storage by archetype
- **Ref** - Entity reference

### Entity Lifecycle

1. Entity created with initial components
2. Components can be added/removed
3. Archetype changes trigger migration
4. Entity destruction cleans up all components

---

## Phase 5: World System

### World Hierarchy

```
Universe
└── World (multiple)
    └── ChunkColumn (multiple)
        └── WorldChunk / BlockChunk
            └── ChunkSection (16x16x16)
                └── Block Data (palette-compressed)
```

### Chunk Loading

1. Player position triggers load
2. ChunkLoader queues chunk
3. WorldGenerator generates if needed
4. ChunkStore loads if cached
5. ChunkColumn assembled
6. Sent to player

---

## Phase 6: Combat System

### Damage Flow

```
DamageSource → Damage Event → Defense → Health Reduction → Knockback → Effects
```

### Damage Sources

- **EntitySource** - Melee/ability damage from entities
- **ProjectileSource** - Projectile damage
- **EnvironmentSource** - Fall, fire, drowning
- **CommandSource** - Admin damage

### Combat AI

- NPC Combat Action Evaluator
- Threat assessment
- Combat memory
- Attack/defend decisions

---

## Phase 7: Inventory System

### Inventory Types

- Player inventory (main, hotbar)
- Container inventory (chests)
- Crafting inventory
- Equipment slots

### Transaction System

- All operations use transactions
- Atomic commit/rollback
- Server-authoritative validation

---

## Phase 8: Command System

### Command Categories

- **Player** - gamemode, teleport, give, kill
- **World** - time, weather, worldgen
- **Server** - stop, reload, plugins
- **Admin** - ban, kick, whitelist, op
- **Debug** - profile, stress test

### Argument Types (62 types)

- Primitives (int, float, string, boolean)
- Game objects (player, entity, world, block, item)
- Positions (absolute, relative, chunk)
- Complex (selector, NBT)

---

## Phase 9: Event System

### Event Types

- **ServerEvent** - Server lifecycle
- **PlayerEvent** - Player actions
- **EntityEvent** - Entity lifecycle
- **WorldEvent** - World changes
- **EcsEvent** - ECS system events

### Event Priority

1. LOWEST
2. LOW
3. NORMAL
4. HIGH
5. HIGHEST

### Cancellation

- CancellableEcsEvent for damage, interactions
- Cancellation propagates through handlers

---

## Phase 10: Security

### Authentication

- JWT token validation
- Session service verification
- OAuth support
- Password authentication (local)

### Rate Limiting

- Configurable limits per packet type
- Connection-level limiting
- IP-based throttling

### Anti-Cheat Considerations

- Server-authoritative movement
- Server-authoritative combat
- Server-authoritative inventory
- Packet validation

---

## Phase 11: Performance

### Threading Model

- Main tick thread
- Network IO threads (Netty)
- Chunk generation thread pool
- Async task executor

### Optimization Techniques

- Archetype-based ECS for cache efficiency
- Palette-compressed chunk storage
- Object pooling for common objects
- Spatial hashing for entity queries

---

## Phase 12: Persistence

### Data Format

- **BSON** - Binary JSON for structured data
- **Region Files** - Chunk storage

### Stored Data

- World chunks
- Player data
- World metadata
- Configuration

---

# APPENDIX

## A. Configuration Reference

### config.json

```json
{
  "version": 3,
  "server": {
    "port": 5520,
    "maxPlayers": 100,
    "tickRate": 30,
    "viewDistance": 10
  },
  "network": {
    "compression": true,
    "compressionThreshold": 256
  },
  "rateLimit": {
    "enabled": true,
    "maxPacketsPerSecond": 500
  },
  "connectionTimeouts": {
    "handshake": 30000,
    "auth": 60000,
    "game": 120000
  }
}
```

## B. Protocol Packet Summary

| Category | Count | Direction |
|----------|-------|-----------|
| Auth | 9 | Bidirectional |
| Connection | 7 | Bidirectional |
| Player | 20 | Bidirectional |
| Entities | 7 | S→C |
| World | 35 | S→C |
| Inventory | 10 | Bidirectional |
| Interface | 41 | S→C |
| Builder Tools | 46 | Bidirectional |
| Asset Editor | 72 | Bidirectional |
| Assets | 46 | S→C |
| Camera | 4 | Bidirectional |
| Interaction | 6 | Bidirectional |
| Machinima | 4 | Bidirectional |
| Server Access | 4 | Bidirectional |
| Setup | 16 | Bidirectional |
| Window | 16 | Bidirectional |
| World Map | 11 | S→C |
| **Total** | **354** | - |

## C. Key Dependencies

| Library | Purpose |
|---------|---------|
| Netty | Networking |
| BSON | Serialization |
| Gson | JSON parsing |
| Guava | Utilities |
| FastUtil | Primitive collections |
| Sentry | Error tracking |

---

*Document generated from decompiled Hytale server codebase (7,153 Java files)*
*Java 21 | Hypixel Studios*
