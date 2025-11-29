# Multithreaded Java Bank Server

## Project Overview
This project is a multithreaded client–server banking application implemented in Java.
It demonstrates:

Multi-threaded server architecture

Per-client dedicated threads

Thread-safe shared data structures

Use of synchronization (ReentrantLock) for critical sections

Clean client-server communication over TCP sockets

Compatibility with Java SE 17

The server manages shared bank accounts, and multiple clients can connect simultaneously to perform operations such as creating accounts, depositing, withdrawing, checking balances, viewing transaction history, and listing all accounts.


## Features
Multithreaded Server

Each connected client runs on its own thread (Thread + Runnable)

Server supports multiple simultaneous clients

Shared Bank Account Management

All clients interact with the same shared account store

Implemented using ConcurrentHashMap<String, Account>

Thread Safety

Account operations (deposit, withdraw) use ReentrantLock

Ensures race-free, consistent balances under concurrency

Client-Server Text Protocol

Clients can send commands such as:

CREATE <accountId>
DEPOSIT <accountId> <amount>
WITHDRAW <accountId> <amount>
BALANCE <accountId>
HISTORY <accountId>
LIST
QUIT

Java SE 17 Compatible

All code is written to compile cleanly under Java 17 (or above).

## Project Structure
BankServerProject/
└── src/
    ├── Account.java
    ├── ClientHandler.java
    ├── BankServer.java
    └── BankClient.java

## Requirements

Java 17+ (Project was built/tested with Java 21 but targets 17)

A terminal or IDE (VS Code recommended)

## How to Compile & Run
1. Compile All Classes
cd src
javac *.java

2. Start the Server
java BankServer


You should see:

BankServer running on port 5050

3. Start a Client in a Second Terminal
cd src
java BankClient


The client will display:

Welcome to the Multithreaded Bank Server!
You are client #1
Type HELP for commands.


You can open multiple terminals and run multiple clients simultaneously.

Sample Interaction

Client Terminal:

> CREATE alice
Account created.

> DEPOSIT alice 100
Deposited. New balance: 100.0

> BALANCE alice
Balance: 100.0

> HISTORY alice
Account alice created with balance 0.0
DEPOSIT: +100.0, new balance=100.0

> LIST
alice (100.0)

> QUIT
Goodbye!

## Synchronization Details

The Account class uses:

private final ReentrantLock lock = new ReentrantLock();


Every deposit/withdraw operation runs inside a critical section:

lock.lock();
try {
    // update state safely
} finally {
    lock.unlock();
}


This ensures consistent and thread-safe modification of balances even under heavy concurrency.

## Multithreading Details

The server uses a standard ServerSocket loop:

while (true) {
    Socket clientSocket = server.accept();
    new Thread(new ClientHandler(clientSocket, accounts, clientId)).start();
}


Each client connection gets its own handler thread.

## What This Project Demonstrates 

Multi-threaded Java server

Per-client threads

Java synchronization (ReentrantLock)

Simple TCP text protocol

Java 17 compatible code

Concurrent shared data (ConcurrentHashMap)

Full client-server communication

Clean, organized code

## License

This project is provided for educational and demonstration purposes.
Feel free to fork and modify!
