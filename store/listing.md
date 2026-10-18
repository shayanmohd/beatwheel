# Google Play store listing

**Package:** `com.mohdshayan.beatwheel`
**Developer account:** SocialSure Private Limited
**Pricing:** Free, one in-app product (full_unlock, a one-time purchase), no ads

<!-- The sections App name to Release notes 1.1.1 are the phase 2 listing: 1.1.0 onward, uploaded in the same
     sitting as the switch to free (PILOT-DECISIONS D5 step 4). The phase 1 edit to the live paid listing is
     its own section further down. Prices never appear here: Google Play shows them (D7). -->

## App name
<!-- at most 30 characters. verify.sh counts everything in this section except comments. -->
Beatwheel: Strobe Tuner, Drone

## Short description
<!-- at most 80 characters, one line, no trailing period. No "free", "no ads", "one-time unlock",
     "no subscription", price or "try" (D7). 79 of 80 characters, counted. -->
Chromatic strobe tuner with a drone on any note, temperaments and a drift chart

## Full description
<!-- at most 4000 characters. Plain paragraphs and CAPITALISED headings; Play renders no markdown.
     Say what the app does, what it stores, that it works offline, what is free and what the one purchase
     adds. Keep the exact promise paragraph on its own line, and the Google Play connection and account
     lines under it (D7). 3102 of 4000 characters, counted. -->
A strobe tuner with a drone for players who tune by ear: wind and string players, early-music players and band directors. No ads, no account and no internet permission. A one-time purchase adds tuning against the drone, hour-long drift sessions, and your own temperaments and profiles.
The strobe disc stands still when you are in tune and turns slowly when you are not, so a fraction of a cent is visible from a music stand.

FREE TO USE
Strobe disc and needle, with cents and hertz to one decimal place.
Fifteen instruments: chromatic, guitar, ukulele, violin, viola, cello, double bass, flute, oboe, clarinet, alto and tenor saxophone, trumpet, horn and harmonium. Edit any of them.
Transposing instruments: B flat, E flat, F and G show the written note large and the sounding note beside it.
A from 415 (baroque pitch) to 466 Hz in 0.1 Hz steps, remembered per instrument.
Equal, just, Pythagorean, quarter-comma meantone, Werckmeister III and Kirnberger III on any tonic.
A drone on any note from octave 2 to 5, in sine, reed or saw, to tune by ear. Measuring while it plays is part of the unlock.
Drift sessions up to 5 minutes, with a chart, start, end, range and cents a minute, exported as CSV.
Stand mode: full screen, screen kept on, disc and note side by side in landscape.
A noise gate and sensitivity setting with a live input meter, and a held-tone mode for oboe and harmonium.
One backup file with everything you made, which imports back.

THE FULL UNLOCK, ONE PAYMENT
Tune against the drone: the meter keeps measuring while the drone plays. On the speaker Beatwheel removes its own drone from what it hears, and near unison it shows the beats per second you hear.
Rehearsal-length drift sessions: up to 60 minutes instead of 5.
Your own temperaments: enter twelve cents offsets, or start from a built-in table.
Your own profiles: copy any instrument to keep separate setups, such as a baroque oboe at A 415 and a modern one at 442.

Free to use. One optional purchase unlocks everything, once, for good. No ads, no subscription, no account. Works fully offline.
Buying or restoring the unlock goes through Google Play and needs a connection once. After that, Beatwheel works offline.
The unlock belongs to the Google account that bought it, so it comes back after a reinstall or on a new phone signed in to that account.

BOUGHT BEATWHEEL BEFORE IT BECAME FREE?
You keep everything and never pay again. If a phone shows the free version, write to us with your Google Play order number and we will send a code.

YOUR DATA
No audio is ever saved: the microphone signal is measured in memory and discarded. Profiles, temperaments and sessions stay on your phone, and Beatwheel never deletes them on its own, with or without the unlock. If you decline the microphone, the drone, profiles and sessions still work.

Beatwheel asks you for one permission, the microphone. It also uses Google Play's billing permission so the Google Play app can sell and restore the unlock, and it has no internet permission.

Not included: a metronome, harmonic-by-harmonic strobes, or drum and tabla tuning.

## Release notes
<!-- at most 500 characters, shown under What's new. 1.1.0 (versionCode 2). 363 of 500 characters, counted. -->
Beatwheel is moving to free to download, with an optional one-time full unlock. If you bought Beatwheel, you keep every feature and never pay again: Settings shows it under Full unlock, and if your phone does not, email us your Google Play order number and we will send a code. Purchases go through the Google Play app; Beatwheel still has no internet permission.

## Release notes 1.1.1
<!-- 1.1.1 (versionCode 3), the build that sets PAID_UNTIL_MS (D5 step 6). 133 of 500 characters, counted. -->
Everyone who installed Beatwheel while it was a paid app now sees the full unlock on that phone. Settings shows it under Full unlock.

## Phase 1 edit to the live paid listing
<!-- Not part of the phase 2 listing above. The old wording sits inside this comment so verify.sh does not
     read it as current copy.

     When: D5 step 2, while Beatwheel is still paid and before full_unlock is activated.
     Rule (D5): remove every "no in-app purchases" or "no IAP" claim from the live short and full
     description; change nothing else.

     Short description: no change. The live text makes no such claim:
       Chromatic strobe tuner with a drone, temperaments, drift chart. No ads, offline

     Full description: one change, in the first paragraph.
       Find:     No ads, no nag screen, no in-app purchases.
       Replace:  No ads, no nag screen.
     Result: 2381 of 4000 characters (the live text in PAID-APPS/console-specs/beatwheel.json is 2402).
     Everything else stays, including the paid promise paragraph and the microphone line, which are true of
     the live paid 1.0.0; phase 2 replaces the whole text. -->

## Category
<!-- one Play category, for example Productivity or Tools. -->
Music and Audio

## Content rating
Everyone. No user-generated content is shared, no data is collected, no ads. Digital purchases: Yes (the full unlock), so Play shows In-app purchases beside the rating.

## Data safety declaration
<!-- These answers are right only while the built APK has no INTERNET permission and no analytics SDK.
     If a permission such as CAMERA or the microphone is declared, say what it is used for on device. -->
- Microphone (RECORD_AUDIO): used only while the tuner is on screen to measure pitch. Audio is processed ephemerally in memory, never stored or transmitted.
- Google Play billing (com.android.vending.BILLING): the purchase happens in the Google Play Store app, which handles the payment. Beatwheel keeps only a yes or no answer on the phone. The billing library's logging component cannot send anything, because the built APK has no INTERNET permission.
- Does your app collect or share any of the required user data types? **No**
- Is all of the user data collected by your app encrypted in transit? Not applicable, no data collected
- Do you provide a way for users to request that their data is deleted? Not applicable, no data collected

## Privacy policy URL
<!-- the GitHub Pages URL of docs/privacy-policy.html, live before the console sees it. -->
https://apps.mohdshayan.com/privacy-policies/beatwheel-privacy-policy.html

## Assets
- App icon: `store/play-icon-512.png` (512x512)
- Feature graphic: `store/play-feature-graphic-1024x500.png` (1024x500)
- Phone screenshots: `store/screenshots/` (at least 4 PNG files, 9:16, for example 1080x1920)
