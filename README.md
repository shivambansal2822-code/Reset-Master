# RESET MASTER

RESET MASTER is an Android Enterprise utility for starting a factory reset only when this app has explicitly been provisioned as the device **Device Owner**.

## Important limitations

- Installing the APK or enabling ordinary Device Administrator does not grant Device Owner status.
- An ordinary app cannot silently grant itself Device Owner privileges or bypass Android security controls.
- Factory reset permanently erases data. Use only on a device you own or are explicitly authorized to manage.
- Provisioning requirements vary by Android version and manufacturer software.

## Build

GitHub Actions builds a debug APK on every push to `main` and uploads it as the workflow artifact `reset-master-debug-apk`.

Local build requirements: JDK 17 and Gradle 8.9.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Development provisioning

On a clean test device in the appropriate initial setup state, install the APK and, where Android permits, use ADB for development provisioning:

```bash
adb install app-debug.apk
adb shell dpm set-device-owner com.resetmaster.app/.ResetDeviceAdminReceiver
```

If Android rejects provisioning, do not attempt to bypass the restriction. Use the official Android Enterprise provisioning process.

After successful provisioning, open RESET MASTER, verify the Device Owner status, and confirm the on-screen erase prompt to start the reset.

## Target handset

The intended test handset is OPPO F35 (model CPH2931). This app uses standard Android Enterprise APIs; actual support depends on the installed Android/ColorOS build and OEM policy.
