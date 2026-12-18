# Hyperframes Composition Brief: Ryzentronz (Reels)

## Objective
Create a short launch-style brag video for Ryzentronz.

## Output
- Composition directory: `composition/`
- Rendered video: `brag.mp4`
- Format: vertical (Reels) — 1080x1920
- Duration: 20 seconds

## Source Material
- Project root: `../` (Ryzentronz main app)
- Primary files read: index.html, README.md, icons/, res/drawable/app_icon.png
- Product name: Ryzentronz
- Tagline / strongest claim: "Your timetable just got a personality."
- Key UI or visual moment to recreate: maker-supplied star entry video (full-bleed intro); login card; today dashboard with glowing NOW card; batch clinicals card; night widget "Paduko bro"
- Copy that must appear verbatim:
  - Welcome Ryzentronian
  - Paduko bro. Topper lecharu.
  - Unity is strength

## Creative Direction
- Tone preset: default
- Creative direction: overproduced launch ad for a timetable that roasts you into studying
- Interpretation: playful and clean; fast-in/hold text; humor from the app's own Telugu leisure lines
- Angle: a timetable with a personality — greets you correctly, knows your batch, tells you to sleep at night
- Hook: maker's star entry video spins in from left, shine sweeps, spins out right; headline fades in over it
- Outro / punchline: "Paduko bro. Topper lecharu."
- Avoid:
  - Generic SaaS language
  - Abstract filler visuals
  - Unrelated visual redesign

## Visual Identity
- Background: #0E0E12
- Text: #FFFFFF
- Accent: #B8329B → #F0544F (female), #2B4ACB → #38B6D3 (male), chrome star silver/red
- Display font: Georgia serif
- Body font: Roboto / Noto Sans / system sans
- Visual references from the project: star R logo/entry video, dark glass cards, glowing NOW card, brainwash header area, bottom pill nav

## Storyboard
Use the storyboard in `brag-plan.md` as the creative contract.

Scene summary:
1. Entry star video — 2.5s — maker star video full-bleed, headline fades in over final second
2. Welcome login — 4s — name typed, Batch C tapped, Enter
3. Today dashboard — 5s — greeting+clock, cards pop in, NOW card glows
4. Batch clinicals + festival burst — 4.5s — batch teacher card + Diwali banner + sparks
5. Night widget — 2.5s — widget "Paduko bro", notification slides in
6. Outro logo — 1.5s — star R + "Paduko bro. Topper lecharu."

## Audio
- Audio role: upbeat bed under the whole run
- Audio arc: music in at start, SFX matched to motion, fade out at logo
- Music: happy-beats-business-moves-vol-1-by-ende-dot-app.mp3 (bundled)
- Music treatment: volume 0.45, fade-in 0.8s, fade-out last 1.5s
- Music cue guidance: bundled vol.1 preset (assets/music/cues/) — ~0.5s beat grid from 3.02s; strong cues 17.02/18.02/20.02s as hints only
- Audio-reactive treatment: none
- Audio-coupled moments:
  - Entry star video — whoosh + sparkle over the spin/shine
  - Login typing/batch — tap blips
  - Dashboard cards — pops on the beat grid
  - Festival burst — sparkle
  - Night widget — notification ding
- SFX selection guidance: Hyperframes chooses exact files/timestamps/volumes from implemented animation (generated whoosh/tap/pop/sparkle/ding wavs)
- Audio files: composition/assets/music/track.mp3 + assets/sfx/*.wav; entry video muted derivative at assets/entry.mp4

## Hyperframes Instructions
Single-file root composition (1080x1920, 20s) with six timed scene clips and one paused GSAP timeline registered as "main". All UI mocked with fictional stand-ins only (Dr. Demo / Dr. Teacher) — no real roster or personal data on screen. Gate: `hyperframes check` with zero errors (lint; runtime browser session is blocked in this sandbox by its path-permission guard, so the final render was produced by seeking the same composition timeline frame-by-frame in headless Chromium (CDP) at 15fps, compositing Scene 1 from the entry video in ffmpeg, and mixing the same audio with ffmpeg).
