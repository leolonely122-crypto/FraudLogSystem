@echo off
echo Building Credit Card Fraud Log System...

set SRC=src
set OUT=out

if not exist %OUT% mkdir %OUT%

javac -d %OUT% ^
  %SRC%\model\User.java ^
  %SRC%\model\Transaction.java ^
  %SRC%\util\HashUtil.java ^
  %SRC%\util\DataStore.java ^
  %SRC%\service\FraudDetector.java ^
  %SRC%\service\TransactionService.java ^
  %SRC%\service\AuthService.java ^
  %SRC%\menu\MainMenu.java ^
  %SRC%\Main.java

if %ERRORLEVEL% == 0 (
    echo Build successful! Starting application...
    echo.
    cd %OUT%
    java Main
) else (
    echo Build failed. Please check errors above.
    pause
)
