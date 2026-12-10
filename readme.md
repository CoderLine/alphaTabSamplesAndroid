# AlphaTab Android Sample

This repository contains the app built in the [alphaTab Android tutorial](https://www.alphatab.net/docs/tutorial-android/introduction):
a Jetpack Compose app using the alphaTab Compose control (`net.alphatab:alphaTab-compose`).

The app

* opens a file through the system file picker and renders it, showing song title and artist in the top bar,
* offers a bottom sheet to choose the displayed tracks and to control count-in, metronome, looping, zoom and the layout mode,
* plays and pauses the song and shows the current playback time.

Each step of the tutorial is one commit in the history of this repository, so you can follow the tutorial
commit by commit.

## Requirements

* Android Studio with the Android SDK for API 37 (`compileSdk = 37`)
* A device or emulator running Android 8.0 (API 26) or newer (`minSdk = 26`)
* alphaTab 1.10 or newer (`alphaTab` in [`src/gradle/libs.versions.toml`](src/gradle/libs.versions.toml))

## Running the sample

Open the `src` folder in Android Studio and run the `alphaTabAndroid` configuration,
or build and install it from the command line:

```sh
cd src
./gradlew :alphaTabAndroid:installDebug
```

## Differences to the tutorial

The code is the result of the tutorial with these exceptions:

* The package and application ID are `net.alphatab.android.sample` instead of `net.alphatab.tutorial.android`.
  Apart from the package declarations and imports, the Kotlin code is identical to the tutorial.
* The app module lives in `src/alphaTabAndroid` instead of `app`.
* The builds are signed with the key `src/alphatab.jks`.

## View-based apps

Apps using XML layouts and Android Views instead of Jetpack Compose use the `AlphaTabView` of `net.alphatab:alphaTab`.
[AlphaTabView on Android](https://www.alphatab.net/docs/features/extend/alphatabview-android) describes how to integrate it.
