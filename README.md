# Solitaire (Jetpack Compose)

A Kotlin/Jetpack Compose implementation of classic Klondike solitaire for Android. It focuses on clean game-state modeling, touch-friendly interactions, and a structure that makes it easy to extend with narratives, live-ops, or monetization layers later on.

## Project structure

```
solitaire/
├── app/
│   ├── build.gradle.kts         # Android application module definition
│   └── src/main/java/com/example/solitaire/
│       ├── MainActivity.kt      # Compose UI + interaction wiring
│       ├── game/
│       │   ├── KlondikeGame.kt  # Card models, rules engine, move logic
│       │   └── SolitaireViewModel.kt
│       └── ui/theme/            # Compose theme setup
├── build.gradle.kts             # Root Gradle file
├── settings.gradle.kts
└── gradle/                      # Version catalog + wrapper config (no jar yet)
```

## Running the app

1. **Ensure JDK 17+ and Android Studio Ladybug or newer.**
2. Because this environment couldn’t generate the Gradle wrapper JAR, run `gradle wrapper` once (or let Android Studio sync) so that `gradle/wrapper/gradle-wrapper.jar` is created locally.
3. After the wrapper is generated, build or install like any other Android project:
   ```bash
   ./gradlew :app:assembleDebug
   ./gradlew :app:installDebug
   ```
4. Launch the app on an emulator or device running API 24+.

> Tip: If you prefer Android Studio, just “Open existing project”, let it download dependencies, and hit **Run**.

## Gameplay & controls

- Tap the stock pile to deal a card; when the stock is empty it automatically recycles the waste pile.
- Tap a face-up card (or run of cards) in the tableau to select it, then tap a destination tableau column or foundation slot to move it.
- Tap the waste pile to select the top card.
- Use the action-bar buttons: ♻️ *New Game* shuffles a fresh deal, and the ⟳ button auto-moves obvious cards to the foundations.
- The info row tracks move count and announces a win when all four foundations are complete.

## Extending the prototype

- **Animations & polish:** Wrap `CardFace` and tableau interactions in `animate*` APIs for smoother movement, add sounds, and replace the placeholder graphics with vector art.
- **Rules variations:** The `KlondikeGame` object centralizes the rules. Add draw-3, timed modes, hints, or scoring there without touching UI logic.
- **Meta systems:** Layer quests, currencies, or level maps in Compose by adding new screens and state to the existing `SolitaireViewModel`.
- **Backend hooks:** Plug Firebase/Play Games save/leaderboards into the view model to persist progress or run live events.

## Next steps

- Generate the Gradle wrapper jar (step 2 above) and run the included unit tests you add for move validation.
- Replace the placeholder assets/colors with production-ready art.
- Add instrumentation tests to exercise drag-and-drop and lifecycle behaviors before publishing to the Play Store.
