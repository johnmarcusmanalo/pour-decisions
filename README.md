# Pour Decisions

A 16-bit Character Narrative and Decision-Making Game built in **Java (Swing)**. Set in **Brgy. Di Makita**.

## About the Game

You play as a known local in **Brgy. Di Makita** who helps neighbors during the day, and After a tiring day of serving and helping the community, you celebrated and were invited to a small banquet, and now you were trying to go home safely, as you walk, you encounter people you knew and helped before and asking for advices. Because the protagonist stubbornly refuses coins or favors and only asks for a *"thank you,"* grateful townsfolk repay your help with drinks instead.

Your goal is to survive **12 walks** (`walk: 1 / 12` to `walk: 12 / 12`) by choosing advice for neighbors, managing your **Karma**, **Mood**, and **Drowsiness** (`0%`–`100%`), and using drinks or visiting the shop before passing out.

## How to Play

1. **Start or Continue a Run:** From the main menu, click **new game** to begin a fresh run, or **continue** (after quitting mid-run) to jump back into your active session.
2. **Read the Encounter:** Each walk introduces a neighbor and a situation (such as Aling Nena, Mang Tomas, or Elara).
3. **Pick Advice (1 of 3 Choices):** Each option affects **Karma**, **Drowsiness**, and **Mood**. Helpful advice can also earn you drinks from grateful neighbors.
4. **Watch Your Drowsiness:**
   - Reaching **100% drowsiness** causes you to pass out and ends the run.
   - At high drowsiness (`50%+`), dialogue choices can appear slurred if **Slurred Words** is enabled in **Settings**.
5. **Manage Quests, Drinks & Shop:** Use the left sidebar buttons to check **Quests**, drink items like *Kape Barako* or *Ice-Cold Tubig* to adjust drowsiness and mood, or spend **Coins** in the **Shop**.
6. **Walk to the Next Encounter:** Once you pick advice for the current walk, click **walk** to advance toward `12 / 12`.

## Program Flow & Project Structure

The app uses a fixed `1024x800` Swing window with a `CardLayout` root container switching between the main menu and active gameplay:

- **`PourDecisionsApp.java`** — Entry point (`main`) that initializes the `JFrame`, wires `MainMenuPanel` and `GameplayPanel` via `CardLayout`, handles **New Game / Continue / Quit** transitions, and starts background music.
- **`MainMenuPanel.java`** — Renders the home screen (dynamically showing **continue** when an active run exists), **how to play**, **settings** (music, click SFX, and slurred text toggles), and **about**.
- **`GameplayPanel.java`** — Holds the left player sidebar (`karma`, `coins`, `quests`, `drinks`, `shop`), top bar (`quit`, `small town`, `save`), the 12-walk encounter loop, and the **Quests**, **Drinks**, and **Shop** card views.
- **`Helper.java`** — Centralizes layout constants (`WIN_W`, `WIN_H`, `SIDEBAR_W`, `TOPBAR_H`, `GAP`, `DEBUG_LAYOUT`), session state (`RunState`, `QuestItem`), maroon-and-gold UI builders, audio playback (`playBGM`, `playClickSFX`), portrait caching/mood lookups, slurred text formatting, and `BgPanel`.
- **`gamePallete.java`** — Defines the shared color palette used across panels, borders, buttons, and titles.

### Folder Layout

```text
final_game/
├── backgrounds/
│   ├── menu_bg.jpeg
│   └── newgame_bg.jpeg
├── portraits/
│   ├── aling_nena.jpeg
│   ├── mang_tomas.jpeg
│   ├── kuya_ben.jpeg
│   ├── tanod_rudy.jpeg
│   ├── muning.jpeg
│   ├── player_cheerful.jpeg
│   ├── player_fierce.jpeg
│   ├── player_deepthinking.jpeg
│   ├── player_tipsy.jpeg
│   ├── lola_caring.jpeg
│   └── jessa.png
├── sounds/
│   ├── footstep_walk.wav
│   ├── night_bgm.wav
│   └── click.wav
├── BackgroundPanel.java
├── Encounter.java
├── gamePallete.java
├── Helper.java
├── MainMenuPanel.java
├── GameState.java
├── gameplayPanel.java
├── PourDecisionsApp.java
├── pnlBg.java
└── README.md
