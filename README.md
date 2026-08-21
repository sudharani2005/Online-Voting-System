# Online-Voting-System

A **console-based Online Voting System** developed using Java and Object-Oriented Programming concepts.

## Features

* Voter registration with age and Aadhaar validation
* OTP-based voter verification
* Secure voter login and voting
* Prevention of duplicate voting
* Lost Voter ID / Aadhaar recovery
* Admin login and election result viewing
* OTP attempt limits and temporary session locking
* Live election vote tally
* Digital vote receipt generation
* NOTA option

## Technologies Used

* **Java**
* **OOP Concepts**
* **Collections Framework**
* **HashMap**
* **Exception Handling**
* **Java Scanner**
* **Random OTP Generation**

## OOP Concepts

* **Encapsulation** – Private fields with getters
* **Inheritance** – `Voter` and `Admin` extend `User`
* **Abstraction** – Abstract `User` class
* **Polymorphism** – Overriding `displayDashboard()`
* **Inner Class** – `Candidate.Profile`
* **Composition** – `Candidate` contains a `Profile` object

## Main Modules

1. **Voter Registration**
2. **Cast Vote**
3. **Lost Voter ID Recovery**
4. **Admin Portal**
5. **Election Results**
6. **Exit**

## How to Run

```bash
javac OnlineVotingApp.java
java OnlineVotingApp
```

## Project Structure

```text
OnlineVotingApp.java
README.md
```
