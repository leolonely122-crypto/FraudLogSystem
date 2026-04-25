package util;

import model.Transaction;
import model.User;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class DataStore {
    private static final String DATA_DIR    = "data";
    private static final String TX_FILE     = DATA_DIR + "/transactions.csv";
    private static final String USER_FILE   = DATA_DIR + "/users.txt";

    static {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            if (!Files.exists(Paths.get(USER_FILE))) {
                // Seed default admin account (password: admin123)
                try (PrintWriter pw = new PrintWriter(new FileWriter(USER_FILE))) {
                    pw.println("admin," + HashUtil.hash("admin123") + ",ADMIN");
                    pw.println("analyst," + HashUtil.hash("analyst123") + ",ANALYST");
                }
            }
            if (!Files.exists(Paths.get(TX_FILE))) {
                Files.createFile(Paths.get(TX_FILE));
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Could not initialise data directory: " + e.getMessage());
        }
    }

    // ── Users ────────────────────────────────────────────────────────────────

    public static List<User> loadUsers() {
        List<User> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(USER_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                User u = User.fromString(line.trim());
                if (u != null) list.add(u);
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Loading users: " + e.getMessage());
        }
        return list;
    }

    public static void saveUser(User user) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USER_FILE, true))) {
            pw.println(user.toString());
        } catch (IOException e) {
            System.err.println("[ERROR] Saving user: " + e.getMessage());
        }
    }

    public static User authenticate(String username, String password) {
        String hash = HashUtil.hash(password);
        for (User u : loadUsers()) {
            if (u.getUsername().equalsIgnoreCase(username) && u.getPasswordHash().equals(hash))
                return u;
        }
        return null;
    }

    // ── Transactions ─────────────────────────────────────────────────────────

    public static List<Transaction> loadTransactions() {
        List<Transaction> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(TX_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Transaction t = Transaction.fromCsv(line.trim());
                    if (t != null) list.add(t);
                }
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Loading transactions: " + e.getMessage());
        }
        return list;
    }

    public static void saveAllTransactions(List<Transaction> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TX_FILE, false))) {
            for (Transaction t : list) pw.println(t.toCsv());
        } catch (IOException e) {
            System.err.println("[ERROR] Saving transactions: " + e.getMessage());
        }
    }

    public static void appendTransaction(Transaction t) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TX_FILE, true))) {
            pw.println(t.toCsv());
        } catch (IOException e) {
            System.err.println("[ERROR] Appending transaction: " + e.getMessage());
        }
    }
}
