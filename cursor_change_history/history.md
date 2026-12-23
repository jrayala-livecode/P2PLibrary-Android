// This file is used by cursor to log all prompt requests and code operations as a change history.
// For each prompt and operation, cursor will append entries in the following format:
//
// <PromptID>. Prompt: <prompt text>
// <PromptID>. Operation: <summary of code generated and reasoning>
//
// Cursor will automatically fill this file as changes are made.

1. Prompt: Build a native Android client for P2PLibrary, F-Droid-ready. Work autonomously through all milestones (1 server setup, 2 library/search/detail pages, 3 playback, 4 history + scrobble, 5 home/explore/related, 6 playlists/downloads/multi-select, 7 Android Auto).
1. Operation: M1 — Gradle scaffold (pinned versions, version catalog), ServerUrl validation with public-cleartext warning, DataStore-backed ServerStore, health check, setup screen, AppGraph composition root. Tests: ServerUrlTest, SetupScreenTest (Robolectric + MockWebServer).

2. Prompt: M2 — library, search, album/artist/song pages.
2. Operation: Catalog DTOs mirroring server items.ts, LibraryApi/CatalogApi, sparse paging (PagedList) keeping scroll position, loading/empty/error states with Retry-After handling, Library (tabs, sort, filter, A–Z), Search, Album, Artist, Song screens, navigation shell. Tests: CatalogApiTest (MockWebServer).

3. Prompt: M3 — background playback, notification, lock screen, headset, audio focus, queue, shuffle, repeat; missing song shows progress and auto-plays.
3. Operation: MediaLibraryService + ExoPlayer; ResolvingDataSource blocks the loader on /api/play + job polling so the player buffers then starts itself; no load retry for failed fetches; PlayOrder shuffle order (play next stays next); skip after song failures (max 3 in a row); Stop only if server has cancel route; mini player, now playing, queue UI. Tests: TrackResolver, PlayOrder, JobCanceller, real-player MockWebServer integration, Compose NowPlaying.

4. Prompt: M4 — history and scrobble progress.
4. Operation: ListenApi (POST /api/history, /api/scrobble/progress); ListenReporter posts history once per play and progress every 5 s, position capped at time actually heard. Tests: ListenReporterTest incl. MockWebServer body shapes.

5. Prompt: M5 — home, explore, related.
5. Operation: DiscoveryApi (home, explore, related), Home (listen again, recent), Explore (suggestions), related shelves on album/artist/song pages that load separately and never block the page. Tests: DiscoveryApiTest.

6. Prompt: M6 — playlists, downloads monitor, multi-select.
6. Operation: PlaylistApi/DownloadApi, MusicActions (add to playlist, download, download release), Playlists tab + playlist page (rename, delete, reorder, remove), Downloads monitor polling while visible, long-press multi-select with bulk bar; nav split into AppNavHost/BottomBar. Tests: MusicActionsTest (MockWebServer), SelectionTest (Compose).

7. Prompt: M7 — Android Auto browsing.
7. Operation: browse/ (LibraryBrowser: For you, Albums, Artists, Playlists, search, voice play; read-only), playback/LibraryCallback split from PlaybackService; a single pick queues its list. automotive_app_desc + manifest meta-data. Robolectric + MockWebServer tests.

8. Prompt: Create a repo. Upload it, make an APK release and publish it.
8. Operation: Fixed release-blocking lint (voice "play from search" intent filter and handler), README install steps, F-Droid metadata draft; published GitHub repo and signed v0.1.0 APK release.
