package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String transactionId;
    private String cardNumber;    // masked
    private String cardHolder;
    private double amount;
    private String merchant;
    private String location;
    private LocalDateTime timestamp;
    private String status;        // NORMAL, SUSPICIOUS, FRAUD
    private String flagReason;
    private String loggedBy;

    public Transaction(String transactionId, String cardNumber, String cardHolder,
                       double amount, String merchant, String location,
                       LocalDateTime timestamp, String status, String flagReason, String loggedBy) {
        this.transactionId = transactionId;
        this.cardNumber    = maskCard(cardNumber);
        this.cardHolder    = cardHolder;
        this.amount        = amount;
        this.merchant      = merchant;
        this.location      = location;
        this.timestamp     = timestamp;
        this.status        = status;
        this.flagReason    = flagReason;
        this.loggedBy      = loggedBy;
    }

    private String maskCard(String card) {
        if (card == null || card.length() < 4) return card;
        return "**** **** **** " + card.substring(card.length() - 4);
    }

    // Getters
    public String getTransactionId() { return transactionId; }
    public String getCardNumber()    { return cardNumber; }
    public String getCardHolder()    { return cardHolder; }
    public double getAmount()        { return amount; }
    public String getMerchant()      { return merchant; }
    public String getLocation()      { return location; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getStatus()        { return status; }
    public String getFlagReason()    { return flagReason; }
    public String getLoggedBy()      { return loggedBy; }

    public void setStatus(String status)         { this.status = status; }
    public void setFlagReason(String flagReason) { this.flagReason = flagReason; }

    // CSV serialization
    public String toCsv() {
        return String.join("|",
            transactionId,
            cardNumber,
            cardHolder,
            String.valueOf(amount),
            merchant,
            location,
            timestamp.format(FMT),
            status,
            flagReason.replace("|", ";"),
            loggedBy
        );
    }

    public static Transaction fromCsv(String line) {
        String[] p = line.split("\\|", 10);
        if (p.length < 10) return null;
        return new Transaction(
            p[0], p[1], p[2],
            Double.parseDouble(p[3]),
            p[4], p[5],
            LocalDateTime.parse(p[6], FMT),
            p[7], p[8], p[9]
        );
    }

    public void printDetails() {
        System.out.println("  Transaction ID : " + transactionId);
        System.out.println("  Card Number    : " + cardNumber);
        System.out.println("  Card Holder    : " + cardHolder);
        System.out.printf ("  Amount         : $%.2f%n", amount);
        System.out.println("  Merchant       : " + merchant);
        System.out.println("  Location       : " + location);
        System.out.println("  Timestamp      : " + timestamp.format(FMT));
        System.out.println("  Status         : " + status);
        System.out.println("  Flag Reason    : " + (flagReason.isEmpty() ? "N/A" : flagReason));
        System.out.println("  Logged By      : " + loggedBy);
    }
}
