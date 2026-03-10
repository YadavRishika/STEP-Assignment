import java.util.*;

public class UsernameAvailabilityChecker {

    // username -> userId
    private HashMap<String, Integer> users;

    // username -> attempt frequency
    private HashMap<String, Integer> attempts;

    public UsernameAvailabilityChecker() {
        users = new HashMap<>();
        attempts = new HashMap<>();
    }

    // Register existing user
    public void registerUser(String username, int userId) {
        users.put(username, userId);
    }

    // Check if username is available
    public boolean checkAvailability(String username) {

        // track attempt frequency
        attempts.put(username, attempts.getOrDefault(username, 0) + 1);

        return !users.containsKey(username);
    }

    // Suggest alternatives
    public List<String> suggestAlternatives(String username) {

        List<String> suggestions = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            String suggestion = username + i;

            if (!users.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        suggestions.add(username.replace("_", "."));

        return suggestions;
    }

    // Get most attempted username
    public String getMostAttempted() {

        String most = "";
        int max = 0;

        for (String name : attempts.keySet()) {
            int count = attempts.get(name);

            if (count > max) {
                max = count;
                most = name;
            }
        }

        return most + " (" + max + " attempts)";
    }

    public static void main(String[] args) {

        UsernameAvailabilityChecker system = new UsernameAvailabilityChecker();

        system.registerUser("john_doe", 101);
        system.registerUser("admin", 102);

        System.out.println("john_doe available: " + system.checkAvailability("john_doe"));
        System.out.println("jane_smith available: " + system.checkAvailability("jane_smith"));

        System.out.println("Suggestions: " + system.suggestAlternatives("john_doe"));

        System.out.println("Most attempted: " + system.getMostAttempted());
    }
}