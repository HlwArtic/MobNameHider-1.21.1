# Mob Name Hider — Fabric 1.21.1

Client-side port of MobNameHider 1.1.0 (Forge 1.8.9).

## Features ported
- Global name-hiding toggle (saved in config)
- Add text terms to hide; matching is case-insensitive and substring-based
- Remove terms from the list
- Nearby named-entity picker (64-block range) with refresh
- Player names and custom-named living entities can be hidden
- Config stored at `config/mobnamehider.json`
- `/mobnamehider` and `/mnh` open the GUI; `/mobnamehider toggle` toggles the feature
- Keybindings for toggle and GUI are unbound by default; assign them in Controls


## Build
Use Java 21 and Gradle. On GitHub, upload/push this folder as a repository, then open **Actions → Build Mob Name Hider → Run workflow**. The build artifact is the JAR under `build/libs`.


## Important verification note
This source project was created in an environment without dependency-network access, so the Gradle build and in-game runtime were not verified locally. GitHub Actions will resolve the dependencies and compile it; review the build log before installing the JAR.


### GUI commands
- `/mobname` opens the configuration screen.
- `/mnh` opens the configuration screen.
- `/mobnamehider` opens the configuration screen.
- `/mobnamehider toggle` toggles name hiding.
