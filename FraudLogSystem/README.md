# Credit Card Fraud Log System
## Java Console Application

---

## Project Structure

```
FraudLogSystem/
├── src/
│   ├── Main.java                     ← Entry point
│   ├── model/
│   │   ├── User.java                 ← User data model
│   │   └── Transaction.java          ← Transaction data model
│   ├── util/
│   │   ├── DataStore.java            ← File-based persistence
│   │   └── HashUtil.java             ← SHA-256 password hashing
│   ├── service/
│   │   ├── AuthService.java          ← Login / register logic
│   │   ├── FraudDetector.java        ← Heuristic fraud rules engine
│   │   └── TransactionService.java   ← Transaction CRUD & search
│   └── menu/
│       └── MainMenu.java             ← Console UI
├── data/                             ← Auto-created on first run
│   ├── users.txt                     ← User accounts (hashed passwords)
│   └── transactions.csv              ← Transaction log (pipe-delimited)
├── run.sh                            ← Build & run (Linux/Mac)
└── run.bat                           ← Build & run (Windows)
```

---

## How to Build & Run

### Prerequisites
- Java JDK 17+ installed

### Linux / Mac
```bash
chmod +x run.sh
./run.sh
```

### Windows
```
run.bat
```

### Manual Compile (any OS)
```bash
mkdir out
javac -d out src/model/*.java src/util/*.java src/service/*.java src/menu/*.java src/Main.java
cd out
java Main
```

---

## Default Accounts

| Username | Password     | Role    |
|----------|-------------|---------|
| admin    | admin123    | ADMIN   |
| analyst  | analyst123  | ANALYST |

---

## Features

### Authentication
- Secure login with SHA-256 hashed passwords
- Role-based access (ADMIN / ANALYST)
- Admin can register new users

### Transaction Logging
- Log transactions with card number, holder name, amount, merchant, location
- Card numbers automatically masked (shows only last 4 digits)
- Auto-generated unique Transaction IDs (TXN-XXXXXXXX)

### Fraud Detection (Automatic)
The system automatically flags transactions based on these rules:

| Rule | Trigger |
|------|---------|
| High Amount | Over $5,000 |
| Extreme Amount | Over $15,000 |
| Suspicious Location | "Unknown", "Offshore", "VPN", etc. |
| High-Risk Merchant | CryptoExchange, OnlineGambling, etc. |
| Rapid Repeat | 3+ transactions on same card within 10 minutes |
| Round Amount | Large round numbers (e.g. $1000, $5000) |

- 1 flag trigger → **SUSPICIOUS**
- 2+ flag triggers → **FRAUD**

### View & Search
- View all transactions (newest first)
- Filter by SUSPICIOUS or FRAUD
- Search by last 4 digits of card
- Search by card holder name
- Drill down to full transaction details

### Status Management
- Manually override any transaction status
- Add notes/reason for status change

### System Summary
- Total transaction count and value
- Breakdown by status
- Total flagged amount at risk

---

## Data Storage
All data is stored as plain text files in the `data/` folder:
- **users.txt** — comma-separated: `username,sha256hash,role`
- **transactions.csv** — pipe-separated transaction records

No external database required.
