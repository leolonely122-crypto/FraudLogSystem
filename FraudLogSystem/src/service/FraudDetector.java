package service;

import model.Transaction;

import java.util.ArrayList;
import java.util.List;

public class FraudDetector {

    private static final double HIGH_AMOUNT_THRESHOLD = 5000.0;
    private static final double VERY_HIGH_THRESHOLD   = 15000.0;
    private static final String[] SUSPICIOUS_LOCATIONS = {
        "Unknown", "Anonymous", "Offshore", "VPN"
    };
    private static final String[] HIGH_RISK_MERCHANTS = {
        "CryptoExchange", "OnlineGambling", "WireTransfer", "Anonymous"
    };

    /**
     * Analyses a transaction and returns a flag reason string.
     * Returns empty string if transaction appears normal.
     */
    public static String analyse(Transaction t, List<Transaction> history) {
        List<String> reasons = new ArrayList<>();

        // Rule 1: Unusually high amount
        if (t.getAmount() >= VERY_HIGH_THRESHOLD) {
            reasons.add("Amount extremely high ($" + String.format("%.2f", t.getAmount()) + ")");
        } else if (t.getAmount() >= HIGH_AMOUNT_THRESHOLD) {
            reasons.add("Amount above threshold ($" + String.format("%.2f", t.getAmount()) + ")");
        }

        // Rule 2: Suspicious location
        for (String loc : SUSPICIOUS_LOCATIONS) {
            if (t.getLocation().toLowerCase().contains(loc.toLowerCase())) {
                reasons.add("Suspicious location: " + t.getLocation());
                break;
            }
        }

        // Rule 3: High-risk merchant
        for (String merchant : HIGH_RISK_MERCHANTS) {
            if (t.getMerchant().toLowerCase().contains(merchant.toLowerCase())) {
                reasons.add("High-risk merchant: " + t.getMerchant());
                break;
            }
        }

        // Rule 4: Rapid repeat transactions for same card
        long recentCount = history.stream()
            .filter(h -> h.getCardNumber().equals(t.getCardNumber()))
            .filter(h -> h.getTimestamp().isAfter(t.getTimestamp().minusMinutes(10)))
            .count();
        if (recentCount >= 3) {
            reasons.add("Rapid repeat transactions (" + recentCount + " in 10 min)");
        }

        // Rule 5: Round-number large amounts (often probing)
        if (t.getAmount() >= 1000 && t.getAmount() % 1000 == 0) {
            reasons.add("Suspicious round amount");
        }

        return String.join("; ", reasons);
    }

    /** Determines status label based on flag reason severity. */
    public static String determineStatus(String flagReason) {
        if (flagReason == null || flagReason.isEmpty()) return "NORMAL";
        long count = flagReason.chars().filter(c -> c == ';').count() + 1;
        return count >= 2 ? "FRAUD" : "SUSPICIOUS";
    }
}
