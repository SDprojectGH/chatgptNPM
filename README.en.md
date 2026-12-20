# NPM Builder

**Build Node.js and frontend projects on Android with Termux**

NPM Builder is an Android application that simplifies preparing and building web projects on an Android phone or tablet. Select a project ZIP, choose an output folder, and tap Build. The app extracts the archive and asks Termux to install dependencies and run the project's build script. When the build succeeds, the generated dist directory is copied to the folder you selected.

> **Important:** Node.js and npm are not bundled inside the APK. Build commands run through Termux and the Node.js installation configured there.

## Documentation

- [فارسی](README.fa.md)
- [English](README.en.md)

## Features

- Select a project ZIP from device storage
- Choose an output directory using Android's document picker
- Safely extract ZIP entries and validate their destination paths
- Find package.json at the ZIP root or one directory below it
- Copy the project into Termux private storage for the build process
- Install dependencies with npm install, including development dependencies
- Run the build script declared in package.json
- Verify that a non-empty dist directory was generated
- Copy the generated dist directory to the selected destination
- Display build status and output logs in the app
- Select and copy log text
- Built-in setup guide with copyable commands

## Requirements

- Android 8.0 (API 26) or newer
- A Termux installation that supports the RUN_COMMAND service
- Node.js LTS and npm installed in Termux
- Android's Manage all files access enabled for NPM Builder
- allow-external-apps enabled in Termux
- com.termux.permission.RUN_COMMAND granted to the app

## Quick setup

1. Install Termux from a trusted official project source and open it.

2. Run these commands inside Termux:

~~~bash
pkg update && pkg upgrade -y
pkg install nodejs-lts openssl -y
node -v && npm -v
termux-setup-storage
mkdir -p ~/.termux
nano ~/.termux/termux.properties
~~~

3. Add this setting to the file:

~~~properties
allow-external-apps=true
~~~

Save the file, then reload Termux settings:

~~~bash
termux-reload-settings
~~~

4. Grant Termux command execution permission to NPM Builder. If using ADB, connect the device, enable USB debugging or Wireless debugging, and run the following in Windows PowerShell:

~~~powershell
adb devices
adb shell pm grant --user 0 com.sdprojectgh.chatgptnpm com.termux.permission.RUN_COMMAND
adb shell dumpsys package com.sdprojectgh.chatgptnpm | findstr /i RUN_COMMAND
~~~

The permission check should show granted=true. Use the Android user/profile that owns the app. On Samsung devices, the primary profile and Secure Folder may have different user IDs.

5. In Android Settings, enable Manage all files access for NPM Builder.

6. Open the app, select the project ZIP, choose an output folder, and tap Build.

## Build workflow and files

The selected ZIP is extracted to:

~~~text
/storage/emulated/0/Download/NpmBuilder/project
~~~

The project is then copied into Termux private storage. This avoids relying on shared-storage behavior for package executables and native dependencies. The build log and status are stored at:

~~~text
/storage/emulated/0/Download/NpmBuilder/build.log
/storage/emulated/0/Download/NpmBuilder/status.txt
~~~

After a successful build, the dist directory is copied back to the shared project folder. Its contents are then copied to the output directory selected in the app.

## Input project requirements

- The ZIP must contain package.json, either at its root or inside a single top-level directory.
- package.json must define a build script under scripts.build.
- The app expects a non-empty dist directory after the build.
- Project dependencies must be installable through npm.
- Projects that require native modules or build tools unavailable on Android/Termux may not build successfully.

### Example package.json

~~~json
{
  "scripts": {
    "build": "vite build"
  },
  "devDependencies": {
    "vite": "^6.0.0"
  }
}
~~~

This is only an example. Your project's actual build command depends on its framework and configuration.

## Troubleshooting

**The app says Termux is not installed**
- Install Termux and open it at least once.
- Make sure your Termux distribution supports the RUN_COMMAND service.

**The status remains WAITING or the command does not start**
- Check allow-external-apps=true in termux.properties.
- Run termux-reload-settings.
- Verify the RUN_COMMAND permission with ADB.
- Confirm that Termux is installed and can be opened.

**Node.js or OpenSSL errors**
~~~bash
pkg update && pkg reinstall openssl nodejs-lts -y
node -v
npm -v
~~~

**The build fails**
- Select and copy the build log in the app.
- Inspect build.log on the device.
- Confirm package.json contains scripts.build.
- Check available storage and internet connectivity for dependency installation.

**No dist directory is generated**
- Try running npm run build manually inside Termux in the project directory.
- Confirm that the project's build command actually outputs a dist directory.

## Privacy and security

- The selected ZIP is extracted on your device.
- Dependency installation and build commands run locally in Termux.
- The app requires file access and permission to invoke Termux commands.
- ZIP extraction validates canonical output paths to prevent archive entries from escaping the project directory.
- Only build projects from sources you trust. npm lifecycle scripts and build scripts can execute code during installation or compilation.

## Build the APK from source

The project uses Kotlin and the Android Gradle Plugin. To build the debug APK in an environment with Android SDK and Java 17 installed, run:

~~~bash
gradle --no-daemon assembleDebug
~~~

The APK is generated at:

~~~text
app/build/outputs/apk/debug/app-debug.apk
~~~

The repository's GitHub Actions workflow builds the APK on pushes to main and on manual workflow runs, then uploads it as a workflow artifact. Release publishing is configured in the workflow for its designated release trigger.

## Project information

- Name: NPM Builder
- Android application ID: com.sdprojectgh.chatgptnpm
- Current source version: 1.0.4
- Minimum Android version: Android 8.0 (API 26)
- Application language: Kotlin
- Build execution environment: Termux

## Contributing and bug reports

Use the repository's GitHub Issues to report bugs or suggest improvements. When reporting a build failure, include your Android version, Termux version, and the complete build log after removing any private information.

## Repository

[SDprojectGH/chatGPTNPM](https://github.com/SDprojectGH/chatGPTNPM)
