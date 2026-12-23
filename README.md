# NBA Game Predictor

A Java program that predicts who will win an NBA game using **Elo ratings**, the same rating idea used in chess. It learns from every game of the 2024-25 regular season, tests how accurate it is, and then lets you pick any two teams and see the home team's chance of winning.

It's plain Java with no libraries, all in one file.

## Contents

- [Results](#results)
- [Run it](#run-it)
- [How it works](#how-it-works)
- [How it's tested](#how-its-tested)
- [The data](#the-data)
- [Inside the code](#inside-the-code)
- [Change the settings](#change-the-settings)
- [Limits](#limits)
- [Ideas for later](#ideas-for-later)
- [Credits](#credits)

## Results

Tested on 930 games from the 2024-25 regular season:

| Method | Accuracy |
|---|---|
| Elo ratings | **64.8%** |
| Always picking the home team | 53.3% |

Picking the home team every time is the simple method to beat, since home teams win a bit more than half their games. The ratings beat it by 11.5 percentage points.

## Run it

You need Java 11 or newer. Check with `java -version`.

```bash
git clone https://github.com/koppellaanish-hub/nba-game-predictor.git
cd nba-game-predictor
java Nba.java
```

The program prints its accuracy, then asks for two teams:

```text
Games tested: 930
My accuracy: 64.8%
Always picking the home team: 53.3%

Home team (like Lakers or LAL): Lakers
Away team (like Warriors or GSW): Warriors
LAL has a 61% chance to win at home against GSW
```

You can type a team's name or its three-letter code, in upper or lower case. If it doesn't recognize a team, it prints the full list.

## How it works

**1. Everyone starts equal.** Each team begins with a rating of 1500.

**2. Turn two ratings into a chance of winning.** The home team gets a 70-point bonus, then the Elo formula gives its chance:

```text
chance = 1 / (1 + 10 ^ ((away rating - (home rating + 70)) / 400))
```

If the chance is above 50%, the pick is the home team. Otherwise, it's the away team.

**3. Learn from the result.** After the game, points move from the loser to the winner:

```text
home team won:   change = 20 * (1 - chance)
home team lost:  change = 20 * (0 - chance)
```

The home team's rating goes up by `change`, and the away team's goes down by the same amount.

### Example

Two teams rated 1500 play each other. The home bonus gives the home team about a 60% chance.

| Result | Home team | Away team |
|---|---|---|
| Home team wins (expected) | +8 | -8 |
| Away team wins (upset) | -12 | +12 |

The upset moves the ratings more because it was more surprising.

## How it's tested

- **No peeking:** each prediction is made before that game's score is used, so the program never sees the answer first.
- **Date order:** games are processed from the start of the season to the end, like they really happened.
- **Warm-up:** the first 300 games only build up the ratings. Early on, every team is still close to 1500, so those picks aren't counted.

## The data

`games.csv` has 1,230 games, from October 22, 2024 to April 13, 2025, with one game per row:

| Column | Meaning | Example |
|---|---|---|
| `date` | Day of the game | `2024-10-22` |
| `home` | Home team's code | `BOS` |
| `away` | Away team's code | `NYK` |
| `home_pts` | Points the home team scored | `132` |
| `away_pts` | Points the away team scored | `109` |

To use other games, keep the same columns and make sure they're in date order.

## Inside the code

Everything is in `Nba.java`:

| Part | What it does |
|---|---|
| `findTeam` | Turns "lakers" or "lal" into `LAL` |
| `winChance` | The Elo formula |
| `percent` | Turns 603 out of 930 into 64.8 |
| `main` | Reads the games, updates the ratings, prints the accuracy and asks for two teams |

Ratings are kept in a `HashMap` that goes from team code to rating, so looking up a team is fast. The program reads the games once, from top to bottom.

## Change the settings

These are near the top of `Nba.java`:

| Setting | Value | What it does |
|---|---|---|
| `HOME_BONUS` | 70 | How much playing at home helps |
| `SPEED` | 20 | How fast ratings change. Higher reacts faster to streaks but is jumpier |

## Limits

- It only knows wins, losses and home court. It ignores injuries, trades, rest days and how much a team won by.
- The data stops in April 2025, so its predictions describe teams as they were then.
- It's tested on one season, so the accuracy could be different in other years.

## Ideas for later

- Make big wins count more than close ones
- Add more seasons
- Lower a team's chance when it played the night before
- Check whether games given a 70% chance are really won about 70% of the time

## Credits

- Game data: built from [shufinskiy/nba_data](https://github.com/shufinskiy/nba_data)
