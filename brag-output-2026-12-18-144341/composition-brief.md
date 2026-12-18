# Hyperframes Composition Brief: Ryzentronz

## Objective
Create a short launch-style brag video for Ryzentronz.

## Output
- Composition directory: `composition/`
- Rendered video: `brag.mp4`
- Format: landscape — 1920x1080
- Duration: 20 seconds

## Source Material
- Project root: `../` (Ryzentronz main app)
- Primary files read: index.html, README.md, icons/, res/drawable/app_icon.png
- Product name: Ryzentronz
- Tagline / strongest claim: "Your timetable just got a personality."
- Key UI or visual moment to recreate: chrome star R entry animation; login card (name + batch A-D); today dashboard with glowing NOW card; batch clinicals card; night widget "Paduko bro"
- Copy that must appear verbatim:
  - Welcome Ryzentronian
  - Paduko bro. Topper lecharu.
  - Unity is strength

## Creative Direction
- Tone preset: default
- Creative direction: overproduced launch ad for a timetable that roasts you into studying
- Interpretation: playful and clean; fast-in/hold text; humor from the app's own Telugu leisure lines
- Angle: a timetable with a personality — greets you correctly, knows your batch, and tells you to sleep at night
- Hook: chrome star R spins in from left with shine sweep; headline lands
- Outro / punchline: "Paduko bro. Topper lecharu."
- Avoid:
  - Generic SaaS language
  - Abstract filler visuals
  - Unrelated visual redesign

## Visual Identity
- Background: #0E0E12
- Text: #FFFFFF
- Accent: #B8329B → #F0544F (female), #2B4ACB → #38B6D3 (male), chrome star silver/red
- Display font: Georgia serif (HELIO-style brand in app)
- Body font: Roboto / Noto Sans / system sans
- Visual references from the project: star R logo, dark glass cards, glowing NOW card, brainwash header video area, bottom pill nav

## Storyboard
Use the storyboard in `brag-plan.md` as the creative contract.

Scene summary:
1. Entry star — 2.5s — chrome star R spins in, shine, headline "Your timetable just got a personality."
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
- Music cue guidance: bundled vol.1 preset read (assets/music/cues/) — ~0.5s beat grid from 3.02s; strong cues 17.02/18.02/20.02/21.01/23.02s as hints only
- Audio-reactive treatment: none
- Audio-coupled moments:
  - Entry star — whoosh + shine sparkle
  - Login typing/batch — tap blips
  - Dashboard cards — pops on the beat grid
  - Festival burst — sparkle
  - Night widget — notification ding
- SFX selection guidance: Hyperframes chooses exact files/timestamps/volumes from implemented animation (generated whoosh/tap/pop/sparkle/ding wavs in assets/sfx/)
- Audio files: composition/assets/music/track.mp3 + assets/sfx/*.wav

## Hyperframes Instructions
Single-file root composition (1920x1080, 20s, 30fps target) with six timed scene clips and one paused GSAP timeline registered as "main". All UI mocked with fictional stand-ins only (Dr. Demo / Dr. Teacher) — no real roster or personal data on screen. Gate: `hyperframes check` with zero errors before render. Note: this sandbox blocks Hyperframes' own Chrome install (group-writable ancestor path), so the final render was produced by seeking the same composition timeline frame-by-frame in headless Chromium (CDP) and mixing the same audio with ffmpeg; lint itself reported 0 errors.
