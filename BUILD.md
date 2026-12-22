# Building VoiceKey 1.2

Original toolchain: Windows PowerShell 7, JDK 17, Android SDK Platform 35, Android SDK Build Tools 35, Shizuku API 13.1.5. The APK was compiled directly using aapt2, javac, D8, zipalign and apksigner.

For a fresh build install [Android SDK / Studio](https://developer.android.com/studio), JDK 17, SDK Platform 35 and Build Tools 35. Download Shizuku's API artifacts from Maven Central (check the [upstream API project](https://github.com/RikkaApps/Shizuku-API) before using): `dev.rikka.shizuku:api:13.1.5`, `dev.rikka.shizuku:provider:13.1.5`, and the same-version `shared` and `aidl` AARs. Extract the `classes.jar` file from each AAR into a separate directory.

The included build script accepts paths explicitly and does not download tools, install anything on your phone, or use the original developer's signing key. Use PowerShell 7:

```powershell
.\build.ps1 -SdkRoot <your-Android-SDK> -JavaHome <your-JDK-17> -DepsDir <directory-with-api-provider-shared-aidl-subfolders>
```

Each dependency subfolder must contain its `classes.jar` (e.g. `api/classes.jar`). Use Build Tools 35.0.0. The output is `obj/aligned.apk` (unsigned). Sign it with your own Android development key using apksigner as described in the [Android signing documentation](https://developer.android.com/studio/publish/app-signing). Do not share your keystore or passphrase, and do not commit generated files.

The provided APK's signing certificate is not shared as a private key. A self-built APK signed with a different key cannot update the prebuilt APK in place; stop the listener and uninstall the previous app before installing another signed build. Do not uninstall unrelated apps.

The public path-parameterized build script follows the original local build procedure. It has not been tested on another machine.
