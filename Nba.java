// NBA game predictor
// Every team starts with a rating of 1500.
// Win and your rating goes up. Lose and it goes down.
// We predict that the team with the higher rating wins.
import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Scanner;

public class Nba {
    static final double HOME_BONUS = 70;  // home teams win a bit more often
    static final double SPEED = 20;       // how fast ratings change

    // The team in NAMES and its code in CODES are at the same position
    static final String[] CODES = {
        "ATL", "BKN", "BOS", "CHA", "CHI", "CLE", "DAL", "DEN", "DET", "GSW",
        "HOU", "IND", "LAC", "LAL", "MEM", "MIA", "MIL", "MIN", "NOP", "NYK",
        "OKC", "ORL", "PHI", "PHX", "POR", "SAC", "SAS", "TOR", "UTA", "WAS"
    };
    static final String[] NAMES = {
        "Hawks", "Nets", "Celtics", "Hornets", "Bulls", "Cavaliers",
        "Mavericks", "Nuggets", "Pistons", "Warriors", "Rockets", "Pacers",
        "Clippers", "Lakers", "Grizzlies", "Heat", "Bucks", "Timberwolves",
        "Pelicans", "Knicks", "Thunder", "Magic", "76ers", "Suns",
        "Blazers", "Kings", "Spurs", "Raptors", "Jazz", "Wizards"
    };

    // Turns "lakers" or "lal" into "LAL"
    static String findTeam(String text) {
        text = text.trim();
        for (int i = 0; i < NAMES.length; i++) {
            if (text.equalsIgnoreCase(NAMES[i]) || text.equalsIgnoreCase(CODES[i])) {
                return CODES[i];
            }
        }
        return "";
    }

    // Chance the home team wins, from 0 to 1 (the Elo formula from chess)
    static double winChance(double homeRating, double awayRating) {
        double difference = awayRating - (homeRating + HOME_BONUS);
        return 1 / (1 + Math.pow(10, difference / 400));
    }

    // Turns 603 out of 930 into 64.8
    static double percent(int part, int total) {
        return Math.round(1000.0 * part / total) / 10.0;
    }

    public static void main(String[] args) throws FileNotFoundException {
        HashMap<String, Double> ratings = new HashMap<>();
        int gameNumber = 0;
        int tested = 0;
        int correct = 0;
        int homeWins = 0;

        // Step 1: go through the games one at a time (they must be in date order)
        Scanner file = new Scanner(new File("games.csv"));
        file.nextLine();  // skip the header
        while (file.hasNextLine()) {
            // Columns: date, home, away, home_pts, away_pts
            String[] parts = file.nextLine().trim().split(",");
            if (parts.length < 5) {
                continue;  // skip empty lines
            }
            String home = parts[1];
            String away = parts[2];
            boolean homeWon = Integer.parseInt(parts[3]) > Integer.parseInt(parts[4]);

            if (!ratings.containsKey(home)) {
                ratings.put(home, 1500.0);
            }
            if (!ratings.containsKey(away)) {
                ratings.put(away, 1500.0);
            }

            // Predict BEFORE using the score
            double chance = winChance(ratings.get(home), ratings.get(away));

            // Skip the first 300 games, while the ratings are still settling
            if (gameNumber >= 300) {
                tested++;
                if ((chance > 0.5) == homeWon) {
                    correct++;
                }
                if (homeWon) {
                    homeWins++;
                }
            }
            gameNumber++;

            // Now learn from the result
            double change;
            if (homeWon) {
                change = SPEED * (1 - chance);
            } else {
                change = SPEED * (0 - chance);
            }
            ratings.put(home, ratings.get(home) + change);
            ratings.put(away, ratings.get(away) - change);
        }
        file.close();

        // Step 2: show how well it did
        System.out.println("Games tested: " + tested);
        System.out.println("My accuracy: " + percent(correct, tested) + "%");
        System.out.println("Always picking the home team: " + percent(homeWins, tested) + "%");

        // Step 3: predict a new game
        Scanner input = new Scanner(System.in);
        System.out.print("\nHome team (like Lakers or LAL): ");
        String home = findTeam(input.nextLine());
        System.out.print("Away team (like Warriors or GSW): ");
        String away = findTeam(input.nextLine());
        if (ratings.containsKey(home) && ratings.containsKey(away)) {
            double chance = winChance(ratings.get(home), ratings.get(away));
            System.out.println(home + " has a " + Math.round(100 * chance)
                    + "% chance to win at home against " + away);
        } else {
            System.out.println("I don't know one of those teams. Check the spelling. I know:");
            for (int i = 0; i < NAMES.length; i++) {
                System.out.println(CODES[i] + " = " + NAMES[i]);
            }
        }
    }
}
