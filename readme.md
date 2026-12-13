# AlphaTab Android Sample

This repository contains a Jetpack Compose app using the alphaTab Compose control (`net.alphatab:alphaTab-compose`).
The [player tutorial](https://www.alphatab.net/docs/tutorial/player/what-you-build?platform=kotlin) builds a similar app step by step;
[Jetpack Compose on Android](https://www.alphatab.net/docs/features/extend/compose-android) describes everything the control offers.

The app

* opens a file through the system file picker and renders it, showing song title and artist in the top bar,
* offers a bottom sheet to choose the displayed tracks and to control count-in, metronome, looping, zoom and the layout mode,
* plays and pauses the song and shows the displayed tracks and the current playback time.

## Requirements

* Android Studio with the Android SDK for API 37.1 (`compileSdk` 37.1, required by `alphaTab-compose` and the current Compose libraries)
* A device or emulator running Android 8.0 (API 26) or newer (`minSdk = 26`)
* alphaTab 1.10 or newer (`alphaTab` in [`src/gradle/libs.versions.toml`](src/gradle/libs.versions.toml))

## Running the sample

Open the `src` folder in Android Studio and run the `alphaTabAndroid` configuration,
or build and install it from the command line:

```sh
cd src
./gradlew :alphaTabAndroid:installDebug
```

The app module lives in `src/alphaTabAndroid`, and the builds are signed with the key `src/alphatab.jks`.

## View-based apps

Apps using XML layouts and Android Views instead of Jetpack Compose use the `AlphaTabView` of `net.alphatab:alphaTab`.
[AlphaTabView on Android](https://www.alphatab.net/docs/features/extend/alphatabview-android) describes how to integrate it.
