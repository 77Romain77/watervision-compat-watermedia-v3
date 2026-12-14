# RELEASE 1.2.3
- Move WaterVision video cache control to the synced server configuration. The client setting is ignored and caching defaults to off.

# RELEASE 1.2.2
- Disable WaterVision's persistent HTTP video cache by default. Set cacheVideos=true in config/watervision-client.properties to restore cache reuse and the full-download fallback.

# RELEASE 1.2.1
- Play relative file paths inside the recipient's game instance using the existing server command.
- Remove client-side playback commands and report missing or unreadable local videos.

# RELEASE 1.2.0
- Port fullscreen and overlay playback to WaterMedia 3.0.4.
- Require the matching WaterMedia Binaries generation on clients.
- Keep sequential streaming and cache fallbacks and honor WaterMedia site lists.
- Use WaterMedia's native hardware and software decoder selection.

# RELEASE 1.1.1
- Keep native WaterMedia streaming first after checking the local cache.
- Remove background cache downloads competing with streaming.
- Cancel cache requests and proxy transfers when closing or changing playback method.
- Bound cache HTTP requests, clean incomplete files, and report slow loading after 15 seconds.
- Preserve upstream range support headers and add local HTTP regression tests.

# RELEASE 0.1.0-alpha
- ✨ Renamed `/video ...` command to `/playvideo ...` and `/videoclient ...` command to `/playvideoclient ...` 
- ✨ Added /playoverlay and /stopoverlay commands to play videos in the overlay (no fullscreen).
  - Resolution its limited to the game's current aspect ratio
- ✨ Added /stopvideo to stop active video (including videos played by the client)
- ✨ Added support for commandblocks (only for `/playvideo`, `/stopvideo`, `/playoverlay`, `/stopoverlay`)
- 🛠️ Reduced minimal required forge/fabric/neoforge version 

# RELEASE 0.0.1-alpha
- ✨ Added /video and /videoclient commands to play videos from URLs.
- 🎨 Implemented customizable loading animation feature.
- 🛠️ Initial release of WaterVision mod.