# Music Player Redesign — Agent Implementation Brief

## Project objective
Redesign the existing Android music player using a **Dark Cinematic** visual direction while preserving the current playback engine and existing working features. The goal is a polished, premium-feeling player—not a rebuild of the audio system.

**Selected direction:** Dark Cinematic  
**Visualizer preference:** Both 2D spectrum/waveform and 3D-style immersive effects.

> Treat the existing project as the source of truth. Inspect its framework, architecture, playback implementation, minimum SDK, and current navigation before making changes. Do not assume a framework or replace working playback code without a demonstrated need.

## Visual reference
See `dark_cinematic_visual_reference.png` in this package. It is a consolidated concept board created to communicate the direction and screen hierarchy. It is a design reference, not a pixel-perfect specification; adapt it to the existing app and device constraints.

## Design system

### Palette
- App background: `#08080B`
- Surface/card: `#17171D`
- Primary accent: `#FF315B`
- Secondary accent: `#9B5CFF`
- Primary text: `#F5F5F5`
- Secondary text: muted cool grey (choose a consistent accessible value)
- Use gradients sparingly: deep black → burgundy/red, with occasional violet.

### Visual language
- Cinematic, atmospheric, premium, restrained.
- Rounded cards and controls (roughly 14–20 dp radius).
- Consistent 8 dp spacing scale.
- Clear typography hierarchy and readable contrast.
- Subtle shadows, ambient glows and layered depth.
- Prefer high-quality album artwork over decorative clutter.
- Avoid excessive glassmorphism, neon everywhere, or animations that distract from listening.

### Motion
- Use short, consistent transitions (roughly 200–300 ms where appropriate).
- Crossfade artwork/background when tracks change.
- Subtle press feedback on controls.
- Smooth mini-player expansion into Now Playing.
- Respect reduced-motion / low-power settings if the app supports them.

## Screen-by-screen requirements

### 1. Home
Retain the existing Home content and reorganize it:
1. Greeting/header with profile or settings access.
2. Featured album/playlist banner with prominent artwork.
3. Jump Back In / recently played quick-access row.
4. Made For You recommendations.
5. Popular artists.
6. Recently added albums.
7. User playlists.

Design notes:
- Use horizontally scrolling artwork collections where useful.
- Give the featured item a restrained red ambient glow.
- Keep card sizes and spacing consistent.
- Show a subtle playing indicator for the active item.
- Avoid overcrowding the first viewport.

### 2. Now Playing
Make this the primary visual showcase:
- Large square album artwork.
- Background derived from the artwork, blurred and darkened enough to preserve legibility.
- Track title and artist clearly displayed.
- Seek bar with elapsed and remaining/total time.
- Previous, play/pause and next controls with a strong central play/pause affordance.
- Shuffle, repeat and favourite controls.
- A visualizer area integrated without hiding essential controls.

Interactions:
- Swipe or buttons for previous/next track, following existing app conventions.
- Expand/collapse lyrics if lyrics exist or can be supported.
- Smoothly transition artwork and background when track changes.
- Keep all playback actions wired to the existing playback state.

### 3. Visualizer
Provide selectable modes:
- **Spectrum:** vertical frequency bars.
- **Waveform:** moving waveform representation.
- **Immersive:** circular/radial 3D-style spectrum with restrained particles and depth.

Requirements:
- React to actual audio-analysis data; do not use a random looping animation as a substitute.
- Provide full-screen mode and a clear way to exit.
- Include intensity/effect controls and a low-power option.
- Use album-derived ambient colours only as a supporting layer.
- Keep controls accessible and avoid visualizer rendering blocking playback.

### 4. Search
- Prominent search field.
- Recent searches and clear-history action.
- Search results for tracks, artists and albums with artwork.
- Genre/discovery cards if supported by the current data model.
- Maintain fast filtering and clear empty/loading states.

### 5. Library
Organize existing local music and collections into:
- Playlists
- Albums
- Artists
- Liked/favourite songs
- Recently added
- Downloaded music (only if this concept exists in the current app)

Add sorting/filtering where compatible with current functionality. Support custom playlist artwork if feasible. Do not imply online streaming/catalogue features unless they already exist or are explicitly implemented.

### 6. Persistent mini-player
- Visible on the main navigation screens when a track is active.
- Album thumbnail, track title and artist.
- Play/pause and next controls (respect existing supported controls).
- Thin accent-colour progress indicator.
- Tap to expand into Now Playing.
- Smooth expansion/collapse and correct state synchronization.

### 7. Settings
Group settings into:
- Appearance and themes
- Visualizer effects and intensity
- Playback controls and behaviour
- Equalizer (only if supported by the audio stack)
- Audio quality (only if applicable)
- Library management
- About / app version

Do not add nonfunctional settings. Each control must change a real setting or be clearly marked as unavailable/not yet implemented.

## Technical architecture guidance

First inspect and document the existing stack. Preserve the current playback engine and audio-session lifecycle wherever possible.

Suggested separation of responsibilities:
1. **UI/design layer:** screens, reusable components, navigation, theming.
2. **Animation layer:** transitions, gradients, artwork effects, motion.
3. **Visualizer layer:** audio data processing and rendering.
4. **Playback layer:** current track, queue, transport controls, playback state.
5. **Library layer:** local files, metadata, artwork, playlists.

Potential implementation options, chosen only after inspecting the project:
- Use the app's existing native UI framework and rendering approach.
- 2D spectrum/waveform: Canvas or equivalent custom drawing surface.
- 3D-style radial effects: GPU-backed rendering (e.g. OpenGL ES or a suitable existing renderer), only if justified by project compatibility.
- Audio analysis: investigate Android `Visualizer` / FFT data and the current playback engine's audio-session support. Verify platform restrictions, permissions, device compatibility and lifecycle behaviour.
- Artwork: use existing metadata/artwork pipeline; cache derived colours and blurred backgrounds rather than recomputing them continuously.

Do not introduce a heavy graphics dependency without explaining why it is needed. Avoid per-frame allocations and excessive UI recomposition.

## Performance and quality targets
- Aim for smooth 60 FPS on supported devices; degrade gracefully on lower-end devices.
- No audio interruptions caused by UI or visualizer work.
- No playback regressions when navigating between screens or backgrounding the app.
- Visualizer should stop or reduce work when not visible.
- Low-power mode should reduce rendering cost.
- Avoid memory leaks, unbounded bitmap caching, and repeated artwork decoding.
- Test different screen sizes, dark-mode behaviour, accessibility contrast, and long track titles.

## Implementation phases

### Phase 0 — Audit before coding
- Inspect project structure, language/framework, build system and minimum SDK.
- Identify playback engine, audio session, queue/state model and metadata/artwork source.
- Record current screens and navigation.
- Establish a clean build and baseline behaviour.
- Report constraints and proposed file-level plan before major refactoring.

### Phase 1 — Design foundation
- Implement palette, typography, spacing, reusable cards/buttons and navigation styling.
- Keep existing functionality intact.

### Phase 2 — Home, Search and Library
- Rework layouts, artwork presentation, hierarchy and empty/loading states.
- Verify search and library behaviour.

### Phase 3 — Now Playing and mini-player
- Implement artwork-led layout, dynamic background, controls and transitions.
- Verify all transport controls and background playback.

### Phase 4 — 2D visualizer
- Implement spectrum and waveform from real audio data.
- Add lifecycle handling, intensity settings and low-power mode.

### Phase 5 — Immersive visualizer
- Implement circular/radial GPU-backed effects if the device/project supports them.
- Add full-screen mode and graceful fallback.

### Phase 6 — Polish and regression testing
- Profile frame time, memory and battery impact.
- Test playback, navigation, track changes, app background/foreground, screen rotation if supported, and different devices.
- Fix regressions before delivery.

## Acceptance checklist
- [ ] Existing music scanning/library still works.
- [ ] Existing playback, queue, seek, previous/next and background playback still work.
- [ ] Home, Search, Library, Now Playing and Settings use a consistent Dark Cinematic design.
- [ ] Mini-player remains synchronized with playback state.
- [ ] Artwork-derived background updates correctly when tracks change.
- [ ] Spectrum and waveform respond to real audio-analysis data.
- [ ] Immersive mode has a graceful fallback on unsupported devices.
- [ ] Visualizer stops/reduces work when hidden or paused, as appropriate.
- [ ] No major audio interruptions, crashes, leaks or unbounded memory growth.
- [ ] Build and basic regression tests pass.

## Agent instructions / guardrails
1. Start by auditing the actual project. Do not guess the framework from screenshots.
2. Do not rewrite the app or replace the playback engine just to change its appearance.
3. Make changes incrementally and keep the project building after each phase.
4. Reuse existing components and dependencies where sensible.
5. Do not add fake controls, fake search results, fake lyrics, or fake audio-reactive animations.
6. Before adding permissions, dependencies, network services or large assets, explain why they are required.
7. At the end, report changed files, features completed, build/test results, known limitations and any manual steps needed.

## Final product vision
A responsive, atmospheric music player with cinematic artwork, smooth transitions, a beautiful Now Playing screen, and two genuinely audio-reactive visualizer experiences—while remaining reliable as a music player first.
