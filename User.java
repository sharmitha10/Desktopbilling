import java.util.HashMap;

public class User {
    private String username;
    private String password;
    private static HashMap<String, String> users = new HashMap<>();

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public static boolean signup(String username, String password) {
        if (users.containsKey(username)) {
            return false; // User already exists
        }
        users.put(username, password);
        SQLiteDatabase.saveUser(username, password);  // Changed to SQLite
        return true;
    }

    public static boolean login(String username, String password) {
        return users.containsKey(username) && users.get(username).equals(password);
    }

    public static void loadUsers() {
        users = SQLiteDatabase.loadUsers();  // Changed to SQLite
    }
}