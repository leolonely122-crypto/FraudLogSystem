package service;

import model.Transaction;
import util.DataStore;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class TransactionService {

    public Transaction logTransaction(String cardNumber, String cardHolder, double amount,
                                      String merchant, String location, String loggedBy) {
        List<Transaction> all = DataStore.loadTransactions();

        String id = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String flagReason = FraudDetector.analyse(
            new Transaction(id, cardNumber, cardHolder, amount, merchant, location,
                            LocalDateTime.now(), "NORMAL", "", loggedBy),
            all
        );
        String status = FraudDetector.determineStatus(flagReason);

        Transaction t = new Transaction(id, cardNumber, cardHolder, amount, merchant,
                                        location, LocalDateTime.now(), status, flagReason, loggedBy);
        DataStore.appendTransaction(t);
        return t;
    }

    public List<Transaction> getAllTransactions() {
        return DataStore.loadTransactions()
                        .stream()
                        .sorted(Comparator.comparing(Transaction::getTimestamp).reversed())
                        .collect(Collectors.toList());
    }

    public List<Transaction> getByStatus(String status) {
        return getAllTransactions().stream()
                .filter(t -> t.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    public List<Transaction> searchByCard(String last4) {
        return getAllTransactions().stream()
                .filter(t -> t.getCardNumber().endsWith(last4))
                .collect(Collectors.toList());
    }

    public List<Transaction> searchByHolder(String name) {
        return getAllTransactions().stream()
                .filter(t -> t.getCardHolder().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public boolean updateStatus(String txnId, String newStatus, String reason) {
        List<Transaction> all = DataStore.loadTransactions();
        for (Transaction t : all) {
            if (t.getTransactionId().equalsIgnoreCase(txnId)) {
                t.setStatus(newStatus);
                t.setFlagReason(reason);
                DataStore.saveAllTransactions(all);
                return true;
            }
        }
        return false;
    }

    public void printSummary() {
        List<Transaction> all = getAllTransactions();
        long normal     = all.stream().filter(t -> t.getStatus().equals("NORMAL")).count();
        long suspicious = all.stream().filter(t -> t.getStatus().equals("SUSPICIOUS")).count();
        long fraud      = all.stream().filter(t -> t.getStatus().equals("FRAUD")).count();
        double totalAmt = all.stream().mapToDouble(Transaction::getAmount).sum();
        double fraudAmt = all.stream().filter(t -> !t.getStatus().equals("NORMAL"))
                              .mapToDouble(Transaction::getAmount).sum();

        System.out.println("\n  ┌─────────────────────────────────────┐");
        System.out.println("  │           SYSTEM SUMMARY            │");
        System.out.println("  ├─────────────────────────────────────┤");
        System.out.printf ("  │  Total Transactions : %-14d│%n", all.size());
        System.out.printf ("  │  Normal             : %-14d│%n", normal);
        System.out.printf ("  │  Suspicious         : %-14d│%n", suspicious);
        System.out.printf ("  │  Fraud              : %-14d│%n", fraud);
        System.out.printf ("  │  Total Value        : $%-13.2f│%n", totalAmt);
        System.out.printf ("  │  Flagged Value      : $%-13.2f│%n", fraudAmt);
        System.out.println("  └─────────────────────────────────────┘");
    }
}
