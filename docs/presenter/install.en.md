# Installing the demo app on a Galaxy Watch7 from a Windows laptop

Instructions for the presenter. About 20 minutes the first time and 2 minutes for every later update. Steps 1–4 are done once; to update the app, repeat only steps 5–7.

Placeholders: `<IP>`, `<PORT>`, `<CODE>` are the values the watch shows; use your own. Never send these values in chats or e-mails.

## What you need

- A Galaxy Watch7 charged above 50 %.
- A Windows laptop and the watch on the same Wi-Fi network. If the office Wi-Fi keeps devices from seeing each other (step 4 or 5 fails), turn on a hotspot on your phone and connect both the laptop and the watch to it.
- The app file: open the link the developer sent (a release page on GitHub), download `app-debug-v<number>.apk` and save it as `C:\watchdemo\app-debug.apk` (create the folder `C:\watchdemo`). If the browser warns about the file type, choose "Keep". For every update the developer sends a new link; save the file under the same name.
- Google's `platform-tools` (step 1).

## Step 1. Tools on the laptop (once)

1. Open https://developer.android.com/tools/releases/platform-tools and download "SDK Platform-Tools for Windows" (a zip file).
2. Unpack it so that a folder `C:\platform-tools` exists with `adb.exe` inside.
3. Open the Start menu, type `PowerShell`, start Windows PowerShell and run:

```powershell
cd C:\platform-tools
.\adb.exe version
```

Expected: the first line is `Android Debug Bridge version 1.0.41` or newer. If Windows asks for network permission, allow it for private networks.

If `adb.exe` does not start (blocked by a corporate policy), stop and tell the developer: another install route needs a different laptop.

## Step 2. Developer mode on the watch (once)

1. On the watch: Settings → About watch → Software.
2. Tap the "Software version" line quickly 5–7 times until a message says developer mode is on.
3. Go back to Settings: "Developer options" now appears at the bottom of the list.

## Step 3. Debugging over Wi-Fi on the watch (once)

In Settings → Developer options turn on:

1. "ADB debugging" — confirm.
2. "Turn off automatic Wi-Fi" — so the watch keeps Wi-Fi on when the phone is nearby.
3. "Wireless debugging" — confirm; if asked about the network, choose "Always allow on this network".

Make sure the watch is connected to Wi-Fi: Settings → Connections → Wi-Fi.

## Step 4. Pairing the watch with the laptop (once)

1. On the watch: Developer options → Wireless debugging → "Pair new device". The watch shows a 6-digit code and an address of the form `<IP>:<PORT>`. Keep that screen open while you do the next item.
2. In PowerShell (folder `C:\platform-tools`):

```powershell
.\adb.exe pair <IP>:<PORT>
```

At the prompt `Enter pairing code:` type the code from the watch. Expected: `Successfully paired to <IP>:<PORT>`.

3. On the watch go back one screen, to "Wireless debugging". It shows a different address `<IP>:<PORT>` — the port differs from the pairing one. That is the address to use from now on.

## Step 5. Connecting (every time)

```powershell
cd C:\platform-tools
.\adb.exe connect <IP>:<PORT>
.\adb.exe devices
```

Expected: `connected to <IP>:<PORT>`, and in the `devices` list one line ending in `device` (not `offline`, not `unauthorized`). If the watch asks "Allow debugging from this computer?", choose "Always allow".

The port changes after the watch reboots or wireless debugging is turned off: look up the new address on the "Wireless debugging" screen and repeat this step. Pairing again (step 4) is not needed.

## Step 6. Installing the app (every time)

```powershell
.\adb.exe install -r C:\watchdemo\app-debug.apk
```

Expected: the last line is `Success`. It takes up to a minute. The `-r` option updates an installed app in place; the saved answer stays.

## Step 7. Check

1. On the watch press the Home button and open the app list.
2. Find "Intellias Demo" and tap it.
3. The question "How do you feel today?" with three faces must appear, with "Intellias" above it. After an update the app may show the saved answer with a "Change" button: tap "Change" to start from the question.
4. Leave the app open for a minute: the screen must not dim.

Tell the developer: installed, starts, which version (file name or date received).

How to prepare the app and what to tap during the demo is in the script `demo-script.en.md` in this folder.

## If something fails

| Symptom | What to do |
|---|---|
| `adb.exe` is not recognised / does not start | You are not in `C:\platform-tools`: run `cd C:\platform-tools`. If a policy blocks it, tell the developer. |
| `pair` says `Failed` or hangs | The "Pair new device" screen on the watch closed: open it again, the code and port are new — repeat step 4. |
| `connect` says `failed to connect` or `cannot connect` | Check that the watch and the laptop are on the same Wi-Fi, and that you took the address from the "Wireless debugging" screen, not from "Pair new device". Turn "Wireless debugging" off and on, read the new address. If that does not help, use a phone hotspot for both devices. |
| `devices` shows `offline` | `.\adb.exe kill-server`, then step 5 again. |
| `devices` shows `unauthorized` | Confirm the permission prompt on the watch, then `.\adb.exe devices` again. |
| `install` ends with `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | The file is signed with a different key. Run `.\adb.exe uninstall com.intellias.watchdemo`, then step 6 again. The saved answer is lost. |
| `install` says the installation is blocked, or the watch shows a block | On the watch: Settings → Security and privacy → "Auto Blocker" — turn it off, repeat step 6. Whether this item exists on the Watch7 is not verified; if it is missing, tell the developer. |
| The screen dims while the app is open | Tap the screen, open the app again and tell the developer. |
| The app is not in the list | Scroll the list to the end; if it is missing, repeat step 6 and check for `Success`. |
| The watch shows no address / the screen goes dark | Tap the screen to wake it and open "Wireless debugging" again. |

## After the demo

Developer mode can stay on; to turn it off: Developer options → "Turn off developer mode". To remove the app:

```powershell
.\adb.exe uninstall com.intellias.watchdemo
```
