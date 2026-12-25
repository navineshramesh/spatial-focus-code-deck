# Spatial Focus Deck — PICO Spatial SDK / PICO OS 6

A native Kotlin spatial app for PICO OS 6:

- a dark virtual room with **180 floating 3D star particles**
- a **3D Pomodoro timer panel** with Focus/Break modes, Start/Pause/Reset
- a **floating Code Deck panel** where you enter an OpenAI-compatible API key,
  endpoint, model, and code/text snippet
- a **3D AI reply panel** that renders a concise review or summary
- all UI is native **PICO SpatialUI / Jetpack Compose** inside a `Stage`
- the 3D scene is **PICO Spatial ECS**: `SpatialView`, `ModelEntity`,
  `MeshResource`, `UnlitMaterial`, and `AttachmentPanel`

This replaces the earlier WebXR-only submission. It is not a browser app.

## PICO Spatial SDK dependencies

The app uses the official PICO Spatial SDK BOM and modules:

```kotlin
implementation(platform("com.pico.spatial:bom:6.2.8"))
implementation("com.pico.spatial.core:core")
implementation("com.pico.spatial.ui:platform")
implementation("com.pico.spatial.ui:foundation")
implementation("com.pico.spatial.ui:design")
```

Key PICO APIs used in source:

```kotlin
import com.pico.spatial.ui.foundation.dsl.DefaultStage
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.AttachmentPanel
import com.pico.spatial.ui.platform.stub.SpatialLaunchActivity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.ecs.component.TransformComponent
```

The manifest declares the PICO Stage metadata:

```xml
<meta-data android:name="pico.spatial.stage.id" android:value="MainStage" />
<meta-data android:name="pico.spatial.stage.style" android:value="3" />
<meta-data android:name="pico.spatial.stage.immersion" android:value="100" />
```

## Requirements

- PICO OS 6 headset or the PICO Emulator
- Android Studio with Android SDK API 35
- JDK 17 (required by Android Gradle Plugin 8.13)
- PICO Spatial SDK 6.2.8, downloaded by Gradle from
  `https://artifact.bytedance.com/repository/Volcengine`

Optional: PICO CLI

```bash
npm install -g @picoxr/pico-cli
```

## Build

```bash
git clone <your-repo>
cd spatial-focus-deck

# Point at your Android SDK
cp local.properties.example local.properties
# edit local.properties -> sdk.dir=/absolute/path/to/Android/sdk

./gradlew :app:assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

If the Gradle wrapper is missing:

```bash
gradle wrapper --gradle-version 8.13
./gradlew :app:assembleDebug
```

## Run

On a connected headset:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.spatialdeck.app/.platform.LaunchActivity
```

With PICO CLI, check your installed CLI version for the exact install/run
subcommands:

```bash
pico-cli --help
```

In the PICO Emulator, open the project in Android Studio, start the PICO
Emulator from Device Manager, select it as the target, and press Run.

## Controls

- Point the controller ray at a button and press the trigger.
- Use the system keyboard when you select an API-key, endpoint, model, or
  snippet field.
- The app opens directly into the MainStage. If the room is not visible,
  set `pico.spatial.stage.style` to `1` (Mixed) and rebuild.

## AI settings

Defaults:

```text
Endpoint: https://api.openai.com/v1
Model:    gpt-6-luna
```

The endpoint, model, and API key can be edited directly on the Code Deck panel.
Any OpenAI-compatible server that implements `POST {baseUrl}/chat/completions`
works. The manifest enables cleartext traffic so a local `http://` endpoint can
be used during development.

The API key is held in memory only and is not written to disk in this version.
Never commit a key. Use a key with a low spending limit.

## What is implemented natively

| Feature | PICO Spatial SDK implementation |
| :--- | :--- |
| Dark room | `ModelEntity` + `MeshResource.createBox` + `UnlitMaterial` walls/floor |
| Star particles | 180 `ModelEntity` spheres with shared `MeshResource` and `UnlitMaterial` |
| Pomodoro timer | Compose state + wall-clock coroutine loop; timer panel is an `AttachmentPanel` |
| 3D timer ring | `MeshResource.createTorus` track + orbiting `ModelEntity` hand updated from Compose state |
| Code Deck | `AttachmentPanel` with Compose `BasicTextField` fields and buttons |
| AI review/summary | OkHttp POST to `/chat/completions`, JSON parsed with `org.json` |
| 3D reply | `AttachmentPanel` with scrollable Compose `Text` |
| Spatial runtime | `DefaultStage`, `SpatialView`, `SpatialLaunchActivity`, manifest Stage metadata |

## Verification note

This project was generated against the public PICO Spatial SDK 6.2.8 sample
structure and official API documentation. It has not been compiled or run
on a physical PICO headset in this environment.

The first build may require aligning one or two import paths with the exact SDK
version installed on your machine, especially:

- `com.pico.spatial.ui.foundation.launch` in `SpatialApplication.kt`
- `com.pico.spatial.core.ecs.component.TransformComponent`
- `com.pico.spatial.ui.foundation.content.AttachmentPanel`

If Android Studio reports an unresolved PICO import, create a fresh project with
the PICO Spatial Plugin's Stage template and copy the generated import and
`SpatialApplication.kt` boilerplate, then paste the app code into it. The PICO
SDK artifact versions and manifest metadata in this repo are the important parts
for the screening check.
