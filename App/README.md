# TriPin Android app

Native Android application written in Kotlin with Jetpack Compose.

## Build

Open this `App` directory in Android Studio, sync Gradle, and run the `app`
configuration on an Android 10+ device or emulator.

## Current implementation status

Photo persistence uses a temporary file before finalization. Saving the photo
and its tag relations uses a Room transaction. Deleting a photo removes both
its database records and its private file; deleting a folder in the repository
traverses nested folders and removes their photo files.

The user interface for complete folder navigation, folder deletion, search,
export, and location metadata is still tracked in the product backlog.

Folder navigation is now available in the home screen, including nested folder
creation, renaming, and confirmed deletion of user folders.

## Project structure

See [CODE_STRUCTURE.md](../CODE_STRUCTURE.md) for the source tree, module
responsibilities, and the rule for keeping the structure documentation current.
