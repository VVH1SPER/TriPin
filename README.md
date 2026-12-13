# TriPin

## Current development status

The home screen supports nested folders, tag filtering, folder actions and
photo navigation. Camera captures can include location metadata and tags.

Photo persistence uses temporary files, transactional metadata/tag writes and
safe cleanup of deleted photos and abandoned camera captures.

The remaining MVP work is tracked in [Product_Backlog.md](Product_Backlog.md).
The mapping from requirements to implementation and tests is tracked in
[TRACEABILITY.md](TRACEABILITY.md).

## Repository hygiene

Gradle caches, Android build output, generated sources, APKs and IDE-local
files are excluded by [.gitignore](.gitignore). They are created locally by
the Android build and should not be committed.

The Android Gradle Plugin version is kept at `8.7.3` to remain compatible with
the Gradle 8.9 wrapper and avoid the deprecated dependency notation warnings.

Mobilná aplikácia na organizovanie fotografií.

![TriPin logo](logo.png)

Android Studio projekt aplikácie sa nachádza v priečinku [App](App/). Úplná
štruktúra zdrojového kódu, zodpovednosti jednotlivých súborov a pravidlá
aktualizácie sú popísané v [CODE_STRUCTURE.md](CODE_STRUCTURE.md).
