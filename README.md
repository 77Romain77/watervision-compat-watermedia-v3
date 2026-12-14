# WaterVision TFOT 1.2.3 - WaterMedia 3.0.4

WaterVision plays fullscreen cinematics and video overlays in Minecraft Forge 1.20.1.

## Target environment

- Minecraft 1.20.1, Forge 47.4.6 in development, Java 17.
- WaterMedia 3.0.4 and WaterMedia Binaries 3.0.4 on the client.
- WaterVision TFOT on the client and on the server that sends playback commands.
- Optional: Simple Voice Chat 1.20.1-2.6.16 / voicechat_api 2.6.13+ and RegionMusic Client.

The client dependency on WaterMedia is pinned to 3.0.4; test subsequent releases before widening it. FFmpeg Binaries is required client-side only. Do not mix the former 3.0.0.23 jars with this build.

## Quick start for TFOT

1. Install WaterVision TFOT 1.2.3 on the client and on the server for normal deployment. Clients also need WaterMedia 3.0.4 and WaterMedia Binaries 3.0.4.
2. Use the launcher to install each cinematic in the player's Minecraft instance, either at its root or in a folder such as `tfot_video/`.
3. Run the server command from the console, an authorized script, or as an operator with permission level 4:

```text
/playvideo "tfot_video/Maître Crystal_v2.mp4" 7Romain7
```

The server sends the path; each targeted client plays its own copy. No download or browser link is used for local videos. A 1.2.3 client can test local playback on an older compatible server without restarting it, but the server needs 1.2.3 to control the cache setting.

## WaterMedia 3.0.4 migration

- Fullscreen and overlay playback use `PlayerAPI`; FFmpeg readiness uses `CodecsAPI`.
- WaterMedia controls hardware decoding and its fallback to software. If black frames persist on a particular GPU, compare against `hardwareAccel = false` under `[codecs.ffmpeg]` in the client's `config/watermedia.toml`, with the game restarted.
- WaterVision honors WaterMedia's blocked status. When a WaterMedia site list is enabled, WaterVision defers to the native player for remote URLs so it cannot change the site being checked by sending the media through localhost or a file.
- Server commands, packet formats and cinematic UI are retained. Playback commands on the client have been removed.

## Fullscreen cinematic features

### HTTP proxy and persistent cache

WaterVision's disk cache is disabled by default. On the dedicated server, stop the server
and edit `<world>/serverconfig/watervision-server.toml`, then restart it so Forge loads
and syncs the server settings:

```toml
[video_cache]
cacheVideos = false
```

With the default, WaterVision tries native HTTP(S) streaming and then the streaming proxy when
allowed by WaterMedia's site lists. It does not read or write its video cache, and it does not
download a full file as a fallback. Existing cache files stay on disk. A video's configured
HTTP(S) browser link can still be shown when playback closes. Local files are played directly.

Only the server setting applies in multiplayer. A missing setting or unavailable server
config leaves the cache disabled, including when a new client joins an older server.
The client file `config/watervision-client.properties` remains for volume; a legacy `cacheVideos` entry has no effect.

Set `cacheVideos = true` on the server to restore the following chain for direct HTTP(S) videos when WaterMedia
site lists are disabled. This setting does not affect WaterMedia's own cache:

```text
1. Check for a valid local cache before opening any remote player (validation capped at 5 seconds).
2. If no usable cache exists, try native WaterMedia streaming from the original URL.
3. If native playback fails before the first frame, use the local 127.0.0.1 streaming proxy.
4. Only if proxy playback fails, stop its transfers and download one complete local file.
5. Play the complete cached file. An unreadable initial cache falls back to native streaming.
```

The cache is stored in:

```text
<minecraft folder>/watervision-cache/
```

Cached files are validated with the available remote metadata:

- `ETag`
- `Last-Modified`
- `Content-Length`

Incomplete downloads are rejected and temporary files are cleaned up on failure/cancellation.
There is no background full download during native or proxy streaming. Consequently,
successful streaming does not populate WaterVision's persistent cache; the complete-download
fallback does. Skipping/closing a cinematic interrupts cache requests and closes proxy transfers.
The proxy forwards the upstream `Accept-Ranges` header instead of claiming range support.

After 15 seconds without a first image, a wrapped French loading message explains that the
connection or video host may be slow. The timer spans retries and does not change their thresholds.
Cache HTTP connections are bounded to 5 seconds and complete downloads to 10 minutes.

Run `bash scripts/test-network.sh` with Java 17 for the local HTTP regression tests.
Full rendering and native WaterMedia behavior still require in-game testing.

### Playback controls

When `allow_controls = true`:

- `Space`: pause or resume.
- `Arrow Right`: seek forward by 5 seconds.
- `Arrow Left`: seek backward by 5 seconds.

A short cooldown prevents excessive seek requests.

### Cinematic volume

- `Arrow Up`: increase the client cinematic volume.
- `Arrow Down`: decrease the client cinematic volume.
- The client preference is stored and reused for later cinematics.
- The command volume remains the server-provided base volume.

Effective volume:

```text
command_volume * client_cinematic_volume / 100
```

### Safe skip

When `allow_exit = true`, the player must hold `Escape` for about two seconds. A progress indicator is displayed while holding the key.

### Dynamic tips

The tips panel adapts to the enabled controls and can be toggled with `K`.

### Exclusive cinematic audio

While a fullscreen cinematic is active:

- existing Minecraft sounds are paused;
- new Minecraft sounds are muted at the sound-engine level;
- received Simple Voice Chat audio is cancelled when the optional API is present;
- RegionMusic is paused through `RegionMusicClientApi.setPaused("watervision", true)` when a compatible RegionMusic build is installed.

At the end of the cinematic, RegionMusic receives:

```java
RegionMusicClientApi.setPaused("watervision", false);
```

The integration is reflection-based, so RegionMusic remains optional. No Minecraft volume value is written to `options.txt`.

## Commands

### `/playvideo`

```text
/playvideo <"source"> <targets> [volume] [speed] [stretch_video] [game_fade_duration] [video_fade_duration] [allow_controls] [allow_exit]
```

This server command uses the existing permission checks. A source may be an existing WaterMedia URI or a relative file path.
The receiving client resolves relative paths inside its own Minecraft instance. Spaces and accents can be used as written.
Only HTTP and HTTPS sources can display the browser link at the end of playback.

```text
/playvideo "Maître Crystal_v2.mp4" 7Romain7
/playvideo "cinematiques/quetes/Maître Crystal_v2.mp4" 7Romain7
/playvideo "https://example.com/video.mp4" 7Romain7
```

The server also provides `/stopvideo <targets>`, `/playoverlay "<url>" <targets>`, and `/stopoverlay <targets>`. There are no client-side playback commands.

## Runtime validation checklist

Before deploying this branch, test:

1. Client startup with WaterMedia 3.0.4 and Binaries 3.0.4.
2. A direct remote MP4.
3. A local MP4, at the instance root and in a subfolder, with spaces and accents in the filename.
4. Proxy fallback with caching off; cache reuse and full-download fallback with caching enabled.
5. Pause, resume, seek, volume and hold-to-skip.
6. Natural video completion and forced closure.
7. Several consecutive cinematics to verify resource release.
8. The video overlay.
9. Minecraft audio restoration.
10. Simple Voice Chat mute and restoration.
11. RegionMusic pause and exact resume position.
12. Oculus/Embeddium rendering with the TFOT client pack.

Useful successful log entries include:

```text
WaterVision player created [cinematic-ui-watermedia-304-sequential-loading]
WaterVision player resumed [cinematic-ui-watermedia-304-sequential-loading]
WaterVision first frame ready [cinematic-ui-watermedia-304-sequential-loading]
WaterVision first video texture rendered [cinematic-ui-watermedia-304-sequential-loading]
WaterVision RegionMusic compatibility enabled
WaterVision RegionMusic pause: active=true
WaterVision RegionMusic pause: active=false
```

## License

This mod is licensed under the PolyForm Strict License 1.0.0.
