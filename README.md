# Castellano

A small Android app for learning Argentinian Spanish, built for an ADHD brain:

- **3 minute sessions.** At most 8 cards and 1 listening clip. Overdue cards never pile up on screen.
- **Spaced review.** The app picks what comes back and when (boxes 0 to 5, gaps of 0, 1, 3, 7, 14 and 30 days).
- **A weekly goal, not a streak.** 4 days a week. A missed day is just an empty square.
- **Back after a break?** A 2 minute warm-up with words you already know, no catching up.
- **Argentinian from day one.** Vos forms (sos, tenés, querés), then ser vs estar, the past tense and time phrases. Slang (laburo, bondi, fiaca) comes as listening clips.

## The path

Eight stages take you from upper A1 to B1 patterns, with 368 cards: 254 to say, 50 listening clips and 64 checkpoint sentences.

1. Solid basics (A1): vos forms, ser or estar, the past, time phrases
2. Keep it going (A1): getting unstuck, making plans, likes
3. Out and about (A2): eating out, daily life, vos commands, getting around
4. What happened (A2): it and them, more past, football, free time
5. Then and now (A2): back then, comparing, two pasts together
6. Advice and what-ifs (B1): have and had done, if and maybe, would and should
7. Wishes and requests (B1): don't do that, hopes and wants, when it happens
8. Stories and opinions (B1): opinions and why, telling a story

- **Exercises get harder as a card settles:** you're shown it, build it from words, say it, then write it.
- **Moving on:** when 80% of a stage is solid, a session opens with five sentences you've never seen. Four right clears the stage. Fewer brings a few cards back and gives you one more try.
- **Never stuck:** the second try clears the stage whatever the score, and so do 20 sessions after meeting its last card. Nothing you've cleared locks again.
- **I know this already:** once per stage, five sentences can clear it early. Its cards still come round.
- **Honest limits:** finishing means you've practised the patterns of B1, not that you're at B1. That also takes many hours of listening and talking. In a simulation that gets 85% right, the path takes about 8 months of daily sessions, or 14 months at 4 days a week.

When little is due, a session fills up to 5 cards with the ones due soonest, so there's always something to do. A right answer before a card is due keeps it in its box and restarts its wait.

## Home screen widget

Add **Castellano** from your launcher's widget list. 4 by 2 shows the week, a word of the day you can tap to check, and the start button. Shrunk to 2 by 1 it's just the button, or a tick when you're done.
On the retro launcher, turn on Settings > Home Screen > Left Half > Widget, then pick Castellano.

## Code map

- `data/Deck.kt`: the starter cards and the words of the day.
- `data/MoreCards.kt` and `ProgramCards.kt`: every unit after that. `DeckTest` proofreads them: no tú forms, "(vos)" in the cue when it's needed, short lines, nothing repeated.
- `data/Plan.kt`: the spaced review, session size, warm-up, week goal, and what the widget shows.
- `data/Store.kt`: saves progress (one prefs file).
- `data/Speech.kt`: reads Spanish aloud with the phone's voice (Argentinian if the phone has one).
- `data/CheckCards.kt`: the checkpoint sentences.
- `data/Program.kt`: the stages, when the next one opens, and what a checkpoint does.
- `data/Answer.kt`: marks written answers, and makes the word tiles. `AlsoRight.kt` lists other answers that count.
- `nudge/`: the one daily reminder, and when it goes off next.
- `widget/SpanishWidget.kt` + `res/layout/widget_*.xml`: the widget.
- `ui/`: the app's screens, in the retro launcher's Olive colours.

## Build

`./gradlew assembleDebug testDebugUnitTest`. Pushing a tag like `v0.3.0` does the same on GitHub and puts the APK on the Releases page. Screenshots of every screen and widget state land in `app/build/screenshots/`.

Fonts: Jersey 10 and IBM Plex Sans, SIL Open Font License (see `licenses/`).
