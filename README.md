# Thai Beach Scooter Drive 🛵🌴

An Android obstacle-race game written in Kotlin. You ride a pink Vespa along a Thai beach road, dodge palm trees and collect coins.

Homework 2 in the UI Development course (10208), Afeka College. It continues the 3-lane game from Homework 1.

## How to play

- Avoid the palm trees. You have 3 lives, and each crash costs one.
- Collect coins. Each coin adds 50 points.
- The odometer adds 10 meters for every step of the road.
- **Score = distance + 50 × coins**
- When the lives run out, the score is saved if it is one of the ten best.

## Game modes

| Mode | Controls | Speed |
|---|---|---|
| Buttons – Slow | Left / right buttons | A step every 600 ms |
| Buttons – Fast | Left / right buttons | A step every 300 ms |
| Sensors – Tilt | Tilt left / right to change lane | Tilt forward to speed up, back to slow down |

## What was added in Homework 2

- A longer road with five lanes
- Coins, an odometer and a crash sound
- A menu screen with three game modes
- Tilt controls, and the bonus: tilting back and forth changes the speed
- A high scores screen with two fragments: a top 10 list and a map
- A custom app icon

## How it works

**The road is a grid.** `GameLogic` keeps a table of 9 rows and 5 lanes, where each cell is empty, a palm tree or a coin. On every step each row moves one row down. `MainActivity` has one fixed `ImageView` for each cell and only changes its image. Nothing is moved with x/y values and there is no Canvas.

**Sensors.** `TiltDetector` listens to the accelerometer and reports to the game through `Callback_Tilt`. It is active only while the game is on the screen.

**High scores.** `HighScoresManager` converts the ten best games to JSON with Gson and saves them in `SharedPreferences`.

**Location.** When a game ends, `LocationHelper` takes the last location the phone knows. Without the permission, or if no location is known, the score is saved without one.

**Two fragments.** `HighScoreFragment` shows the list in a `RecyclerView` and `MapFragment` shows a marker for each saved location. Tapping a score calls `Callback_HighScoreClicked`, and `LeaderBoardActivity` tells the map to move there. The fragments do not know each other.

## Permissions

| Permission | Why |
|---|---|
| `VIBRATE` | Vibration on a crash |
| `ACCESS_COARSE_LOCATION` | Saving where a score was recorded |
| `INTERNET`, `ACCESS_NETWORK_STATE` | Loading the map |

## Running the project

1. Clone the repository and open it in Android Studio.
2. Sync Gradle and run the `app` configuration on a device or emulator with Android 12 (API 31) or newer.

No API key is needed. In the emulator, use **Extended controls → Virtual sensors** to tilt the phone and **Location** to set a location.

## Libraries

- [Gson](https://github.com/google/gson)
- [osmdroid](https://github.com/osmdroid/osmdroid), with map data © OpenStreetMap contributors
