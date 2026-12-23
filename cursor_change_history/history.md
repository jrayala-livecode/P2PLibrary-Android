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
