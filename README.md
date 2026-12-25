# speedcubingLib

Java Library for general utils / bukkit / velocitypowered things

## How to (Build from Source)

### Requirements

- JDK 11+ 
- Maven

### Steps

1. Clone this repository:
   ```bash
   git clone https://github.com/speedcubing-top/speedcubingLib.git
   cd speedcubingLib
   ```
2. Run the build script:
   ```bash
   ./build.sh
   ```
3. After building, you'll find the JAR located at:
   ```
   ./target/speedcubingLib-1.0-SNAPSHOT.jar
   ```

## Staging

With `"environment": "staging"` in `/storage/server.json`, every `SideBar` shows `[STAGING]` in place of the `speedcubing.top` line. Without the key a server is production.
