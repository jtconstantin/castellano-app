# Castellano

A small Android app for learning Argentinian Spanish, built for an ADHD brain:

- **3 minute sessions.** At most 8 cards and 1 listening clip. Overdue cards never pile up on screen.
- **Spaced review.** The app picks what comes back and when (boxes 0 to 5, gaps of 0, 1, 3, 7, 14 and 30 days).
- **A weekly goal, not a streak.** 4 days a week. A missed day is just an empty square.
- **Back after a break?** A 2 minute warm-up with words you already know, no catching up.
- **Argentinian from day one.** Vos forms (sos, tenés, querés), then ser vs estar, the past tense and time phrases. Slang (laburo, bondi, fiaca) comes as listening clips.

The deck has 188 cards. It starts at upper A1 (placement test, December 2026) with vos, ser and estar, the past and time phrases, then goes on to getting unstuck, plans, likes, eating out, daily life, football, vos commands, getting around, more past, lo and la, free time, and the imperfect.

When little is due, a session fills up to 5 cards with the ones due soonest, so there's always something to do. A right answer before a card is due keeps it in its box and restarts its wait.

## Home screen widget

Add **Castellano** from your launcher's widget list. 4 by 2 shows the week, a word of the day you can tap to check, and the start button. Shrunk to 2 by 1 it's just the button, or a tick when you're done.
On the retro launcher, turn on Settings > Home Screen > Left Half > Widget, then pick Castellano.

## Code map

- `data/Deck.kt`: the starter cards and the words of the day.
- `data/MoreCards.kt`: every unit after that. `DeckTest` proofreads it: no tú forms, "(vos)" in the cue when it's needed, short lines, nothing repeated.
- `data/Plan.kt`: the spaced review, session size, warm-up, week goal, and what the widget shows.
- `data/Store.kt`: saves progress (one prefs file).
- `data/Speech.kt`: reads Spanish aloud with the phone's voice (Argentinian if the phone has one).
- `nudge/`: the one daily reminder, and when it goes off next.
- `widget/SpanishWidget.kt` + `res/layout/widget_*.xml`: the widget.
- `ui/`: the app's screens, in the retro launcher's Olive colours.

## Build

`./gradlew assembleDebug testDebugUnitTest`. Screenshots of every screen and widget state land in `app/build/screenshots/`.

Fonts: Jersey 10 and IBM Plex Sans, SIL Open Font License (see `licenses/`).
