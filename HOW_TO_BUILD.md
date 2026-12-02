# How to build Ghost Client

## 1. Copy the fonts + shaders from the original Anubis jar (REQUIRED)
Open `Anubis-0.9.9.jar` with 7-Zip and go into `assets/anubis/`.
Copy EVERYTHING into `src/main/resources/assets/ghost/`.
When 7-Zip asks to overwrite files -> choose **"No to All"** (keep the Ghost versions!).

The Ghost versions you must NOT overwrite: icons, lang, sounds, characters,
textures/gui (head, hud_emblem, menu backgrounds, ghost_backdrop) and textures/misc.

What you are really taking from the jar: `fonts/` (geist + rajdhani) and `shaders/`.
Inside copied .json files, replace "anubis:" with "ghost:".

## 2. Open in IntelliJ (JDK 21) and wait for Gradle
## 3. Check versions in gradle.properties at https://fabricmc.net/develop/ (1.21.11)
## 4. Build:  gradlew build   ->  build/libs/ghost-client-0.9.9+mc1.21.11.jar

## Adding more characters later (Tung Tung Tung Sahur, Tralalero, CJ...)
In game: 3D Character module -> "Open Characters Folder" -> drop any .glb model in.
It shows up in the Character list automatically. To ship one built-in, send it to Claude.
