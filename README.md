# AlarmMEing

An Android alarm clock built for **every-other-week schedules** — custody weeks, rotating shifts, A/B school weeks — that stock clock apps can't handle.

<p align="center">
  <img src="https://github.com/real-CAK3D/AlarmMEing/raw/screenshots/com.alarmmeing.app.ui_Screenshots_home.png" width="24%" alt="Home" />
  <img src="https://github.com/real-CAK3D/AlarmMEing/raw/screenshots/com.alarmmeing.app.ui_Screenshots_editAlarm.png" width="24%" alt="Edit alarm" />
  <img src="https://github.com/real-CAK3D/AlarmMEing/raw/screenshots/com.alarmmeing.app.ui_Screenshots_upcoming.png" width="24%" alt="Next two weeks" />
  <img src="https://github.com/real-CAK3D/AlarmMEing/raw/screenshots/com.alarmmeing.app.ui_Screenshots_ringing.png" width="24%" alt="Ringing" />
</p>

## What it does

- **Two-week rotation.** Name your weeks (e.g. "Kid's Week" / "My Week"). Each alarm rings on Week A, Week B, or every week. The rotation is counted from a fixed date, so it never drifts at New Year (even/odd week numbers break in 53-week years like 2026).
- **Swap this week** with one tap when plans change. It switches back by itself next week.
- **Skip days** for holidays and days off.
- **Your phone's own alarm sounds** (Samsung, Pixel, whatever your phone has), five built-in sounds, or **your own audio files**. Set a default and override per alarm.
- **Calendar alarms.** Ring before events in any calendar synced to the phone (Google, Samsung, Outlook…). Filter by calendar or by a word in the title, and optionally only on Week A or Week B.
- **One-time alarms** for a specific date.
- **Skip or pause one alarm:** skip its next ring, pause it until a date, or give it a last day, without touching the others.
- **Evening heads-up** the night before your week changes (with Skip and Swap buttons), and a **missed-alarm notice** if the phone was off when something should have rung.
- **Alarm health check:** warns you if alarm volume is off, Do Not Disturb would silence alarms, notifications are blocked, or battery use is restricted.
- **Two-week preview** of exactly what will ring each day.
- **Home-screen widget** with this week's name, the next alarm and what's left today.
- **Import / back up** your whole schedule as a JSON file.
- Real alarm-clock behavior: exact alarms that survive Doze, show over the lock screen, play on the alarm volume, gentle volume ramp, snooze, and auto-stop.

## Install

Grab the latest APK from **[Releases](../../releases)** and open it on your phone (allow "install unknown apps" when asked). Updates install over the top and keep your alarms.

After installing: open the app, tap **Fix** on the banner if one appears, and run **Settings → Test alarm in 10 seconds**. On Samsung phones also set the app's battery usage to **Unrestricted** so it is never put to sleep.

## Schedule file format

Import with **⋮ → Import (AlarmMEing or Tasker)…**. Example: [`presets/example-schedule.json`](presets/example-schedule.json).

```json
{
  "settings": { "rotationEnabled": true, "weekAName": "Kid's Week", "weekBName": "My Week",
                "anchorDate": "2026-09-28" },
  "alarms": [
    { "time": "5:30am", "label": "Wake up", "days": ["Mon", "Tue"], "weeks": "WEEK_A" },
    { "hour": 9, "minute": 0, "label": "Work", "days": [1, 2, 3, 4, 5], "weeks": "EVERY" }
  ]
}
```

`anchorDate` is any day in a Week A week. `weeks` is `EVERY`, `WEEK_A` or `WEEK_B`. `days` takes `1`–`7` (Mon–Sun) or day names. Add `"date": "2026-12-24"` for a one-time alarm.

## Building

Every push to `main` builds an APK (see the Actions tab). To publish a release, bump the number in `version.txt` (e.g. `1.0.1`) and push to `main`: the workflow builds it and creates release `v1.0.1` with the APK attached.

```sh
./gradlew assembleRelease
```

Builds are signed with the key in `keystore/` so each new version installs over the previous one. To sign with your own private key instead, add repository secrets `SIGNING_KEYSTORE_B64` (base64 of a .jks), `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS` and `SIGNING_KEY_PASSWORD`. (Switching keys means uninstalling once, so back up your schedule first.)

Requires Android 8.0+.

## Themes

Thirty animated themes, each with its own world, colours, fonts, clock face and wake-up scene:

- **Wonderland**, **Campfire**, **Midnight Garage**, **Mission Control**, **Pixel Arcade**, **Sakura Bloom**, **Cotton Candy Sky**, **Mermaid Lagoon**, **Brass & Steam**, **Lantern Night**
- **Paper Cut** (light), **Film Noir**, **Coffee Break** (light), **Black Gold**, **Stars & Stripes**, **Route 66**, **Northern Lights**, **Glitch Grid**, **Lava Lamp**, **Event Horizon**
- **Lighthouse Storm**, **Zen Garden**, **Lost World**, **Snow Globe**, **Sugar Rush**, **Haunted Hollow**, **Vinyl Club**, **Game Day**, **Kaleidoscope**, **Rainy Window**

Pick one in Settings → Theme.

## Design

AlarmMEing's look is inspired by Lewis Carroll's *Alice's Adventures in Wonderland* (1865) and *Through the Looking-Glass* (1871), both in the public domain: frosted looking-glass panels, drifting pocket watches (some running backwards), tumbling playing cards, a rabbit-hole vortex, a checkerboard floor, and a grin that sometimes appears. All artwork is original and drawn in code.

Fonts are from Google Fonts, under the SIL Open Font License (Special Elite, Chewy and Mountains of Christmas: Apache 2.0); see `licenses/`.
