# 🎵 Spotifly Feature Roadmap & Enhancement Plan

This document tracks planned features, user experience enhancements, and architectural expansions for **Spotifly** (native Android music player built with Jetpack Compose & AndroidX Media3).

---

## 🧭 Architecture Overview

* **UI Layer**: Jetpack Compose (Material3 dark aesthetic, custom color tokens, edge-to-edge support).
* **Audio Engine**: AndroidX Media3 (`MediaSessionService`, `ExoPlayer`, `MediaController`).
* **Content Providers**: Online streaming (JioSaavn / iTunes fallback), Local MediaStore scanner, LRCLIB synchronized lyrics, RSS podcast feeds.
* **Smart Audio**: Offline caching, 5-band Equalizer, Bass Boost, Crossfade, Volume normalization, and PCM-based Vibe Vector similarity autoplay.

---

## 🎯 Prioritized Feature Tracks

### 1. Visual Polish & "Dark Cinematic" Redesign Track

*(Based on [AGENT_IMPLEMENTATION_BRIEF.md](file:///home/kulosa/.gemini/antigravity/worktrees/MUSIC%20PLAYER/general_greeting/docs/AGENT_IMPLEMENTATION_BRIEF.md), [dark_cinematic_visual_reference.png](file:///home/kulosa/.gemini/antigravity/worktrees/MUSIC%20PLAYER/general_greeting/docs/dark_cinematic_visual_reference.png), [ui_concept_overview.jpg](file:///home/kulosa/.gemini/antigravity/worktrees/MUSIC%20PLAYER/general_greeting/docs/ui_concept_overview.jpg), and [ui_concept_radial_player.jpg](file:///home/kulosa/.gemini/antigravity/worktrees/MUSIC%20PLAYER/general_greeting/docs/ui_concept_radial_player.jpg))*

| Feature | Description | Key Components & Files | Complexity |
| :--- | :--- | :--- | :--- |
| **Dark Cinematic Design System** | Update app theme to obsidian black (`#08080B`), elevated card surfaces (`#17171D`), crimson (`#FF315B`) & violet (`#9B5CFF`) accents, 14–20 dp rounded corners, and 8 dp spacing scale. | `Theme.kt`, `Color.kt`, `Type.kt` | Medium |
| **Circular Vinyl Artwork & Radial Arc Seekbar** | Now Playing layout featuring circular disc artwork framed by a sweeping 360° or 180° radial orbital seekbar with glowing thumb and timestamp badge. | `FullPlayerModal.kt`, `RadialSeekbar.kt` | High |
| **Concentric Neon Play/Pause Button** | Custom animated play/pause transport button with multi-layered pulsing neon glow rings in `#FF315B` crimson. | `FullPlayerModal.kt`, `GlowButton.kt` | Medium |
| **Audio-Reactive Visualizer Engine (2D & 3D)** | Real-time audio engine reacting to live audio data (Android `Visualizer`/FFT) with 3 selectable modes: **2D Spectrum** (vertical frequency bars), **2D Waveform** (oscillating sound wave between title and controls), and **3D Immersive Radial** (circular particle depth spectrum). | New Visualizer engine, `FullPlayerModal.kt`, `VisualizerView.kt` | High |
| **Floating Frosted-Glass Pill Bottom Nav** | Detached floating pill navigation bar with frosted dark glassmorphism, glowing crimson active tab pill, and icon indicators. | `MainScreen.kt`, `FloatingNavBar.kt` | Medium |
| **Cinematic Home Feed Overhaul** | Hero widescreen "Top Trending" concert banner, filter chips (`All`, `Popular`, `Trending`, `New Release`), and sleek pill-shaped "Top Playlists" rows. | `HomeScreen.kt` | Medium |
| **Arc Mosaic Discovery Showcase** | Curved radial album mosaic arc for curated discovery / onboarding ("Discover Music Made For You"). | `DiscoveryArcScreen.kt` | Medium |
| **Persistent Mini-Player Polish** | Polished sticky mini-player with thin accent progress indicator, track thumbnail, and seamless expansion animation into Now Playing. | `MiniPlayer.kt`, `MainScreen.kt` | Low–Medium |
| **Drag-and-Drop Queue Reordering** | Replace manual up/down buttons with fluid touch-and-drag handles for effortless queue reordering. | `QueueBottomSheet.kt`, `MusicController.kt` | Medium |
| **Shareable Story / Card Generator** | Generate visual image cards (album artwork, song details, audio waveform, glowing lyrics) formatted for Instagram Stories / WhatsApp status. | `ShareUtils.kt` | Medium |

---

### 2. Discovery & Content Intelligence

| Feature | Description | Key Components & Files | Complexity |
| :--- | :--- | :--- | :--- |
| **Global & Regional Top Charts** | Add curated shelves (Top 50 Global, Viral Hits, New Releases) directly on the Home tab using public chart feeds. | `HomeScreen.kt`, `OnlineMusicService.kt` | Medium |
| **"Fans Also Like" / Related Artists** | Enrich artist profiles with a related artists graph powered by open music databases (e.g., MusicBrainz or Last.fm). | `ArtistDetailScreen.kt` | Medium |
| **Search by Lyrics** | Allow users to type memorable lyric phrases into the search bar to locate songs when the title or artist is unknown. | `SearchScreen.kt`, LRCLIB query engine | Low–Medium |

---

### 3. Power-User & Offline Management

| Feature | Description | Key Components & Files | Complexity |
| :--- | :--- | :--- | :--- |
| **Granular Storage & Cache Dashboard** | Dedicated management screen showing exact disk allocations (downloaded songs, podcast episodes, image cache, audio buffers) with single-tap deletion. | `OfflineMusicManager.kt`, `AudioSettingsScreen.kt` | Medium |
| **Playlist Backup, Export & Import** | Support importing/exporting `.m3u` playlists, JSON schema backups, and parsing public playlist URLs. | `PlaylistRepository.kt` | Medium |
| **Smart Sleep Timer Fade-Out** | Instead of an abrupt stop, progressively taper audio volume over the final 30 seconds before pausing playback. | `MusicController.kt` | Low |

---

## ⏸️ Deferred / Backlog (Saved for later)

The following items are deferred to be revisited at a later date:

| Feature | Category | Notes |
| :--- | :--- | :--- |
| **Android Auto Integration** | Ecosystem | Upgrade `MusicPlaybackService` to `MediaLibraryService` with automotive tree browsing. |
| **Local Cast / UPnP / DLNA** | Ecosystem | Wireless local network streaming to Chromecast, Smart TVs, and UPnP renderers. |
| **Spotify-Style Soundcodes / QR Scanner** | Visual / Social | Scannable code generation and camera scanner for `spotifly://` deep links. |
| **Podcast Chapter Markers** | Podcasts | RSS/ID3 chapter marker parsing and seekbar milestones (no podcast updates for now). |
