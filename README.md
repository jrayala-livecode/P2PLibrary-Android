# P2PLibrary for Android

Native Android client (Kotlin, Compose, Media3) for a self-hosted P2PLibrary server. Android 8.0 or newer.

> **Security warning.** The server has no login and speaks plain HTTP. Anyone who can reach it can
> use it, including starting downloads and changing playlists. Keep it on your home network or a VPN.
> Never forward port 8787 or put it on the public internet.

## Features

- Library, search, album, artist and song pages
- Background playback: notification, lock screen, headset, audio focus, queue, shuffle, repeat
- Missing songs: the server downloads them, the app shows progress and plays when ready
- History and scrobble progress
- Home, explore, related
- Playlists, downloads monitor, multi-select
- Android Auto browsing and voice play

Not included: offline downloads.

## 1. Run the server

You need Docker and a running [slskd](https://github.com/slskd/slskd) with your completed music
folder **shared** (Soulseek bans clients that only download).

In a copy of the [P2PLibrary server](https://github.com/jrayala-livecode/P2PLibrary):

```bash
cp example.env .env
# edit: SLSKD_URL, SLSKD_API_KEY, LIBRARY_PATH, SLSKD_COMPLETED_PATH
# slskd on the same machine: SLSKD_URL=http://host.docker.internal:5030
docker compose up -d --build
curl http://localhost:8787/api/health
```

The server's own README lists the optional MusicBrainz and Last.fm settings.

## 2. Install the app

Download the APK from [Releases](https://github.com/jrayala-livecode/P2PLibrary-Android/releases/latest)
and open it on the phone (allow installs from your browser or file manager). Not on F-Droid yet.

If you build it yourself, sign `app-release-unsigned.apk` with your own key
(`apksigner sign --ks <your.keystore> app-release-unsigned.apk`). Never commit the key.

## 3. Connect

Enter the server address on first launch, tap **Test connection**, then save.

| Where you are | Address |
|---|---|
| Same Wi-Fi | `http://<server LAN address>:8787` |
| Tailscale | `http://<machine name>:8787` or the machine's `100.x.y.z` address |
| HTTPS (for example `tailscale serve` or your own reverse proxy on the VPN) | `https://<host name>` |

For Tailscale, install it on the server and the phone and sign both into the same tailnet. Do not
use `tailscale funnel`: it publishes the server to the internet. HTTPS certificates must be trusted
by Android; self-signed ones are refused.

## Android Auto

Apps installed outside Google Play are hidden by default. In Android Auto settings, tap the version
number until developer mode turns on, then enable **Unknown sources** in the developer menu.

## Privacy

No analytics, ads or tracking. The app talks to your server and loads pictures from the addresses
the server returns; some artist pictures come from public websites.

## Build

JDK 17 or newer (built with 21) and an Android SDK with platform 37.1.

```bash
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew lint testDebugUnitTest assembleDebug assembleRelease
```

Tests run on the JVM (JUnit, MockWebServer, Robolectric). There are no on-device tests.

## License

[GPL-3.0-or-later](LICENSE).
