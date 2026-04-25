#!/bin/bash
# Credit Card Fraud Log System - Build & Run Script

echo "Building Credit Card Fraud Log System..."

SRC=src
OUT=out

mkdir -p $OUT

# Compile
javac -d $OUT \
  $SRC/model/User.java \
  $SRC/model/Transaction.java \
  $SRC/util/HashUtil.java \
  $SRC/util/DataStore.java \
  $SRC/service/FraudDetector.java \
  $SRC/service/TransactionService.java \
  $SRC/service/AuthService.java \
  $SRC/menu/MainMenu.java \
  $SRC/Main.java

if [ $? -eq 0 ]; then
  echo "Build successful! Starting application..."
  echo ""
  cd $OUT
  java Main
else
  echo "Build failed. Please check errors above."
fi
