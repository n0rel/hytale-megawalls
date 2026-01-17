# Hytale Event System Documentation

This document provides comprehensive documentation for the event system used in the Hytale server, covering both the core event framework (`event/`) and the server-specific events (`server/core/event/`).

---

## Table of Contents

1. [Overview](#overview)
2. [Core Event Framework (`event/`)](#core-event-framework-event)
   - [Core Interfaces](#core-interfaces)
   - [Event Bus Interfaces](#event-bus-interfaces)
   - [Event Bus Implementation](#event-bus-implementation)
   - [Event Consumer System](#event-consumer-system)
   - [Synchronous Event Handling](#synchronous-event-handling)
   - [Asynchronous Event Handling](#asynchronous-event-handling)
3. [Server Events (`server/core/event/`)](#server-events-servercoreevent)
   - [Lifecycle Events](#lifecycle-events)
   - [ECS Events](#ecs-events)
   - [Entity Events](#entity-events)
   - [Player Events](#player-events)
   - [Permission Events](#permission-events)
4. [Component Event System](#component-event-system)
5. [Architectural Patterns](#architectural-patterns)
6. [Usage Examples](#usage-examples)

---

## Overview

The Hytale event system is a sophisticated, thread-safe, generic event dispatch framework that supports:

- **Synchronous and Asynchronous Events**: Events can be processed synchronously or asynchronously using `CompletableFuture`
- **Priority-Based Execution**: Event listeners execute in priority order using atomic compare-and-swap operations
- **Keyed Event Dispatch**: Events can be scoped to specific keys for targeted listener notification
- **Cancellable Events**: Events can implement `ICancellable` to allow listeners to prevent default behavior
- **Performance Monitoring**: Built-in timing metrics for profiling event handler execution
- **Thread Safety**: Uses `ConcurrentHashMap`, `CopyOnWriteArrayList`, and `AtomicReference` for safe concurrent access

---

## Core Event Framework (`event/`)

**Package**: `com.hypixel.hytale.event`

### Core Interfaces

#### IBaseEvent<KeyType>
**File**: `event/IBaseEvent.java`

The root marker interface for all events in the system.

```java
public interface IBaseEvent<KeyType> {}
```

- **Generic Parameter `KeyType`**: Defines the scope key type for the event
  - `Void` = global events with no scoping
  - `String` = events scoped by string keys
  - Custom types = custom scoping strategies

---

#### IEvent<KeyType>
**File**: `event/IEvent.java`

Marker interface for **synchronous events**.

```java
public interface IEvent<KeyType> extends IBaseEvent<KeyType> {}
```

Events implementing this interface are dispatched synchronously using `Consumer<EventType>` handlers.

---

#### IAsyncEvent<KeyType>
**File**: `event/IAsyncEvent.java`

Marker interface for **asynchronous events**.

```java
public interface IAsyncEvent<KeyType> extends IBaseEvent<KeyType> {}
```

Events implementing this interface are dispatched asynchronously using `Function<CompletableFuture<EventType>, CompletableFuture<EventType>>` handlers, enabling non-blocking event processing.

---

#### ICancellable
**File**: `event/ICancellable.java`

Interface for events that can be cancelled by listeners.

```java
public interface ICancellable {
    boolean isCancelled();
    void setCancelled(boolean cancelled);
}
```

**Methods**:
- `isCancelled()`: Returns `true` if the event has been cancelled
- `setCancelled(boolean)`: Sets the cancellation state

Cancellable events allow listeners to prevent the default action from occurring.

---

#### IProcessedEvent
**File**: `event/IProcessedEvent.java`

Interface for events that require post-processing.

```java
public interface IProcessedEvent {
    void processEvent(@Nonnull String paramString);
}
```

**Methods**:
- `processEvent(String)`: Called to process the event with the given parameter

---

### Event Bus Interfaces

#### IEventDispatcher<EventType, ReturnType>
**File**: `event/IEventDispatcher.java`

Generic interface for dispatching events.

```java
public interface IEventDispatcher<EventType extends IBaseEvent, ReturnType> {
    default boolean hasListener() { return true; }
    ReturnType dispatch(@Nullable EventType event);
}
```

**Methods**:
- `hasListener()`: Returns `true` if any listeners are registered (default: `true`)
- `dispatch(EventType)`: Dispatches the event and returns the result

---

#### IEventRegistry
**File**: `event/IEventRegistry.java`

Comprehensive interface for registering event listeners. Provides 24 overloaded registration methods organized into categories:

**Synchronous Registration (6 methods)**:
```java
// Basic registration (for IBaseEvent<Void>)
register(Class<? super EventType> eventClass, Consumer<EventType> consumer)
register(EventPriority priority, Class<? super EventType> eventClass, Consumer<EventType> consumer)
register(short priority, Class<? super EventType> eventClass, Consumer<EventType> consumer)

// Keyed registration (for IBaseEvent<KeyType>)
register(Class<? super EventType> eventClass, KeyType key, Consumer<EventType> consumer)
register(EventPriority priority, Class<? super EventType> eventClass, KeyType key, Consumer<EventType> consumer)
register(short priority, Class<? super EventType> eventClass, KeyType key, Consumer<EventType> consumer)
```

**Asynchronous Registration (6 methods)**:
```java
// Basic async registration (for IAsyncEvent<Void>)
registerAsync(Class<? super EventType> eventClass, Function<CompletableFuture<EventType>, CompletableFuture<EventType>> function)
registerAsync(EventPriority priority, Class<? super EventType> eventClass, Function<...> function)
registerAsync(short priority, Class<? super EventType> eventClass, Function<...> function)

// Keyed async registration (for IAsyncEvent<KeyType>)
registerAsync(Class<? super EventType> eventClass, KeyType key, Function<...> function)
registerAsync(EventPriority priority, Class<? super EventType> eventClass, KeyType key, Function<...> function)
registerAsync(short priority, Class<? super EventType> eventClass, KeyType key, Function<...> function)
```

**Global Registration (6 methods)**:
Global listeners receive ALL events of the specified type, regardless of key.
```java
registerGlobal(Class<? super EventType> eventClass, Consumer<EventType> consumer)
registerGlobal(EventPriority priority, Class<? super EventType> eventClass, Consumer<EventType> consumer)
registerGlobal(short priority, Class<? super EventType> eventClass, Consumer<EventType> consumer)

registerAsyncGlobal(Class<? super EventType> eventClass, Function<...> function)
registerAsyncGlobal(EventPriority priority, Class<? super EventType> eventClass, Function<...> function)
registerAsyncGlobal(short priority, Class<? super EventType> eventClass, Function<...> function)
```

**Unhandled Registration (6 methods)**:
Unhandled listeners are called when no keyed or global listeners handle the event.
```java
registerUnhandled(Class<? super EventType> eventClass, Consumer<EventType> consumer)
registerUnhandled(EventPriority priority, Class<? super EventType> eventClass, Consumer<EventType> consumer)
registerUnhandled(short priority, Class<? super EventType> eventClass, Consumer<EventType> consumer)

registerAsyncUnhandled(Class<? super EventType> eventClass, Function<...> function)
registerAsyncUnhandled(EventPriority priority, Class<? super EventType> eventClass, Function<...> function)
registerAsyncUnhandled(short priority, Class<? super EventType> eventClass, Function<...> function)
```

All methods return `@Nullable EventRegistration<KeyType, EventType>` for managing the registration lifecycle.

---

#### IEventBus
**File**: `event/IEventBus.java`

Main event dispatch interface extending `IEventRegistry`.

```java
public interface IEventBus extends IEventRegistry {
    // Dispatch sync event (IEvent<Void>)
    default <KeyType, EventType extends IEvent<KeyType>> EventType dispatch(Class<EventType> eventClass);

    // Dispatch async event (IAsyncEvent<Void>)
    default <EventType extends IAsyncEvent<Void>> CompletableFuture<EventType> dispatchAsync(Class<EventType> eventClass);

    // Get sync dispatcher for keyed events
    <KeyType, EventType extends IEvent<KeyType>> IEventDispatcher<EventType, EventType> dispatchFor(Class<? super EventType> eventClass);
    <KeyType, EventType extends IEvent<KeyType>> IEventDispatcher<EventType, EventType> dispatchFor(Class<? super EventType> eventClass, KeyType key);

    // Get async dispatcher for keyed events
    <KeyType, EventType extends IAsyncEvent<KeyType>> IEventDispatcher<EventType, CompletableFuture<EventType>> dispatchForAsync(Class<? super EventType> eventClass);
    <KeyType, EventType extends IAsyncEvent<KeyType>> IEventDispatcher<EventType, CompletableFuture<EventType>> dispatchForAsync(Class<? super EventType> eventClass, KeyType key);
}
```

---

### Event Bus Implementation

#### EventBus
**File**: `event/EventBus.java`

The main implementation of `IEventBus`.

**Fields**:
- `Map<Class<? extends IBaseEvent<?>>, EventBusRegistry<?, ?, ?>> registryMap`: Maps event classes to their registries (thread-safe `ConcurrentHashMap`)
- `boolean timeEvents`: Flag to enable performance timing

**Key Methods**:

| Method | Description |
|--------|-------------|
| `EventBus(boolean timeEvents)` | Constructor with timing flag |
| `shutdown()` | Shuts down all registries |
| `getRegisteredEventClasses()` | Returns set of registered event classes |
| `getRegisteredEventClassNames()` | Returns set of registered event class names |
| `getRegistry(String eventName)` | Gets registry by event name (simple or fully qualified) |
| `getRegistry(Class eventClass)` | Gets registry by class (auto-creates if needed) |
| `getSyncRegistry(Class eventClass)` | Gets/creates sync registry |
| `getAsyncRegistry(Class eventClass)` | Gets/creates async registry |
| `dispatchFor(Class, KeyType)` | Gets dispatcher for sync events |
| `dispatchForAsync(Class, KeyType)` | Gets dispatcher for async events |

**Dispatch Flow**:
1. `dispatchFor(eventClass, key)` looks up the registry in `registryMap`
2. If no registry exists, returns a NO_OP dispatcher
3. Otherwise, delegates to `registry.dispatchFor(key)`
4. The registry executes consumers in priority order

---

#### EventRegistry
**File**: `event/EventRegistry.java`

A registry wrapper that extends `Registry<EventRegistration>` and implements `IEventRegistry`.

```java
public class EventRegistry extends Registry<EventRegistration<?, ?>> implements IEventRegistry
```

**Purpose**: Provides precondition checking before delegating registration to a parent `IEventRegistry`.

**Fields**:
- `IEventRegistry parent`: The parent registry to delegate to

**Constructor**:
```java
public EventRegistry(List<BooleanConsumer> registrations, BooleanSupplier precondition,
                     String preconditionMessage, IEventRegistry parent)
```

All registration methods:
1. Call `checkPrecondition()` to validate state
2. Delegate to the parent registry
3. Wrap the result in a local `EventRegistration`

---

#### EventRegistration<KeyType, EventType>
**File**: `event/EventRegistration.java`

Represents a single event listener registration.

```java
public class EventRegistration<KeyType, EventType extends IBaseEvent<KeyType>> extends Registration
```

**Fields**:
- `Class<EventType> eventClass`: The event class this registration handles
- Inherited from `Registration`:
  - `BooleanSupplier isEnabled`: Checks if the registration is active
  - `Runnable unregister`: Callback to unregister

**Key Methods**:
- `getEventClass()`: Returns the event class
- `combine(EventRegistration, EventRegistration...)`: Creates a combined registration that is enabled only when ALL registrations are enabled

---

### Event Consumer System

#### EventBusRegistry<KeyType, EventType, ConsumerMapType>
**File**: `event/EventBusRegistry.java`

Abstract base class for managing event consumers.

```java
public abstract class EventBusRegistry<KeyType, EventType extends IBaseEvent<KeyType>,
    ConsumerMapType extends EventBusRegistry.EventConsumerMap<EventType, ?, ?>>
```

**Fields**:
- `Object NULL`: Static sentinel for null keys
- `HytaleLogger logger`: Logger instance
- `Class<EventType> eventClass`: The event class type
- `Map<KeyType, ConsumerMapType> map`: Keyed consumer maps (ConcurrentHashMap)
- `ConsumerMapType global`: Global listeners (receive all events)
- `ConsumerMapType unhandled`: Fallback listeners (when no keyed handlers exist)
- `boolean timeEvents`: Enable timing metrics
- `boolean shutdown`: Lifecycle flag

**Abstract Methods**:
```java
EventRegistration<KeyType, EventType> register(short priority, KeyType key, Consumer<EventType> consumer);
EventRegistration<KeyType, EventType> registerGlobal(short priority, Consumer<EventType> consumer);
EventRegistration<KeyType, EventType> registerUnhandled(short priority, Consumer<EventType> consumer);
IEventDispatcher<EventType, ?> dispatchFor(KeyType key);
```

**Lifecycle Methods**:
- `shutdown()`: Sets shutdown flag and clears the map
- `isAlive()`: Returns `true` if not shut down
- `setTimeEvents(boolean)`: Enables/disables timing

---

#### EventBusRegistry.EventConsumer
**File**: `event/EventBusRegistry$EventConsumer.java`

Abstract base class for event consumers (inner class of `EventBusRegistry`).

**Fields**:
- `AtomicInteger consumerIndex` (static): Auto-incrementing consumer ID generator
- `int index`: Unique consumer ID
- `short priority`: Execution priority (lower = earlier)
- `String consumerString`: Consumer identifier for debugging
- `Metric timer`: Performance timing metric

**Constructor**:
```java
public EventConsumer(short priority, String consumerString)
```

**Methods**:
- `getIndex()`: Returns unique consumer index
- `getPriority()`: Returns priority value
- `getConsumerString()`: Returns consumer string representation
- `getTimer()`: Returns timing metric

---

#### EventBusRegistry.EventConsumerMap<EventType, ConsumerType, ReturnType>
**File**: `event/EventBusRegistry$EventConsumerMap.java`

Abstract class managing consumers by priority (inner class of `EventBusRegistry`). Implements `IEventDispatcher`.

**Fields**:
- `short[] EMPTY_SHORT_ARRAY` (static): Empty priority array
- `AtomicReference<short[]> prioritiesRef`: Thread-safe sorted priority array
- `Short2ObjectConcurrentHashMap<List<ConsumerType>> map`: Priority -> consumer list mapping

**Key Methods**:

| Method | Description |
|--------|-------------|
| `isEmpty()` | Returns `true` if no consumers registered |
| `add(ConsumerType)` | Adds consumer, updates priority array atomically |
| `remove(ConsumerType)` | Removes consumer, updates priority array atomically |
| `getPriorities()` | Returns sorted priority array |
| `get(short priority)` | Returns consumer list for priority |

**Thread-Safe Priority Management**:

The `addPriority()` and `removePriority()` methods use compare-and-swap (CAS) operations to safely update the sorted priority array:

```java
private void addPriority(short priority) {
    short[] currentPriorities, newPriorities;
    do {
        if (!map.containsKey(priority)) return;
        currentPriorities = prioritiesRef.get();
        int index = Arrays.binarySearch(currentPriorities, priority);
        if (index >= 0) return; // Already exists
        int insertionPoint = -(index + 1);
        newPriorities = new short[currentPriorities.length + 1];
        System.arraycopy(currentPriorities, 0, newPriorities, 0, insertionPoint);
        newPriorities[insertionPoint] = priority;
        System.arraycopy(currentPriorities, insertionPoint, newPriorities, insertionPoint + 1,
                         currentPriorities.length - insertionPoint);
    } while (!prioritiesRef.compareAndSet(currentPriorities, newPriorities));
}
```

---

### Synchronous Event Handling

#### SyncEventBusRegistry$SyncEventConsumer<EventType>
**File**: `event/SyncEventBusRegistry$SyncEventConsumer.java`

Consumer implementation for synchronous events.

```java
public class SyncEventConsumer<EventType extends IEvent> extends EventBusRegistry.EventConsumer
```

**Fields**:
- `Consumer<EventType> consumer`: The actual event handler
- `Consumer<EventType> timedConsumer`: Wrapped handler with timing

**Constructor**:
```java
public SyncEventConsumer(short priority, Consumer<EventType> consumer)
```

The `timedConsumer` wraps the original consumer to measure execution time:
```java
this.timedConsumer = t -> {
    long before = System.nanoTime();
    consumer.accept(t);
    long after = System.nanoTime();
    this.timer.add(after - before);
};
```

---

### Asynchronous Event Handling

#### AsyncEventBusRegistry$AsyncEventConsumer<EventType>
**File**: `event/AsyncEventBusRegistry$AsyncEventConsumer.java`

Consumer implementation for asynchronous events.

```java
public class AsyncEventConsumer<EventType extends IAsyncEvent> extends EventBusRegistry.EventConsumer
```

**Fields**:
- `Function<CompletableFuture<EventType>, CompletableFuture<EventType>> function`: The async handler
- `Function<CompletableFuture<EventType>, CompletableFuture<EventType>> timedFunction`: Wrapped handler with timing

**Constructor**:
```java
public AsyncEventConsumer(short priority, String consumerString,
    Function<CompletableFuture<EventType>, CompletableFuture<EventType>> function)
```

The `timedFunction` wraps the original function to measure execution time using `whenComplete()`.

---

## Server Events (`server/core/event/`)

**Package**: `com.hypixel.hytale.server.core.event.events`

### Lifecycle Events

#### BootEvent
**File**: `server/core/event/events/BootEvent.java`

Fired when the server starts up.

```java
public class BootEvent implements IEvent<Void>
```

**Fields**: None

**Usage**: Register handlers to perform initialization tasks when the server boots.

---

#### ShutdownEvent
**File**: `server/core/event/events/ShutdownEvent.java`

Fired when the server shuts down.

```java
public class ShutdownEvent implements IEvent<Void>
```

**Constants** (Priority values for shutdown order):
| Constant | Value | Purpose |
|----------|-------|---------|
| `DISCONNECT_PLAYERS` | -48 | First: disconnect all players |
| `UNBIND_LISTENERS` | -40 | Second: unbind network listeners |
| `SHUTDOWN_WORLDS` | -32 | Third: shut down worlds |

**Usage**: Register handlers at appropriate priorities to ensure proper shutdown order.

---

#### PrepareUniverseEvent (Deprecated)
**File**: `server/core/event/events/PrepareUniverseEvent.java`

Fired when preparing the universe (world container).

```java
@Deprecated
public class PrepareUniverseEvent implements IEvent<Void>
```

**Fields**:
- `WorldConfigProvider worldConfigProvider`: Provider for world configuration

**Methods**:
- `getWorldConfigProvider()`: Gets the world config provider
- `setWorldConfigProvider(WorldConfigProvider)`: Sets the world config provider

---

### ECS Events

Events fired within the Entity Component System (ECS) architecture. Most extend `CancellableEcsEvent` or `EcsEvent`.

#### PlaceBlockEvent
**File**: `server/core/event/events/ecs/PlaceBlockEvent.java`

Fired when a player places a block.

```java
public class PlaceBlockEvent extends CancellableEcsEvent
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `itemInHand` | `@Nullable ItemStack` | Item being used to place |
| `targetBlock` | `Vector3i` | Target block position |
| `rotation` | `RotationTuple` | Block rotation |

**Methods**:
- `getItemInHand()`: Returns item in hand (may be null)
- `getTargetBlock()`: Returns target block position
- `setTargetBlock(Vector3i)`: Modifies target position
- `getRotation()`: Returns block rotation
- `setRotation(RotationTuple)`: Modifies rotation

---

#### BreakBlockEvent
**File**: `server/core/event/events/ecs/BreakBlockEvent.java`

Fired when a player breaks a block.

```java
public class BreakBlockEvent extends CancellableEcsEvent
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `itemInHand` | `@Nullable ItemStack` | Item used to break |
| `targetBlock` | `Vector3i` | Block position |
| `blockType` | `BlockType` | Type of block being broken |

---

#### DamageBlockEvent
**File**: `server/core/event/events/ecs/DamageBlockEvent.java`

Fired when a player damages (but doesn't break) a block.

```java
public class DamageBlockEvent extends CancellableEcsEvent
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `itemInHand` | `@Nullable ItemStack` | Item used |
| `targetBlock` | `Vector3i` | Block position |
| `blockType` | `BlockType` | Block type |
| `currentDamage` | `float` | Current accumulated damage |
| `damage` | `float` | Damage to apply (modifiable) |

**Methods**:
- `getDamage()`: Gets damage amount
- `setDamage(float)`: Modifies damage amount

---

#### UseBlockEvent
**File**: `server/core/event/events/ecs/UseBlockEvent.java`

Abstract base class for block interaction events. Has `Pre` and `Post` variants.

```java
public abstract class UseBlockEvent extends EcsEvent
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `interactionType` | `InteractionType` | Type of interaction |
| `context` | `InteractionContext` | Interaction context |
| `targetBlock` | `Vector3i` | Block position |
| `blockType` | `BlockType` | Block type |

**Inner Classes**:

**UseBlockEvent.Pre** - Cancellable, fired before the interaction:
```java
public static final class Pre extends UseBlockEvent implements ICancellableEcsEvent
```

**UseBlockEvent.Post** - Non-cancellable, fired after the interaction:
```java
public static final class Post extends UseBlockEvent
```

---

#### CraftRecipeEvent
**File**: `server/core/event/events/ecs/CraftRecipeEvent.java`

Abstract base class for crafting events. Has `Pre` and `Post` variants.

```java
public abstract class CraftRecipeEvent extends CancellableEcsEvent
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `craftedRecipe` | `CraftingRecipe` | Recipe being crafted |
| `quantity` | `int` | Number of items to craft |

**Inner Classes**:
- `CraftRecipeEvent.Pre`: Cancellable, fired before crafting
- `CraftRecipeEvent.Post`: Fired after successful crafting

---

#### DropItemEvent
**File**: `server/core/event/events/ecs/DropItemEvent.java`

Base class for item drop events.

```java
public class DropItemEvent extends CancellableEcsEvent
```

**Inner Classes**:

**DropItemEvent.PlayerRequest** - When a player requests to drop an item:
```java
public static final class PlayerRequest extends DropItemEvent
```
| Field | Type | Description |
|-------|------|-------------|
| `inventorySectionId` | `int` | Inventory section ID |
| `slotId` | `short` | Slot ID |

**DropItemEvent.Drop** - The actual drop action:
```java
public static final class Drop extends DropItemEvent
```
| Field | Type | Description |
|-------|------|-------------|
| `itemStack` | `ItemStack` | Item being dropped (modifiable) |
| `throwSpeed` | `float` | Throw velocity (modifiable) |

---

#### InteractivelyPickupItemEvent
**File**: `server/core/event/events/ecs/InteractivelyPickupItemEvent.java`

Fired when a player interactively picks up an item.

```java
public class InteractivelyPickupItemEvent extends CancellableEcsEvent
```

**Fields**:
- `itemStack`: `ItemStack` - The item being picked up (modifiable)

---

#### SwitchActiveSlotEvent
**File**: `server/core/event/events/ecs/SwitchActiveSlotEvent.java`

Fired when changing the active inventory slot.

```java
public class SwitchActiveSlotEvent extends CancellableEcsEvent
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `previousSlot` | `int` | Previous active slot |
| `inventorySectionId` | `int` | Inventory section |
| `newSlot` | `byte` | New active slot (modifiable) |
| `serverRequest` | `boolean` | True if server-initiated |

**Methods**:
- `isServerRequest()`: Returns true if server initiated
- `isClientRequest()`: Returns true if client initiated

---

#### ChangeGameModeEvent
**File**: `server/core/event/events/ecs/ChangeGameModeEvent.java`

Fired when changing game mode.

```java
public class ChangeGameModeEvent extends CancellableEcsEvent
```

**Fields**:
- `gameMode`: `GameMode` - The new game mode (modifiable)

---

#### DiscoverZoneEvent
**File**: `server/core/event/events/ecs/DiscoverZoneEvent.java`

Abstract base for zone discovery events.

```java
public abstract class DiscoverZoneEvent extends EcsEvent
```

**Fields**:
- `discoveryInfo`: `WorldMapTracker.ZoneDiscoveryInfo` - Zone discovery information

**Inner Classes**:

**DiscoverZoneEvent.Display** - Cancellable display event:
```java
public static class Display extends DiscoverZoneEvent implements ICancellableEcsEvent
```

---

### Entity Events

#### EntityEvent<EntityType, KeyType>
**File**: `server/core/event/events/entity/EntityEvent.java`

Abstract base class for entity-related events.

```java
public abstract class EntityEvent<EntityType extends Entity, KeyType> implements IEvent<KeyType>
```

**Fields**:
- `entity`: `EntityType` - The entity involved

**Methods**:
- `getEntity()`: Returns the entity

---

#### EntityRemoveEvent
**File**: `server/core/event/events/entity/EntityRemoveEvent.java`

Fired when an entity is removed from the world.

```java
public class EntityRemoveEvent extends EntityEvent<Entity, String>
```

---

#### LivingEntityInventoryChangeEvent
**File**: `server/core/event/events/entity/LivingEntityInventoryChangeEvent.java`

Fired when a living entity's inventory changes.

```java
public class LivingEntityInventoryChangeEvent extends EntityEvent<LivingEntity, String>
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `itemContainer` | `ItemContainer` | The container that changed |
| `transaction` | `Transaction` | The inventory transaction |

---

#### LivingEntityUseBlockEvent (Deprecated)
**File**: `server/core/event/events/entity/LivingEntityUseBlockEvent.java`

Fired when a living entity uses a block.

```java
@Deprecated(forRemoval = true)
public class LivingEntityUseBlockEvent implements IEvent<String>
```

**Fields**:
- `ref`: `Ref<EntityStore>` - Entity reference
- `blockType`: `String` - Block type identifier

---

### Player Events

#### PlayerEvent<KeyType>
**File**: `server/core/event/events/player/PlayerEvent.java`

Abstract base class for player events.

```java
public abstract class PlayerEvent<KeyType> implements IEvent<KeyType>
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `playerRef` | `Ref<EntityStore>` | Player entity reference |
| `player` | `Player` | Player instance |

---

#### PlayerRefEvent<KeyType>
**File**: `server/core/event/events/player/PlayerRefEvent.java`

Abstract base class for events using `PlayerRef`.

```java
public abstract class PlayerRefEvent<KeyType> implements IEvent<KeyType>
```

**Fields**:
- `playerRef`: `PlayerRef` - Player reference

---

#### PlayerSetupConnectEvent
**File**: `server/core/event/events/player/PlayerSetupConnectEvent.java`

Fired during the player connection setup phase (before full connection).

```java
public class PlayerSetupConnectEvent implements IEvent<Void>, ICancellable
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `packetHandler` | `PacketHandler` | Network handler |
| `username` | `String` | Player username |
| `uuid` | `UUID` | Player UUID |
| `auth` | `PlayerAuthentication` | Authentication info |
| `referralData` | `byte[]` | Referral data (nullable) |
| `referralSource` | `HostAddress` | Referral source (nullable) |
| `cancelled` | `boolean` | Cancellation state |
| `reason` | `String` | Disconnect reason if cancelled |
| `clientReferral` | `ClientReferral` | Server referral (nullable) |

**Constants**:
- `DEFAULT_REASON`: `"You have been disconnected from the server!"`

**Key Methods**:
- `isReferralConnection()`: Returns true if this is a referral connection
- `referToServer(String host, int port)`: Redirect player to another server
- `referToServer(String host, int port, byte[] data)`: Redirect with data (max 4096 bytes)
- `setReason(String)`: Set disconnect reason

---

#### PlayerConnectEvent
**File**: `server/core/event/events/player/PlayerConnectEvent.java`

Fired when a player connects to the server.

```java
public class PlayerConnectEvent implements IEvent<Void>
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `holder` | `Holder<EntityStore>` | Entity store holder |
| `playerRef` | `PlayerRef` | Player reference |
| `world` | `@Nullable World` | Target world (modifiable) |

**Methods**:
- `getPlayer()` (deprecated): Gets Player component
- `setWorld(World)`: Sets the target world

---

#### PlayerDisconnectEvent
**File**: `server/core/event/events/player/PlayerDisconnectEvent.java`

Fired when a player disconnects.

```java
public class PlayerDisconnectEvent extends PlayerRefEvent<Void>
```

**Methods**:
- `getDisconnectReason()`: Returns the `PacketHandler.DisconnectReason`

---

#### PlayerSetupDisconnectEvent
**File**: `server/core/event/events/player/PlayerSetupDisconnectEvent.java`

Fired when a player disconnects during setup phase.

```java
public class PlayerSetupDisconnectEvent implements IEvent<Void>
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `username` | `String` | Player username |
| `uuid` | `UUID` | Player UUID |
| `auth` | `PlayerAuthentication` | Authentication info |
| `disconnectReason` | `PacketHandler.DisconnectReason` | Reason for disconnect |

---

#### PlayerReadyEvent
**File**: `server/core/event/events/player/PlayerReadyEvent.java`

Fired when a player is ready (after loading).

```java
public class PlayerReadyEvent extends PlayerEvent<String>
```

**Fields**:
- `readyId`: `int` - Ready identifier

---

#### AddPlayerToWorldEvent
**File**: `server/core/event/events/player/AddPlayerToWorldEvent.java`

Fired when a player is added to a world.

```java
public class AddPlayerToWorldEvent implements IEvent<String>
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `holder` | `Holder<EntityStore>` | Entity store holder |
| `world` | `World` | Target world |
| `broadcastJoinMessage` | `boolean` | Whether to broadcast join message (default: true) |

**Methods**:
- `shouldBroadcastJoinMessage()`: Returns broadcast flag
- `setBroadcastJoinMessage(boolean)`: Sets broadcast flag

---

#### DrainPlayerFromWorldEvent
**File**: `server/core/event/events/player/DrainPlayerFromWorldEvent.java`

Fired when a player is removed from a world.

```java
public class DrainPlayerFromWorldEvent implements IEvent<String>
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `holder` | `Holder<EntityStore>` | Entity store holder |
| `world` | `World` | Source world (modifiable) |
| `transform` | `Transform` | Player transform (modifiable) |

---

#### PlayerChatEvent
**File**: `server/core/event/events/player/PlayerChatEvent.java`

Fired when a player sends a chat message. **Async and cancellable**.

```java
public class PlayerChatEvent implements IAsyncEvent<String>, ICancellable
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `sender` | `PlayerRef` | Message sender (modifiable) |
| `targets` | `List<PlayerRef>` | Message recipients (modifiable) |
| `content` | `String` | Message content (modifiable) |
| `formatter` | `Formatter` | Message formatter (modifiable) |
| `cancelled` | `boolean` | Cancellation state |

**Constants**:
- `DEFAULT_FORMATTER`: Default message formatter using translation key `"server.chat.playerMessage"`

**Inner Interface**:
```java
public static interface Formatter {
    Message format(PlayerRef sender, String content);
}
```

---

#### PlayerInteractEvent (Deprecated)
**File**: `server/core/event/events/player/PlayerInteractEvent.java`

Fired when a player interacts with something.

```java
@Deprecated
public class PlayerInteractEvent extends PlayerEvent<String> implements ICancellable
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `actionType` | `InteractionType` | Type of interaction |
| `clientUseTime` | `long` | Client-side use time |
| `itemInHand` | `ItemStack` | Item being used |
| `targetBlock` | `Vector3i` | Target block position |
| `targetRef` | `Ref<EntityStore>` | Target entity ref |
| `targetEntity` | `Entity` | Target entity |
| `cancelled` | `boolean` | Cancellation state |

---

#### PlayerMouseButtonEvent
**File**: `server/core/event/events/player/PlayerMouseButtonEvent.java`

Fired when a player clicks a mouse button.

```java
public class PlayerMouseButtonEvent extends PlayerEvent<Void> implements ICancellable
```

**Fields**:
| Field | Type | Description |
|-------|------|-------------|
| `playerRef` | `PlayerRef` | Player reference |
| `clientUseTime` | `long` | Client use time |
| `itemInHand` | `Item` | Item in hand |
| `targetBlock` | `Vector3i` | Target block |
| `targetEntity` | `Entity` | Target entity |
| `screenPoint` | `Vector2f` | Screen coordinates |
| `mouseButton` | `MouseButtonEvent` | Mouse button info |
| `cancelled` | `boolean` | Cancellation state |

---

### Permission Events

#### PlayerPermissionChangeEvent
**File**: `server/core/event/events/permissions/PlayerPermissionChangeEvent.java`

Abstract base class for player permission changes.

```java
public abstract class PlayerPermissionChangeEvent implements IEvent<Void>
```

**Fields**:
- `playerUuid`: `UUID` - Player's UUID

**Inner Classes**:

**PlayerPermissionChangeEvent.PermissionsAdded**:
```java
public static class PermissionsAdded extends PlayerPermissionChangeEvent
```
- `addedPermissions`: `Set<String>` - Set of added permissions (unmodifiable)

**PlayerPermissionChangeEvent.PermissionsRemoved**:
```java
public static class PermissionsRemoved extends PlayerPermissionChangeEvent
```
- `removedPermissions`: `Set<String>` - Set of removed permissions (unmodifiable)

**PlayerPermissionChangeEvent.GroupAdded**:
```java
public static class GroupAdded extends PlayerPermissionChangeEvent
```
- `groupName`: `String` - Name of added group

**PlayerPermissionChangeEvent.GroupRemoved**:
```java
public static class GroupRemoved extends PlayerPermissionChangeEvent
```
- `groupName`: `String` - Name of removed group

---

#### PlayerGroupEvent
**File**: `server/core/event/events/permissions/PlayerGroupEvent.java`

Events for player group membership changes.

```java
public class PlayerGroupEvent extends PlayerPermissionChangeEvent
```

**Fields**:
- `groupName`: `String` - Group name

**Inner Classes**:
- `PlayerGroupEvent.Added`: Player added to group
- `PlayerGroupEvent.Removed`: Player removed from group

---

#### GroupPermissionChangeEvent
**File**: `server/core/event/events/permissions/GroupPermissionChangeEvent.java`

Abstract base for group permission changes.

```java
public abstract class GroupPermissionChangeEvent implements IEvent<Void>
```

**Fields**:
- `groupName`: `String` - Group name

**Inner Classes**:

**GroupPermissionChangeEvent.Added**:
```java
public static class Added extends GroupPermissionChangeEvent
```
- `addedPermissions`: `Set<String>` - Set of added permissions (unmodifiable)

**GroupPermissionChangeEvent.Removed**:
```java
public static class Removed extends GroupPermissionChangeEvent
```
- `removedPermissions`: `Set<String>` - Set of removed permissions (unmodifiable)

---

## Component Event System

**Package**: `com.hypixel.hytale.component.event`

#### EventSystemType<ECS_TYPE, Event, SYSTEM_TYPE>
**File**: `component/event/EventSystemType.java`

Abstract base class for ECS event system types.

```java
public abstract class EventSystemType<ECS_TYPE, Event extends EcsEvent,
    SYSTEM_TYPE extends EventSystem<Event> & ISystem<ECS_TYPE>>
    extends SystemType<ECS_TYPE, SYSTEM_TYPE>
```

**Fields**:
- `eClass`: `Class<Event>` - The event class this system handles

**Methods**:
- `getEventClass()`: Returns the event class
- `isType(ISystem)`: Checks if a system matches this type (including event class check)

---

## Architectural Patterns

### 1. Generic Event Model

Events use generic `KeyType` parameters for scoping:
- `IEvent<Void>`: Global events (no scoping)
- `IEvent<String>`: Events scoped by string keys
- `IEvent<CustomType>`: Custom scoping

### 2. Three Registration Scopes

| Scope | Purpose | When Called |
|-------|---------|-------------|
| **Keyed** | Specific key listeners | Only for matching key |
| **Global** | All-event listeners | For every event dispatch |
| **Unhandled** | Fallback listeners | When no keyed/global handlers |

### 3. Sync vs Async Execution

| Type | Handler Type | Use Case |
|------|-------------|----------|
| **Sync** | `Consumer<EventType>` | Immediate, blocking execution |
| **Async** | `Function<CompletableFuture<EventType>, CompletableFuture<EventType>>` | Non-blocking, chained execution |

### 4. Pre/Post Pattern

Many events split into two phases:
- **Pre**: Cancellable, fired before action
- **Post**: Non-cancellable, fired after action

Examples: `UseBlockEvent`, `CraftRecipeEvent`

### 5. Priority-Based Execution

Consumers execute in priority order (lower values first). Common priority constants:
- `ShutdownEvent.DISCONNECT_PLAYERS`: -48
- `ShutdownEvent.UNBIND_LISTENERS`: -40
- `ShutdownEvent.SHUTDOWN_WORLDS`: -32

### 6. Thread Safety

The event system uses:
- `ConcurrentHashMap` for registry storage
- `CopyOnWriteArrayList` for consumer lists
- `AtomicReference` with CAS for priority arrays
- `AtomicInteger` for consumer indexing

---

## Usage Examples

### Registering a Sync Event Handler

```java
eventBus.register(PlayerConnectEvent.class, event -> {
    Player player = event.getPlayer();
    World world = event.getWorld();
    // Handle player connection
});
```

### Registering with Priority

```java
eventBus.register(EventPriority.HIGH, ShutdownEvent.class, event -> {
    // High priority shutdown handler
});

// Or with raw priority value
eventBus.register((short) -50, ShutdownEvent.class, event -> {
    // Very high priority (lower = earlier)
});
```

### Registering an Async Event Handler

```java
eventBus.registerAsync(PlayerChatEvent.class, future -> {
    return future.thenApply(event -> {
        // Async processing
        String content = event.getContent();
        // Moderate content asynchronously
        return event;
    });
});
```

### Cancelling an Event

```java
eventBus.register(PlaceBlockEvent.class, event -> {
    if (shouldPreventPlacement(event.getTargetBlock())) {
        event.setCancelled(true);
    }
});
```

### Keyed Event Registration

```java
// Register for a specific key
eventBus.register(EntityRemoveEvent.class, "player_entity", event -> {
    // Only called when EntityRemoveEvent is dispatched with key "player_entity"
});

// Register globally for all keys
eventBus.registerGlobal(EntityRemoveEvent.class, event -> {
    // Called for ALL EntityRemoveEvents regardless of key
});
```

### Dispatching Events

```java
// Dispatch sync event
BootEvent event = eventBus.dispatch(BootEvent.class);

// Dispatch for specific key
PlayerReadyEvent readyEvent = new PlayerReadyEvent(ref, player, 1);
eventBus.dispatchFor(PlayerReadyEvent.class, "player_" + player.getId())
        .dispatch(readyEvent);

// Dispatch async event
eventBus.dispatchForAsync(PlayerChatEvent.class, "chat")
        .dispatch(chatEvent)
        .thenAccept(result -> {
            if (!result.isCancelled()) {
                // Send message
            }
        });
```

---

## File Summary

### Core Event Framework (`event/`)

| File | Description |
|------|-------------|
| `IBaseEvent.java` | Root event interface |
| `IEvent.java` | Sync event marker |
| `IAsyncEvent.java` | Async event marker |
| `ICancellable.java` | Cancellable event interface |
| `IProcessedEvent.java` | Processable event interface |
| `IEventDispatcher.java` | Event dispatch interface |
| `IEventRegistry.java` | Event registration interface (24 methods) |
| `IEventBus.java` | Main event bus interface |
| `EventBus.java` | Event bus implementation |
| `EventRegistry.java` | Registry with precondition checking |
| `EventRegistration.java` | Registration holder |
| `EventBusRegistry.java` | Base registry implementation |
| `EventBusRegistry$EventConsumer.java` | Consumer base class |
| `EventBusRegistry$EventConsumerMap.java` | Priority-based consumer map |
| `SyncEventBusRegistry.java` | Sync registry (decompile error) |
| `SyncEventBusRegistry$SyncEventConsumer.java` | Sync consumer |
| `SyncEventBusRegistry$SyncEventConsumerMap.java` | Sync consumer map |
| `AsyncEventBusRegistry.java` | Async registry (decompile error) |
| `AsyncEventBusRegistry$AsyncEventConsumer.java` | Async consumer |
| `AsyncEventBusRegistry$AsyncEventConsumerMap.java` | Async consumer map |
| `EventPriority.java` | Priority enum (decompile error) |

### Server Events (`server/core/event/events/`)

| Category | Files | Count |
|----------|-------|-------|
| Lifecycle | `BootEvent`, `ShutdownEvent`, `PrepareUniverseEvent` | 3 |
| ECS | `PlaceBlockEvent`, `BreakBlockEvent`, `DamageBlockEvent`, `UseBlockEvent`, `CraftRecipeEvent`, `DropItemEvent`, `InteractivelyPickupItemEvent`, `SwitchActiveSlotEvent`, `ChangeGameModeEvent`, `DiscoverZoneEvent` | 10+ |
| Entity | `EntityEvent`, `EntityRemoveEvent`, `LivingEntityInventoryChangeEvent`, `LivingEntityUseBlockEvent` | 4 |
| Player | `PlayerEvent`, `PlayerRefEvent`, `PlayerSetupConnectEvent`, `PlayerConnectEvent`, `PlayerDisconnectEvent`, `PlayerSetupDisconnectEvent`, `PlayerReadyEvent`, `AddPlayerToWorldEvent`, `DrainPlayerFromWorldEvent`, `PlayerChatEvent`, `PlayerInteractEvent`, `PlayerMouseButtonEvent`, etc. | 14+ |
| Permissions | `PlayerPermissionChangeEvent`, `PlayerGroupEvent`, `GroupPermissionChangeEvent` | 3+ |

### Component Events (`component/event/`)

| File | Description |
|------|-------------|
| `EventSystemType.java` | Base ECS event system type |
| `EntityEventType.java` | Entity-specific event type |
| `WorldEventType.java` | World-specific event type |

---

**Total Files Documented**: ~50 files across 3 packages
