# Packaged-client checks

This isolated project loads the **standard built JAR**, not compiled mod classes, on Minecraft 26.3, Java 25, Fabric Loader 0.20.1 and Fabric API 0.161.0+26.3. Run from the main repository:

```text
./gradlew build
./gradlew -p qa runClientGameTest
```

On Windows use `.\gradlew.bat`. Fabric creates a throwaway test world and writes screenshots in its test output under `qa/build/`; this is not a personal profile. The harness writes zero master volume before launch. The candidate scenario checks the search shortcut, the narrow action layout, keyboard activation of the focused Statistics button, preserved query on return and an empty tag search. Generated screenshots demonstrate real states reached; they do not establish whether unrelated mod features work.

To capture the old layout from an already-built standard JAR without requiring candidate behavior, pass `-Pbaseline=true -PplayerJar=/absolute/path/to/storage-finder-old.jar`.

## Recorded run

- Candidate: `storagefinder` 1.2.3-rc.1; standard JAR SHA-256 `e5ed64874a934399c05042a3bb89aa870576e6589f79c6ab588dc1daba7ea01f`. Built from the field-kit changes on top of GitHub main `df944bb28dc90a4df33460dc73d9c84a49f2cd0b`.
- Offline Gradle build passed, including 32 JUnit cases. A serial packaged-client run on Minecraft 26.3 passed: the real Right Alt binding opened the search; nine results for “redstone” were visible; Statistics activated via keyboard focus/Enter; returning kept the query; the unknown-tag message fit a two-row narrow layout; Escape closed the screen.
- The unretouched [1280×720 search](../docs/media/after-search.png) and [960×720 empty state](../docs/media/after-narrow-empty.png) came from that test at GUI scale 3. PNG export strips metadata and retains the original pixels. An earlier run exited with native Windows status 0xC0000005 during resource loading, before it could test the screen. It passed on a serial retry without changing the driver.
- This run did not cover a complete warehouse route, multiplayer/other mods, spoken narrator output or a before screenshot. The illustrations are not proof of those scenarios.
