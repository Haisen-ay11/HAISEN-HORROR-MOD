# The Hollow Signal — Minecraft 1.21.11 Single-Player Horror Mod

## How to Upload to GitHub (Web Browser — Easiest)
1. Extract this ZIP on your PC so you see the folder contents (`src`, `.github`, `build.gradle`, `gradle.properties`, `settings.gradle`, `.gitignore`, `README.md`).
2. Open your GitHub repository -> click **Add file** -> **Upload files**.
3. **Important**: Enable **Show hidden files** in your file explorer (`Ctrl+H` on Linux/Mac, or **View -> Show -> Hidden items** in Windows File Explorer) so `.github` and `.gitignore` are visible!
4. Drag **all files and folders** from inside the extracted folder directly onto the GitHub upload box (do NOT upload the outer parent folder itself—`.github`, `src`, and `build.gradle` must sit at the root of the repo).
5. Click **Commit changes**.
6. Go to the **Actions** tab on GitHub, wait ~2 minutes for the build to turn green, and download **`hollow-signal-1.21.11-jar`** from **Artifacts**.

## How to Install in Single-Player Minecraft 1.21.11
1. Install **Fabric Loader `0.18.1`** for Minecraft `1.21.11`.
2. Put **Fabric API `0.139.5+1.21.11`** and **`the-hollow-signal-1.0.0.jar`** into `.minecraft/mods/`.
3. Create a Single-Player world with **Allow Commands: ON**.
4. Run `/horror story start 1` in chat to begin filming!
