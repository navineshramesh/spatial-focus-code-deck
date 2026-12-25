# Spatial AI Focus & Code Deck

A small WebXR workspace for the PICO Browser (and any WebXR or desktop browser):
a dark star room, a 25/5 Pomodoro timer, and a glass panel that sends a snippet of
code or text to an OpenAI-compatible API and shows a short review or summary in 3D.

No build step and no install. The only dependency is Three.js 0.188.0, loaded from
jsDelivr through an import map.

## Files

```
index.html   page shell, 2D setup form, import map
style.css    styles for the 2D overlay
app.js       scene, panels, timer, AI client, desktop and VR input
README.md    this file
```

## Run it locally

Browsers will not load ES modules from `file://`, so serve the folder:

```bash
python3 -m http.server 8000      # or: npx serve
```

Open <http://localhost:8000>. You need an internet connection for Three.js and the API.

## Publish with GitHub Pages

WebXR only works over HTTPS (or `localhost`). GitHub Pages gives you HTTPS.
Create an empty repository on GitHub, then in this folder:

```bash
git init
git add index.html style.css app.js README.md
git commit -m "Add Spatial AI Focus & Code Deck"
git branch -M main
git remote add origin https://github.com/YOUR-USER/YOUR-REPO.git
git push -u origin main
```

In the repository, go to **Settings > Pages**, choose **Deploy from a branch**,
select `main` and `/ (root)`, and save. The site appears at
`https://YOUR-USER.github.io/YOUR-REPO/` after a minute or two.

## Use it on a PICO headset

1. Open the HTTPS address in **PICO Browser**.
2. Select **Key & snippet** and enter your API key and code *before* entering VR.
   Pasting and typing are much easier on the flat page.
3. Select **Enter VR** and allow the permission prompt.
4. Point at a button and pull the trigger (or pinch, with hand tracking).

To test from your computer without publishing, turn on developer mode and USB
debugging on the headset, connect it, run `adb reverse tcp:8000 tcp:8000`, and open
`http://localhost:8000` in the headset.

## Controls

Desktop:

```
+--------------------+---------------------------------------------+
| Input              | Action                                      |
+--------------------+---------------------------------------------+
| Click              | Press a button or edit a field              |
| Drag               | Look around                                 |
| W A S D / arrows   | Move                                        |
| Mouse wheel        | Scroll the AI result (pointer over it)      |
| Space              | Start or pause the timer                    |
| R                  | Reset the timer                             |
| F / B              | Focus mode / Break mode                     |
| C                  | Recenter the view                           |
| Ctrl+V             | Paste into the snippet                      |
| Ctrl+Enter         | Review the snippet                          |
| Esc                | Close the setup form                        |
+--------------------+---------------------------------------------+
```

VR:

```
+--------------------+---------------------------------------------+
| Input              | Action                                      |
+--------------------+---------------------------------------------+
| Trigger / pinch    | Press a button or edit a field              |
| Thumbstick up/down | Scroll the AI result                        |
| Grip (squeeze)     | Bring the panels in front of you            |
+--------------------+---------------------------------------------+
```

Selecting a field in VR opens a built-in keyboard with a symbols page for code.
Its cursor stays at the end of the text.

## AI settings

The defaults are `https://api.openai.com/v1` and the model `gpt-6-luna`. Change them
in **Key & snippet > Endpoint and model**, or on the Code Deck itself.

Any service works if it offers `POST {base URL}/chat/completions` and allows requests
from a browser (CORS). For a model server on your own network, note that:

- on the headset, `localhost` means the headset, not your computer;
- an HTTPS page cannot call a plain `http://` address on your network.

Each Review or Summarize is one API call, billed to your key.

## API key safety

- The key goes from your browser straight to the base URL you set. There is no
  server in between.
- **It is sent to whatever base URL is set.** Clear the key before switching providers.
- By default it is held in memory only. **Remember key** saves it unencrypted in
  `localStorage`.
- All GitHub Pages project sites under one username share an origin, so your other
  pages there could read a remembered key.
- Never put a key in the code or commit it. A key with a low spending limit is safest.
- Three.js comes from a third-party CDN. To avoid that, download the two files
  `three.module.js` and `three.core.js` into the repo and point the import map at them.

## Customise

Edit `CONFIG` (timer lengths, default model and endpoint, snippet limit) and `PROMPTS`
(review and summary instructions) at the top of `app.js`.

## Troubleshooting

```
+------------------------------+-------------------------------------------------+
| What you see                 | What to do                                      |
+------------------------------+-------------------------------------------------+
| "VR needs HTTPS"             | Use the https:// address or localhost           |
| "No VR headset found"        | Normal on a desktop without a headset           |
| "Could not reach the         | Check the URL and network; the server must      |
|  endpoint"                   | allow CORS                                      |
| "Clipboard blocked in VR"    | Exit VR and paste in Key & snippet              |
| "Couldn't start"             | Serve over http(s); check jsDelivr is reachable |
+------------------------------+-------------------------------------------------+
```

## What has been tested

Desktop Chrome, and an emulated Quest 3 headset (the IWER WebXR emulator), both with a
mocked AI endpoint. It has **not** yet been run on a physical PICO headset or against a
live API account.
