# Hytale Megawalls Plugin
This is a plugin that tries to recreate Hypixel's "MegaWalls" gamemode into Hytale


## Added Features
- Class Selection via `/kits`
- The following classes have been implemented:
    - None

## Upcoming Features
- Enderman implementation
    - Ability, Mining Ability, Passive A, Passive B



## Configuration
Database configuration is located at `src/main/resources/META-INF/persistence.xml`


## Building
1. Add the `HytaleServer.jar` file provided by Hytale to the project directory
2. Configure to match your needs (see: [Configuration](#configuration))
3. Run `./gradlew build`
4. Copy the JAR file from `./build/libs` into your Hytale server `mods/` folder


## Running
1. Install hytale server files
    1. `curl -O https://downloader.hytale.com/hytale-downloader.zip`
    2. `unzip hytale-downloader.zip`
    3. `./hytale-downloader-linux-amd64`
    4. Authenticate your user
    5. `unzip ...`
2. Run `docker compose run hytale` and then do the login process
3. Run `/auth persistence Encrypted` so that the authentication is saved between runs