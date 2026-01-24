# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Hytale plugin that recreates Hypixel's "MegaWalls" gamemode. The plugin implements a class selection system where players can choose and manage their classes through a custom UI.

## Architecture

### Plugin Lifecycle
The main entry point is [MegawallsPlugin.java](src/main/java/org/example/plugin/MegawallsPlugin.java), which extends `JavaPlugin`. The `setup()` method:
1. Initializes Hibernate EntityManager directly (using `HibernatePersistenceProvider` instead of ServiceLoader)
2. Creates Repository for database access
3. Registers all Megawalls classes (EndermanClass, HunterClass, etc.)
4. Sets up event listeners (PlayerConnectEvent)
5. Registers commands (`/kits`)

### Data Persistence Layer
- **Repository Pattern**: [Repository.java](src/main/java/org/example/plugin/Megawalls/Repository.java) provides abstraction over JPA EntityManager
- **PlayerData**: JPA entity storing player UUID and selected class
- **Technology**: Hibernate 6.5.2 with PostgreSQL backend
- Database schema auto-updates via `hibernate.hbm2ddl.auto=update`

### Class System
All Megawalls classes implement [IMWClass](src/main/java/org/example/plugin/Megawalls/Classes/IMWClass.java) interface:
- `getClassName()` - Returns class name identifier
- `getClassThumbnail()` - Returns path to thumbnail image relative to `Common/UI/Custom/Megawalls/`

New classes should be added to the `megawallsClasses` list in MegawallsPlugin.java:36-49

### Custom UI System
[KitSelect.java](src/main/java/org/example/plugin/UI/KitSelect.java) demonstrates the Hytale UI pattern:
- Extends `InteractiveCustomUIPage` with custom event data codec
- `build()` method constructs UI from .ui layout files and inline UI strings
- UI elements are appended to identifiers (e.g., `#ClassBar`)
- Event bindings use `CustomUIEventBindingType.Activating`
- `handleDataEvent()` processes user interactions and triggers database updates
- UI rebuilds automatically via `this.rebuild()` to reflect state changes

UI layout files are in `src/main/resources/Common/UI/Custom/Megawalls/KitSelect/`

### Event System
- Register events via `this.getEventRegistry().register(EventClass.class, consumer)`
- Example: PlayerConnectEvent creates default PlayerData for new players

### Command System
- Commands implement the Hytale command interface
- Register via `this.getCommandRegistry().registerCommand(command)`
- See [KitSelectCommand.java](src/main/java/org/example/plugin/Commands/KitSelectCommand.java) for reference

## Project Structure
```
src/main/
├── java/org/example/plugin/
│   ├── MegawallsPlugin.java          # Main plugin class
│   ├── Commands/                      # Command implementations
│   ├── Megawalls/
│   │   ├── Repository.java            # Database abstraction
│   │   ├── PlayerData.java            # JPA entity
│   │   └── Classes/                   # IMWClass implementations
│   └── UI/                            # Custom UI pages
└── resources/
    ├── manifest.json                  # Plugin metadata
    ├── META-INF/persistence.xml       # JPA/Hibernate configuration
    └── Common/UI/Custom/Megawalls/    # UI layouts and assets
```

## Important Configuration Files
- `gradle.properties` - Version, Java version (25), and build settings
- `manifest.json` - Auto-updated with version from gradle.properties; sets Main class and IncludesAssetPack flag
- `build.gradle` - Fat JAR configuration with dependency inclusion and service file preservation

## Dependencies
- Lombok 1.18.42 (compile-only annotation processing)
- PostgreSQL driver 42.7.3
- Jakarta Persistence API 3.1.0
- Hibernate Core 6.5.2.Final
- HytaleServer.jar (must be manually added to project root)
