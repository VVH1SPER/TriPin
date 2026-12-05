# TriPin

## Current development status

The current stabilization step makes photo persistence safer: pending camera
files are cleaned up, photo metadata and tag relations are saved transactionally,
and deleting photos or folder trees also removes private photo files.

The home screen now supports navigation through nested folders and confirmed
folder rename/delete actions.

The remaining MVP work is tracked in [Product_Backlog.md](Product_Backlog.md).

Mobilná aplikácia na organizovanie fotografií.

![TriPin logo](logo.png)

Android aplikácia sa nachádza v priečinku [App](App/). Úplná štruktúra
zdrojového kódu a zodpovednosti jednotlivých súborov sú popísané v
[CODE_STRUCTURE.md](CODE_STRUCTURE.md).

## Repository hygiene

Gradle caches, Android build output, generated sources, APKs and IDE-local
files are excluded by [.gitignore](.gitignore). They are created locally by
the Android build and should not be committed.
