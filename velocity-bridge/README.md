# Vexoria Velocity Bridge

This is the Velocity-side companion for `backend/worker`. It polls the authenticated announcement queue and broadcasts queued messages to all online players on the proxy.

## Build
Use Java 17 and Gradle:
`gradle build`

The jar is produced in `build/libs/`. Place it in the Velocity `plugins` folder and start the proxy once to create its config.

## Configure
Edit `plugins/vexoria-bridge/config.properties`:
- `apiUrl`: deployed Cloudflare Worker URL.
- `pluginKey`: same private value as the Worker secret `PLUGIN_SHARED_KEY`.

Keep this key private. Never put it in the Android APK or publish it.
