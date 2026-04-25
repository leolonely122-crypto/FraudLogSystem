package menu;

import model.Transaction;
import model.User;
import service.AuthService;
import service.TransactionService;

import java.util.List;
import java.util.Scanner;

public class MainMenu {
    private final Scanner sc = new Scanner(System.in);
    private final AuthService auth = new AuthService();
    private final TransactionService txService = new TransactionService();

    public void start() {
        while (true) {
            if (!auth.isLoggedIn()) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
    }

    // ── Login Screen ─────────────────────────────────────────────────────────

    private void showLoginMenu() {
        System.out.println("\n========== LOGIN ==========");
        System.out.print("  Username: ");
        String username = sc.nextLine().trim();
        System.out.print("  Password: ");
        String password = sc.nextLine().trim();

        User user = auth.login(username, password);
        if (user != null) {
            System.out.println("\n  ✔ Welcome, " + user.getUsername() + " [" + user.getRole() + "]");
        } else {
            System.out.println("\n  ✘ Invalid credentials. Try again.");
        }
    }

    // ── Main Menu ─────────────────────────────────────────────────────────────

    private void showMainMenu() {
        System.out.println("\n=========== MAIN MENU ===========");
        System.out.println("  [1] Log New Transaction");
        System.out.println("  [2] View All Transactions");
        System.out.println("  [3] View Flagged Transactions");
        System.out.println("  [4] Search Transactions");
        System.out.println("  [5] Update Transaction Status");
        System.out.println("  [6] System Summary");
        if (auth.isAdmin()) {
            System.out.println("  [7] Register New User (Admin)");
        }
        System.out.println("  [0] Logout");
        System.out.print("  Choose: ");

        String choice = sc.nextLine().trim();
        switch (choice) {
            case "1" -> logTransaction();
            case "2" -> viewTransactions("ALL");
            case "3" -> viewFlagged();
            case "4" -> searchMenu();
            case "5" -> updateStatus();
            case "6" -> txService.printSummary();
            case "7" -> { if (auth.isAdmin()) registerUser(); else invalid(); }
            case "0" -> { auth.logout(); System.out.println("  Logged out."); }
            default  -> invalid();
        }
    }

    // ── Log Transaction ───────────────────────────────────────────────────────

    private void logTransaction() {
        System.out.println("\n--- LOG NEW TRANSACTION ---");
        System.out.print("  Card Number (16 digits): ");
        String card = sc.nextLine().trim();
        System.out.print("  Card Holder Name: ");
        String holder = sc.nextLine().trim();
        System.out.print("  Amount ($): ");
        double amount;
        try { amount = Double.parseDouble(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("  Invalid amount."); return; }
        System.out.print("  Merchant: ");
        String merchant = sc.nextLine().trim();
        System.out.print("  Location: ");
        String location = sc.nextLine().trim();

        Transaction t = txService.logTransaction(card, holder, amount, merchant, location,
                                                  auth.getCurrentUser().getUsername());

        System.out.println("\n  ✔ Transaction logged successfully!");
        System.out.println("  Status: " + coloured(t.getStatus()));
        if (!t.getFlagReason().isEmpty()) {
            System.out.println("  ⚠  Flag Reason: " + t.getFlagReason());
        }
    }

    // ── View Transactions ─────────────────────────────────────────────────────

    private void viewTransactions(String filter) {
        List<Transaction> list = filter.equals("ALL")
            ? txService.getAllTransactions()
            : txService.getByStatus(filter);

        if (list.isEmpty()) { System.out.println("\n  No transactions found."); return; }

        System.out.println("\n--- " + filter + " TRANSACTIONS (" + list.size() + ") ---");
        printTable(list);
    }

    private void viewFlagged() {
        System.out.println("\n--- FLAGGED TRANSACTIONS ---");
        System.out.println("  [1] SUSPICIOUS");
        System.out.println("  [2] FRAUD");
        System.out.println("  [3] Both");
        System.out.print("  Choose: ");
        String c = sc.nextLine().trim();
        switch (c) {
            case "1" -> viewTransactions("SUSPICIOUS");
            case "2" -> viewTransactions("FRAUD");
            case "3" -> {
                List<Transaction> flagged = txService.getAllTransactions()
                    .stream().filter(t -> !t.getStatus().equals("NORMAL")).toList();
                if (flagged.isEmpty()) System.out.println("  No flagged transactions.");
                else printTable(flagged);
            }
            default -> invalid();
        }
    }

    // ── Search ────────────────────────────────────────────────────────────────

    private void searchMenu() {
        System.out.println("\n--- SEARCH ---");
        System.out.println("  [1] By Last 4 Digits of Card");
        System.out.println("  [2] By Card Holder Name");
        System.out.print("  Choose: ");
        String c = sc.nextLine().trim();
        List<Transaction> results;

        if (c.equals("1")) {
            System.out.print("  Last 4 digits: ");
            String digits = sc.nextLine().trim();
            results = txService.searchByCard(digits);
        } else if (c.equals("2")) {
            System.out.print("  Name: ");
            String name = sc.nextLine().trim();
            results = txService.searchByHolder(name);
        } else { invalid(); return; }

        if (results.isEmpty()) { System.out.println("  No results found."); return; }
        System.out.println("\n  " + results.size() + " result(s) found:");
        printTable(results);

        // Drill down
        System.out.print("\n  View details? Enter Transaction ID or press Enter to skip: ");
        String id = sc.nextLine().trim();
        if (!id.isEmpty()) {
            results.stream()
                   .filter(t -> t.getTransactionId().equalsIgnoreCase(id))
                   .findFirst()
                   .ifPresentOrElse(t -> { System.out.println(); t.printDetails(); },
                                    () -> System.out.println("  ID not found in results."));
        }
    }

    // ── Update Status ─────────────────────────────────────────────────────────

    private void updateStatus() {
        System.out.print("\n  Enter Transaction ID: ");
        String id = sc.nextLine().trim();
        System.out.println("  New Status: [1] NORMAL  [2] SUSPICIOUS  [3] FRAUD");
        System.out.print("  Choose: ");
        String c = sc.nextLine().trim();
        String status = switch (c) {
            case "1" -> "NORMAL";
            case "2" -> "SUSPICIOUS";
            case "3" -> "FRAUD";
            default  -> null;
        };
        if (status == null) { invalid(); return; }
        System.out.print("  Reason/Notes: ");
        String reason = sc.nextLine().trim();

        if (txService.updateStatus(id, status, reason)) {
            System.out.println("  ✔ Status updated to " + status);
        } else {
            System.out.println("  ✘ Transaction ID not found.");
        }
    }

    // ── Admin: Register User ──────────────────────────────────────────────────

    private void registerUser() {
        System.out.println("\n--- REGISTER NEW USER ---");
        System.out.print("  Username: ");
        String username = sc.nextLine().trim();
        System.out.print("  Password: ");
        String password = sc.nextLine().trim();
        System.out.println("  Role: [1] ADMIN  [2] ANALYST");
        System.out.print("  Choose: ");
        String role = sc.nextLine().trim().equals("1") ? "ADMIN" : "ANALYST";

        if (auth.registerUser(username, password, role)) {
            System.out.println("  ✔ User '" + username + "' registered as " + role);
        } else {
            System.out.println("  ✘ Username already exists.");
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void printTable(List<Transaction> list) {
        System.out.printf("  %-14s %-20s %-10s %-12s %-12s %s%n",
            "ID", "Card Holder", "Amount", "Status", "Date", "Merchant");
        System.out.println("  " + "-".repeat(85));
        for (Transaction t : list) {
            System.out.printf("  %-14s %-20s $%-9.2f %-12s %-12s %s%n",
                t.getTransactionId(),
                truncate(t.getCardHolder(), 19),
                t.getAmount(),
                coloured(t.getStatus()),
                t.getTimestamp().toLocalDate(),
                truncate(t.getMerchant(), 20)
            );
        }
    }

    private String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }

    private String coloured(String status) {
        return switch (status) {
            case "FRAUD"      -> "[FRAUD]     ";
            case "SUSPICIOUS" -> "[SUSPICIOUS]";
            default           -> "[NORMAL]    ";
        };
    }

    private void invalid() {
        System.out.println("  Invalid option.");
    }
}
