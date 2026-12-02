# How to build Ghost Client

## 1. Nothing to copy any more
Everything is included: fonts (Geist + Rajdhani, OFL), the effect shaders, all Ghost art,
language file, sound and the 67 model. You do NOT need the Anubis jar.

## Easiest: let GitHub build it
Push this folder to a GitHub repo -> the "Build Ghost Client" action builds the jar ->
download it from the repo's Releases page.

## Or build on a PC
## 2. Open in IntelliJ (JDK 21) and wait for Gradle
## 3. Check versions in gradle.properties at https://fabricmc.net/develop/ (1.21.11)
## 4. Build:  gradlew build   ->  build/libs/ghost-client-0.9.9+mc1.21.11.jar

## Adding more characters later (Tung Tung Tung Sahur, Tralalero, CJ...)
In game: 3D Character module -> "Open Characters Folder" -> drop any .glb model in.
It shows up in the Character list automatically. To ship one built-in, send it to Claude.
