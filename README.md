# NBA Game Predictor

Predicts NBA winners with Elo ratings, written in plain Java with no libraries.

## Results

Tested on 930 games from the 2024-25 regular season:

| Method | Accuracy |
|---|---|
| Elo ratings | **64.8%** |
| Always picking the home team | 53.3% |

## How it works

1. Every team starts with a rating of 1500.
2. The home team gets a 70-point bonus, and the higher rating is the pick.
3. After each game, the winner gains points and the loser drops the same amount.
   Upsets move the ratings more.

Each prediction is made before that game's result is used. The first 300 games
only build up the ratings and aren't counted in the accuracy.

## Run it

You need Java 11 or newer.

    java Nba.java

Then type two teams, such as `Lakers` and `Warriors`:

    LAL has a 61% chance to win at home against GSW

## Limits

The ratings only use wins, losses and home court. They don't know about
injuries, trades, or anything after April 2025.

## Credits

- Game data: built from [shufinskiy/nba_data](https://github.com/shufinskiy/nba_data)
- The first version of the code was written with help from Claude (AI)
