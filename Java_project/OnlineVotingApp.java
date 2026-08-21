import java.util.*;

// ============================================================
// ANSI COLOR CONSTANTS
// ============================================================
class ConsoleColors {

    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN = "\u001B[36m";
    public static final String GREEN = "\u001B[32m";
    public static final String RED = "\u001B[31m";
    public static final String PURPLE = "\u001B[35m";
}


// ============================================================
// ABSTRACT USER CLASS
// ============================================================
abstract class User {

    private final String userId;
    private final String name;
    private final String mobileNumber;

    public User(String userId, String name, String mobileNumber) {
        this.userId = userId;
        this.name = name;
        this.mobileNumber = mobileNumber;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public abstract void displayDashboard();
}


// ============================================================
// VOTER CLASS
// ============================================================
class Voter extends User {

    private boolean hasVoted;

    public Voter(String userId, String name, String mobileNumber) {
        super(userId, name, mobileNumber);
        this.hasVoted = false;
    }

    public boolean hasVoted() {
        return hasVoted;
    }

    public void markVoted() {
        hasVoted = true;
    }

    @Override
    public void displayDashboard() {

        System.out.println(
        ConsoleColors.CYAN +
        "\n==========================================" +
        ConsoleColors.RESET
        );

        System.out.println(
        ConsoleColors.BOLD +
        "            VOTER DASHBOARD" +
        ConsoleColors.RESET
        );

        System.out.println(
        ConsoleColors.CYAN +
        "==========================================" +
        ConsoleColors.RESET
        );

        System.out.println("Voter Name  : " + getName());
        System.out.println("Aadhaar/ID  : " + getUserId());
        System.out.println("Mobile No   : " + getMobileNumber());

        if (hasVoted) {

            System.out.println(
            "Status      : " +
            ConsoleColors.RED +
            "Already Voted" +
            ConsoleColors.RESET
            );

        } else {

            System.out.println(
            "Status      : " +
            ConsoleColors.GREEN +
            "Eligible to Vote" +
            ConsoleColors.RESET
            );
        }

        System.out.println(
        ConsoleColors.CYAN +
        "------------------------------------------" +
        ConsoleColors.RESET
        );
    }
}


// ============================================================
// ADMIN CLASS
// ============================================================
class Admin extends User {

    private final String password;

    public Admin(
    String userId,
    String name,
    String mobileNumber,
    String password) {

        super(userId, name, mobileNumber);
        this.password = password;
    }

    public boolean authenticate(String enteredPassword) {
        return password.equals(enteredPassword);
    }

    @Override
    public void displayDashboard() {

        System.out.println(
        ConsoleColors.PURPLE +
        "\n===================================================" +
        ConsoleColors.RESET
        );

        System.out.println(
        ConsoleColors.BOLD +
        "             ADMINISTRATOR DASHBOARD" +
        ConsoleColors.RESET
        );

        System.out.println(
        ConsoleColors.PURPLE +
        "===================================================" +
        ConsoleColors.RESET
        );

        // Only Admin ID is displayed.
        // Password is NEVER displayed.
        System.out.println("Admin ID : " + getUserId());

        System.out.println(
        ConsoleColors.PURPLE +
        "---------------------------------------------------" +
        ConsoleColors.RESET
        );
    }
}


// ============================================================
// CANDIDATE CLASS
// ============================================================
class Candidate {

    private final String candidateId;
    private final String name;
    private final String party;
    private final Profile profile;
    private int voteCount;

    public Candidate(
    String candidateId,
    String name,
    String party,
    String bio) {

        this.candidateId = candidateId;
        this.name = name;
        this.party = party;
        this.profile = new Profile(bio);
        this.voteCount = 0;
    }

    // ========================================================
    // STATIC INNER CLASS
    // ========================================================
    public static class Profile {

        private final String bio;

        public Profile(String bio) {
            this.bio = bio;
        }

        public String getBio() {
            return bio;
        }
    }

    public String getCandidateId() {
        return candidateId;
    }

    public String getName() {
        return name;
    }

    public String getParty() {
        return party;
    }

    public Profile getProfile() {
        return profile;
    }

    public int getVoteCount() {
        return voteCount;
    }

    public void incrementVote() {
        voteCount++;
    }
}


// ============================================================
// ELECTION SERVICE
// ============================================================
class ElectionService {

    private final Map<String, Candidate> candidates =
    new HashMap<>();

    /*
    * Aadhaar/User ID is used as the key.
    *
    * Therefore the same Aadhaar cannot be registered twice.
    */
    private final Map<String, Voter> registeredVoters =
    new HashMap<>();

    /*
    * Stores voting lock time for each voter separately.
    *
    * voter ID -> unlock time
    */
    private final Map<String, Long> lockedVoters =
    new HashMap<>();

    /*
    * Stores registration lock time separately.
    *
    * Aadhaar -> unlock time
    */
    private final Map<String, Long> lockedRegistrations =
    new HashMap<>();

    private final Random random = new Random();


    // ========================================================
    // VOTE RECEIPT
    // ========================================================
    public class VoteReceipt {

        private final String receiptId;
        private final String candidateName;
        private final long timestamp;

        public VoteReceipt(String candidateName) {

            int randomToken =
            100000 + random.nextInt(900000);

            receiptId = "REC-" + randomToken;
            this.candidateName = candidateName;
            timestamp = System.currentTimeMillis();
        }

        public void printReceipt() {

            System.out.println(
            ConsoleColors.GREEN +
            "\n------------------------------------------" +
            ConsoleColors.RESET
            );

            System.out.println(
            ConsoleColors.BOLD +
            "          DIGITAL VOTE RECEIPT" +
            ConsoleColors.RESET
            );

            System.out.println(
            "Receipt Token : " + receiptId
            );

            System.out.println(
            "Choice Cast   : " + candidateName
            );

            System.out.println(
            "Timestamp     : " + timestamp
            );

            System.out.println(
            ConsoleColors.GREEN +
            "------------------------------------------" +
            ConsoleColors.RESET
            );
        }
    }


    // ========================================================
    // REGISTER VOTER
    // ========================================================
    public void registerVoter(Voter voter) {

        registeredVoters.put(
        voter.getUserId(),
        voter
        );
    }


    // ========================================================
    // CHECK DUPLICATE AADHAAR
    // ========================================================
    public boolean isAadhaarRegistered(String aadhaar) {

        return registeredVoters.containsKey(aadhaar);
    }


    // ========================================================
    // ADD CANDIDATE
    // ========================================================
    public void addCandidate(Candidate candidate) {

        candidates.put(
        candidate.getCandidateId(),
        candidate
        );
    }


    // ========================================================
    // FIND VOTER BY ID
    // ========================================================
    public Voter authenticateVoter(String voterId) {

        return registeredVoters.get(voterId);
    }


    // ========================================================
    // FIND VOTER BY MOBILE
    // ========================================================
    public Voter findVoterByMobile(String mobile) {

        for (Voter voter : registeredVoters.values()) {

            if (voter.getMobileNumber().equals(mobile)) {
                return voter;
            }
        }

        return null;
    }


    // ========================================================
    // GENERATE OTP
    // ========================================================
    public int generateOTP() {

        return 100000 + random.nextInt(900000);
    }


    // ========================================================
    // GET CANDIDATES
    // ========================================================
    public Collection<Candidate> getCandidates() {

        return candidates.values();
    }


    // ========================================================
    // VOTING SESSION LOCK
    // ========================================================

    public void lockVoter(
    String voterId,
    long lockTimeMillis) {

        long unlockTime =
        System.currentTimeMillis()
        + lockTimeMillis;

        lockedVoters.put(
        voterId,
        unlockTime
        );
    }


    public boolean isVoterLocked(String voterId) {

        if (!lockedVoters.containsKey(voterId)) {
            return false;
        }

        long unlockTime =
        lockedVoters.get(voterId);

        // Lock period completed
        if (System.currentTimeMillis() >= unlockTime) {

            lockedVoters.remove(voterId);

            return false;
        }

        return true;
    }


    public long getRemainingLockTime(String voterId) {

        if (!lockedVoters.containsKey(voterId)) {
            return 0;
        }

        long remaining =
        lockedVoters.get(voterId)
        - System.currentTimeMillis();

        return Math.max(0, remaining);
    }


    // ========================================================
    // REGISTRATION SESSION LOCK
    // ========================================================

    public void lockRegistration(
    String aadhaar,
    long lockTimeMillis) {

        long unlockTime =
        System.currentTimeMillis()
        + lockTimeMillis;

        lockedRegistrations.put(
        aadhaar,
        unlockTime
        );
    }


    public boolean isRegistrationLocked(String aadhaar) {

        if (!lockedRegistrations.containsKey(aadhaar)) {
            return false;
        }

        long unlockTime =
        lockedRegistrations.get(aadhaar);

        // Lock period completed
        if (System.currentTimeMillis() >= unlockTime) {

            lockedRegistrations.remove(aadhaar);

            return false;
        }

        return true;
    }


    public long getRegistrationLockTime(String aadhaar) {

        if (!lockedRegistrations.containsKey(aadhaar)) {
            return 0;
        }

        long remaining =
        lockedRegistrations.get(aadhaar)
        - System.currentTimeMillis();

        return Math.max(0, remaining);
    }


    // ========================================================
    // CAST VOTE
    // ========================================================
    public boolean castVote(
    Voter voter,
    String candidateId,
    Scanner scanner) {

        // ----------------------------------------------------
        // CHECK WHETHER THIS VOTER IS LOCKED
        // ----------------------------------------------------

        if (isVoterLocked(voter.getUserId())) {

            long remaining =
            getRemainingLockTime(
            voter.getUserId()
            );

            long seconds =
            (remaining + 999) / 1000;

            System.out.println(
            ConsoleColors.RED +
            "\n[SECURITY ALERT] Your voting session is locked." +
            ConsoleColors.RESET
            );

            System.out.println(
            "Please try again after approximately "
            + seconds
            + " seconds."
            );

            return false;
        }


        // ----------------------------------------------------
        // CHECK ALREADY VOTED
        // ----------------------------------------------------

        if (voter.hasVoted()) {

            System.out.println(
            ConsoleColors.RED +
            "\n[ERROR] You have already cast your vote!" +
            ConsoleColors.RESET
            );

            return false;
        }


        // ----------------------------------------------------
        // FIND CANDIDATE
        // ----------------------------------------------------

        Candidate candidate =
        candidates.get(candidateId);

        if (candidate == null) {

            System.out.println(
            ConsoleColors.RED +
            "\n[ERROR] Invalid Candidate ID." +
            ConsoleColors.RESET
            );

            return false;
        }


        // ----------------------------------------------------
        // GENERATE OTP
        // ----------------------------------------------------

        int otp = generateOTP();

        System.out.println(
        ConsoleColors.YELLOW +
        "\n[SMS GATEWAY] OTP sent to registered mobile "
        + voter.getMobileNumber()
        + ": "
        + otp +
        ConsoleColors.RESET
        );


        int wrongAttempts = 0;
        final int MAX_ATTEMPTS = 3;


        // ----------------------------------------------------
        // OTP LOOP
        // ----------------------------------------------------

        while (true) {

            System.out.print(
            "\nEnter 6-digit OTP: "
            );

            String enteredOtp =
            scanner.nextLine().trim();


            int userOtp;

            try {

                userOtp =
                Integer.parseInt(enteredOtp);

            } catch (NumberFormatException e) {

                wrongAttempts++;

                System.out.println(
                ConsoleColors.RED +
                "\n[ERROR] OTP must contain only numbers!" +
                ConsoleColors.RESET
                );

                System.out.println(
                "Wrong Attempts: "
                + wrongAttempts
                + "/"
                + MAX_ATTEMPTS
                );

                if (wrongAttempts >= MAX_ATTEMPTS) {

                    lockVoter(
                    voter.getUserId(),
                    120000
                    );

                    System.out.println(
                    ConsoleColors.RED +
                    "\n==========================================" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    ConsoleColors.BOLD +
                    "       VOTING SESSION LOCKED" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    ConsoleColors.RED +
                    "==========================================" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    "Wrong OTP entered 3 times."
                    );

                    System.out.println(
                    "Your voting session is locked for 2 minutes."
                    );

                    System.out.println(
                    "Other voters can continue using the system."
                    );

                    return false;
                }


                // Wrong OTP -> Resend / Exit
                System.out.println(
                "\nWhat would you like to do?"
                );

                System.out.println(
                "1. Resend OTP"
                );

                System.out.println(
                "2. Exit"
                );

                System.out.print(
                "Select option: "
                );

                String choice =
                scanner.nextLine().trim();


                if (choice.equals("1")) {

                    otp = generateOTP();

                    System.out.println(
                    ConsoleColors.YELLOW +
                    "\n[SMS GATEWAY] New OTP sent to registered mobile "
                    + voter.getMobileNumber()
                    + ": "
                    + otp +
                    ConsoleColors.RESET
                    );

                    continue;

                } else {

                    System.out.println(
                    "\nVoting session exited."
                    );

                    return false;
                }
            }


            // ------------------------------------------------
            // CORRECT OTP
            // ------------------------------------------------

            if (userOtp == otp) {

                System.out.println(
                ConsoleColors.GREEN +
                "\n[OTP VERIFIED SUCCESSFULLY]" +
                ConsoleColors.RESET
                );


                candidate.incrementVote();

                voter.markVoted();


                VoteReceipt receipt =
                new VoteReceipt(
                candidate.getName()
                );

                receipt.printReceipt();


                System.out.println(
                ConsoleColors.GREEN +
                "\n[SUCCESS] Your vote has been recorded." +
                ConsoleColors.RESET
                );

                return true;
            }


            // ------------------------------------------------
            // WRONG OTP
            // ------------------------------------------------

            wrongAttempts++;

            System.out.println(
            ConsoleColors.RED +
            "\n[ERROR] Invalid OTP!" +
            ConsoleColors.RESET
            );

            System.out.println(
            "Wrong Attempts: "
            + wrongAttempts
            + "/"
            + MAX_ATTEMPTS
            );


            // ------------------------------------------------
            // THREE WRONG ATTEMPTS
            // ------------------------------------------------

            if (wrongAttempts >= MAX_ATTEMPTS) {

                lockVoter(
                voter.getUserId(),
                120000
                );

                System.out.println(
                ConsoleColors.RED +
                "\n==========================================" +
                ConsoleColors.RESET
                );

                System.out.println(
                ConsoleColors.BOLD +
                "       VOTING SESSION LOCKED" +
                ConsoleColors.RESET
                );

                System.out.println(
                ConsoleColors.RED +
                "==========================================" +
                ConsoleColors.RESET
                );

                System.out.println(
                "You entered the wrong OTP 3 times."
                );

                System.out.println(
                "Your voting session is locked for 2 minutes."
                );

                System.out.println(
                "Other voters can continue using the system."
                );

                return false;
            }


            // ------------------------------------------------
            // RESEND OR EXIT
            // ------------------------------------------------

            System.out.println(
            "\nWhat would you like to do?"
            );

            System.out.println(
            "1. Resend OTP"
            );

            System.out.println(
            "2. Exit"
            );

            System.out.print(
            "Select option: "
            );

            String choice =
            scanner.nextLine().trim();


            if (choice.equals("1")) {

                otp = generateOTP();

                System.out.println(
                ConsoleColors.YELLOW +
                "\n[SMS GATEWAY] New OTP sent to registered mobile "
                + voter.getMobileNumber()
                + ": "
                + otp +
                ConsoleColors.RESET
                );

                System.out.println(
                "Please enter the new OTP."
                );

                continue;

            } else {

                System.out.println(
                "\nVoting session exited."
                );

                return false;
            }
        }
    }


    // ========================================================
    // DISPLAY TALLY
    // ========================================================
    public void displayTally() {

        System.out.println(
        ConsoleColors.BOLD +
        "\n=== LIVE ELECTION TALLY RESULTS ===" +
        ConsoleColors.RESET
        );

        for (Candidate candidate :
        candidates.values()) {

            System.out.printf(
            "%s (%s%s%s) - Total Votes: %s%d%s%n",
            candidate.getName(),
            ConsoleColors.YELLOW,
            candidate.getParty(),
            ConsoleColors.RESET,
            ConsoleColors.GREEN,
            candidate.getVoteCount(),
            ConsoleColors.RESET
            );
        }
    }
}


// ============================================================
// MAIN APPLICATION
// ============================================================
public class OnlineVotingApp {

    // ========================================================
    // MAIN
    // ========================================================
    public static void main(String[] args) {

        ElectionService electionService =
        new ElectionService();


        // ====================================================
        // CANDIDATE 1
        // ====================================================

        electionService.addCandidate(
        new Candidate(
        "C101",
        "Y. S. Jagan Mohan Reddy",
        "YSRCP (Axis Powers)",
        "Focus on welfare schemes and regional development."
        )
        );


        // ====================================================
        // CANDIDATE 2
        // ====================================================

        electionService.addCandidate(
        new Candidate(
        "C102",
        "N. Chandrababu Naidu",
        "TDP (Alliance Powers)",
        "Focus on infrastructure, technology, and economic growth."
        )
        );


        // ====================================================
        // NOTA
        // ====================================================

        electionService.addCandidate(
        new Candidate(
        "NOTA",
        "NOTA",
        "None of the Above",
        "Select this option if you do not want to vote for any candidate."
        )
        );


        // ====================================================
        // SAMPLE VOTERS
        // ====================================================

        electionService.registerVoter(
        new Voter(
        "123456789012",
        "John Doe",
        "9876543210"
        )
        );

        electionService.registerVoter(
        new Voter(
        "987654321098",
        "Jane Miller",
        "9123456789"
        )
        );


        // ====================================================
        // ADMIN
        //
        // Admin ID : ADMIN01
        // Password : admin123
        // ====================================================

        Admin admin =
        new Admin(
        "ADMIN01",
        "Chief Election Officer",
        "9999999999",
        "Admin@123"
        );


        Scanner scanner =
        new Scanner(System.in);


        // ====================================================
        // MAIN LOOP
        // ====================================================

        mainLoop:

        while (true) {

            printMainHeader();

            System.out.println(
            "1. New Voter Registration"
            );

            System.out.println(
            "2. Voter Portal (Cast Vote)"
            );

            System.out.println(
            "3. Lost Voter ID / Aadhaar Recovery"
            );

            System.out.println(
            "4. Admin Portal"
            );

            System.out.println(
            "5. Exit System"
            );


            System.out.print(
            ConsoleColors.BOLD +
            "\nSelect Option (or type 'B' to exit): " +
            ConsoleColors.RESET
            );


            String mainChoice =
            scanner.nextLine().trim();


            if (mainChoice.equalsIgnoreCase("B")) {

                System.out.println(
                ConsoleColors.YELLOW +
                "\nThank you for using Voting Portal. Jai Hind!" +
                ConsoleColors.RESET
                );

                break;
            }


            switch (mainChoice) {

                case "1":

                registerNewVoterPortal(
                scanner,
                electionService
                );

                break;


                case "2":

                voterPortal(
                scanner,
                electionService
                );

                break;


                case "3":

                recoverIDPortal(
                scanner,
                electionService
                );

                break;


                case "4":

                adminLogin(
                scanner,
                admin,
                electionService
                );

                break;


                case "5":

                System.out.println(
                ConsoleColors.YELLOW +
                "\nThank you for using Voting Portal. Jai Hind!" +
                ConsoleColors.RESET
                );

                break mainLoop;


                default:

                System.out.println(
                ConsoleColors.RED +
                "Invalid option! Try again." +
                ConsoleColors.RESET
                );
            }
        }


        scanner.close();
    }


    // ========================================================
    // MAIN HEADER
    // ========================================================
    private static void printMainHeader() {

        System.out.println(
        ConsoleColors.YELLOW +
        "\n***************************************************" +
        ConsoleColors.RESET
        );

        System.out.println(
        ConsoleColors.BOLD +
        ConsoleColors.YELLOW +
        "                 NAMASTE BHARATH" +
        ConsoleColors.RESET
        );

        System.out.println(
        ConsoleColors.CYAN +
        "             ONLINE VOTING PORTAL" +
        ConsoleColors.RESET
        );

        System.out.println(
        ConsoleColors.YELLOW +
        "***************************************************" +
        ConsoleColors.RESET
        );
    }


    // ========================================================
    // ADMIN LOGIN
    // ========================================================
    private static void adminLogin(
    Scanner scanner,
    Admin admin,
    ElectionService electionService) {

        final int MAX_LOGIN_ATTEMPTS = 3;

        int attempts = 0;


        System.out.println(
        ConsoleColors.PURPLE +
        "\n==========================================" +
        ConsoleColors.RESET
        );

        System.out.println(
        ConsoleColors.BOLD +
        "              ADMIN LOGIN" +
        ConsoleColors.RESET
        );

        System.out.println(
        ConsoleColors.PURPLE +
        "==========================================" +
        ConsoleColors.RESET
        );


        while (attempts < MAX_LOGIN_ATTEMPTS) {

            System.out.print(
            "Enter Admin ID: "
            );

            String adminId =
            scanner.nextLine().trim();


            if (adminId.equalsIgnoreCase("B")) {
                return;
            }


            System.out.print(
            "Enter Password: "
            );

            String password =
            scanner.nextLine();


            if (admin.getUserId().equals(adminId)
            && admin.authenticate(password)) {

                System.out.println(
                ConsoleColors.GREEN +
                "\n[LOGIN SUCCESSFUL] Welcome Administrator!" +
                ConsoleColors.RESET
                );


                admin.displayDashboard();

                electionService.displayTally();


                System.out.println(
                "\nPress ENTER to return to Main Menu..."
                );

                scanner.nextLine();

                return;
            }


            attempts++;


            System.out.println(
            ConsoleColors.RED +
            "\n[ERROR] Invalid Admin ID or Password!" +
            ConsoleColors.RESET
            );

            System.out.println(
            "Attempts remaining: "
            + (MAX_LOGIN_ATTEMPTS - attempts)
            );
        }


        System.out.println(
        ConsoleColors.RED +
        "\n[SECURITY ALERT] Maximum admin login attempts exceeded." +
        ConsoleColors.RESET
        );

        System.out.println(
        "Admin access denied."
        );

        System.out.println(
        "\nPress ENTER to return to Main Menu..."
        );

        scanner.nextLine();
    }



    // ========================================================
    // STRONG ADMIN PASSWORD VALIDATION
    // ========================================================
    private static boolean isStrongAdminPassword(String password) {

        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char ch : password.toCharArray()) {

            if (Character.isUpperCase(ch)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(ch)) {
                hasLowercase = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            } else {
                hasSpecial = true;
            }
        }

        return hasUppercase
                && hasLowercase
                && hasDigit
                && hasSpecial;
    }

    // ========================================================
    // NEW VOTER REGISTRATION
    // ========================================================
    private static void registerNewVoterPortal(
    Scanner scanner,
    ElectionService service) {

        while (true) {

            System.out.println(
            ConsoleColors.CYAN +
            "\n----------------------------------" +
            ConsoleColors.RESET
            );

            System.out.println(
            ConsoleColors.BOLD +
            "       NEW VOTER REGISTRATION" +
            ConsoleColors.RESET
            );

            System.out.println(
            ConsoleColors.CYAN +
            "----------------------------------" +
            ConsoleColors.RESET
            );

            System.out.println(
            "(Type 'B' at any prompt to Go Back)"
            );


            // =================================================
            // AGE VERIFICATION
            // =================================================

            System.out.print(
                    "Enter Age: "
            );

            String ageInput =
                    scanner.nextLine().trim();

            if (ageInput.equalsIgnoreCase("B")) {
                return;
            }

            int age;

            try {
                age = Integer.parseInt(ageInput);
            } catch (NumberFormatException e) {

                System.out.println(
                        ConsoleColors.RED +
                        "[!] Invalid age. Please enter a valid number." +
                        ConsoleColors.RESET
                );

                continue;
            }

            if (age < 18) {

                System.out.println(
                        ConsoleColors.RED +
                        "[!] Not eligible to vote. Minimum age is 18." +
                        ConsoleColors.RESET
                );

                System.out.println(
                        "Registration cannot continue."
                );

                return;
            }

            System.out.println(
                    ConsoleColors.GREEN +
                    "[✓] Age verified. You are eligible to register." +
                    ConsoleColors.RESET
            );


            // =================================================
            // NAME
            // =================================================

            System.out.print(
            "Enter Full Name: "
            );

            String name =
            scanner.nextLine().trim();


            if (name.equalsIgnoreCase("B")) {
                return;
            }


            // =================================================
            // AADHAAR
            // =================================================

            System.out.print(
            "Enter Aadhaar Number: "
            );

            String aadhaar =
            scanner.nextLine().trim();


            if (aadhaar.equalsIgnoreCase("B")) {
                return;
            }


            // =================================================
            // AADHAAR FORMAT
            // =================================================

            if (aadhaar.length() != 12
            || !aadhaar.matches("\\d+")) {

                System.out.println(
                ConsoleColors.RED +
                "[!] Invalid Aadhaar format. Must be 12 digits." +
                ConsoleColors.RESET
                );

                continue;
            }


            // =================================================
            // DUPLICATE AADHAAR
            // =================================================

            if (service.isAadhaarRegistered(aadhaar)) {

                System.out.println(
                ConsoleColors.RED +
                "[!] This Aadhaar Number is already registered!" +
                ConsoleColors.RESET
                );

                System.out.println(
                "Please enter a different Aadhaar Number."
                );

                continue;
            }


            // =================================================
            // CHECK REGISTRATION LOCK
            // =================================================

            if (service.isRegistrationLocked(aadhaar)) {

                long remaining =
                service.getRegistrationLockTime(
                aadhaar
                );

                long seconds =
                (remaining + 999) / 1000;


                System.out.println(
                ConsoleColors.RED +
                "\n[SECURITY ALERT] Registration session is locked." +
                ConsoleColors.RESET
                );

                System.out.println(
                "This Aadhaar registration is temporarily locked."
                );

                System.out.println(
                "Please try again after approximately "
                + seconds
                + " seconds."
                );

                System.out.println(
                "\nPress ENTER to return to Main Menu..."
                );

                scanner.nextLine();

                return;
            }


            // =================================================
            // MOBILE NUMBER
            // =================================================

            System.out.print(
            "Enter Mobile Number: "
            );

            String mobile =
            scanner.nextLine().trim();


            if (mobile.equalsIgnoreCase("B")) {
                return;
            }


            if (!mobile.matches("[6-9][0-9]{9}")) {

                System.out.println(
                ConsoleColors.RED +
                "Enter valid mobile number." +
                ConsoleColors.RESET
                );

                continue;
            }

// =================================================
            // FIRST OTP
            // =================================================

            int otp =
            service.generateOTP();


            System.out.println(
            ConsoleColors.YELLOW +
            "\n[SMS GATEWAY] Verification OTP sent to "
            + mobile
            + ": "
            + otp +
            ConsoleColors.RESET
            );


            int wrongAttempts = 0;

            final int MAX_ATTEMPTS = 3;


            // =================================================
            // OTP LOOP
            // =================================================

            while (true) {

                System.out.print(
                "\nEnter OTP: "
                );

                String enteredOtp =
                scanner.nextLine().trim();


                int userOtp;


                try {

                    userOtp =
                    Integer.parseInt(enteredOtp);

                } catch (NumberFormatException e) {

                    wrongAttempts++;

                    System.out.println(
                    ConsoleColors.RED +
                    "\n[ERROR] OTP must contain only numbers!" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    "Wrong Attempts: "
                    + wrongAttempts
                    + "/"
                    + MAX_ATTEMPTS
                    );


                    // -----------------------------------------
                    // 3 WRONG ATTEMPTS
                    // -----------------------------------------

                    if (wrongAttempts >= MAX_ATTEMPTS) {

                        service.lockRegistration(
                        aadhaar,
                        120000
                        );


                        System.out.println(
                        ConsoleColors.RED +
                        "\n==========================================" +
                        ConsoleColors.RESET
                        );

                        System.out.println(
                        ConsoleColors.BOLD +
                        "      REGISTRATION SESSION LOCKED" +
                        ConsoleColors.RESET
                        );

                        System.out.println(
                        ConsoleColors.RED +
                        "==========================================" +
                        ConsoleColors.RESET
                        );

                        System.out.println(
                        "You entered the wrong OTP 3 times."
                        );

                        System.out.println(
                        "This Aadhaar registration is locked for 2 minutes."
                        );

                        System.out.println(
                        "Other users can continue registering."
                        );

                        return;
                    }


                    // -----------------------------------------
                    // RESEND / BACK
                    // -----------------------------------------

                    System.out.println(
                    "\nWhat would you like to do?"
                    );

                    System.out.println(
                    "1. Resend OTP"
                    );

                    System.out.println(
                    "2. Back"
                    );

                    System.out.print(
                    "Select option: "
                    );


                    String choice =
                    scanner.nextLine().trim();


                    if (choice.equals("1")) {

                        otp =
                        service.generateOTP();


                        System.out.println(
                        ConsoleColors.YELLOW +
                        "\n[SMS GATEWAY] New OTP sent to "
                        + mobile
                        + ": "
                        + otp +
                        ConsoleColors.RESET
                        );

                        continue;

                    } else {

                        System.out.println(
                        "\nRegistration cancelled."
                        );

                        return;
                    }
                }


                // =================================================
                // CORRECT OTP
                // =================================================

                if (userOtp == otp) {

                    System.out.println(
                    ConsoleColors.GREEN +
                    "\n[OTP VERIFIED SUCCESSFULLY]" +
                    ConsoleColors.RESET
                    );


                    // ---------------------------------------------
                    // REGISTER VOTER
                    // ---------------------------------------------

                    Voter newVoter =
                    new Voter(
                    aadhaar,
                    name,
                    mobile
                    );


                    service.registerVoter(
                    newVoter
                    );


                    System.out.println(
                    ConsoleColors.GREEN +
                    "\n==========================================" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    ConsoleColors.BOLD +
                    "       REGISTRATION SUCCESSFUL!" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    ConsoleColors.GREEN +
                    "==========================================" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    "Name       : " + name
                    );

                    System.out.println(
                    "Voter ID   : " + aadhaar
                    );

                    System.out.println(
                    "Mobile No  : " + mobile
                    );


                    System.out.println(
                    "\nPress ENTER to return to Main Menu..."
                    );

                    scanner.nextLine();

                    return;
                }


                // =================================================
                // WRONG OTP
                // =================================================

                wrongAttempts++;


                System.out.println(
                ConsoleColors.RED +
                "\n[ERROR] Invalid OTP!" +
                ConsoleColors.RESET
                );

                System.out.println(
                "Wrong Attempts: "
                + wrongAttempts
                + "/"
                + MAX_ATTEMPTS
                );


                // =================================================
                // 3 WRONG ATTEMPTS
                // =================================================

                if (wrongAttempts >= MAX_ATTEMPTS) {

                    service.lockRegistration(
                    aadhaar,
                    120000
                    );


                    System.out.println(
                    ConsoleColors.RED +
                    "\n==========================================" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    ConsoleColors.BOLD +
                    "      REGISTRATION SESSION LOCKED" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    ConsoleColors.RED +
                    "==========================================" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    "You entered the wrong OTP 3 times."
                    );

                    System.out.println(
                    "This Aadhaar registration is locked for 2 minutes."
                    );

                    System.out.println(
                    "Other users can continue registering."
                    );

                    return;
                }


                // =================================================
                // RESEND / BACK
                // =================================================

                System.out.println(
                "\nWhat would you like to do?"
                );

                System.out.println(
                "1. Resend OTP"
                );

                System.out.println(
                "2. Back"
                );

                System.out.print(
                "Select option: "
                );


                String choice =
                scanner.nextLine().trim();


                // =================================================
                // RESEND
                // =================================================

                if (choice.equals("1")) {

                    otp =
                    service.generateOTP();


                    System.out.println(
                    ConsoleColors.YELLOW +
                    "\n[SMS GATEWAY] New OTP sent to "
                    + mobile
                    + ": "
                    + otp +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    "Please enter the new OTP."
                    );

                    continue;
                }


                // =================================================
                // BACK
                // =================================================

            else if (choice.equals("2")
                || choice.equalsIgnoreCase("B")) {

                    System.out.println(
                    "\nRegistration cancelled."
                    );

                    return;
                }


                // =================================================
                // INVALID OPTION
                // =================================================

            else {

                    System.out.println(
                    ConsoleColors.RED +
                    "\n[ERROR] Invalid option." +
                    ConsoleColors.RESET
                    );

                    return;
                }
            }
        }
    }


    // ========================================================
    // VOTER PORTAL
    // ========================================================
    private static void voterPortal(
    Scanner scanner,
    ElectionService service) {

        while (true) {

            System.out.println(
            ConsoleColors.CYAN +
            "\n----------------------------------" +
            ConsoleColors.RESET
            );

            System.out.println(
            ConsoleColors.BOLD +
            "            VOTER LOGIN" +
            ConsoleColors.RESET
            );

            System.out.println(
            ConsoleColors.CYAN +
            "----------------------------------" +
            ConsoleColors.RESET
            );


            System.out.println(
            "Enter Aadhaar / Voter ID (or 'B' to Go Back)"
            );


            System.out.print(
            "Input: "
            );


            String input =
            scanner.nextLine().trim();


            if (input.equalsIgnoreCase("B")) {
                return;
            }


            // =================================================
            // FIND VOTER
            // =================================================

            Voter voter =
            service.authenticateVoter(input);


            if (voter == null) {

                System.out.println(
                ConsoleColors.RED +
                "\n[!] ID not found." +
                ConsoleColors.RESET
                );

                System.out.println(
                "Use Option 1 to Register or Option 3 to Recover Lost ID."
                );

                continue;
            }


            // =================================================
            // CHECK VOTER LOCK
            // =================================================

            if (service.isVoterLocked(
            voter.getUserId())) {

                long remaining =
                service.getRemainingLockTime(
                voter.getUserId()
                );

                long seconds =
                (remaining + 999) / 1000;


                System.out.println(
                ConsoleColors.RED +
                "\n[SECURITY ALERT] Your voting session is locked." +
                ConsoleColors.RESET
                );

                System.out.println(
                "Please try again after approximately "
                + seconds
                + " seconds."
                );

                System.out.println(
                "\nPress ENTER to return to Main Menu..."
                );

                scanner.nextLine();

                return;
            }


            // =================================================
            // DASHBOARD
            // =================================================

            voter.displayDashboard();


            if (voter.hasVoted()) {

                System.out.println(
                "Press ENTER to return to Main Menu..."
                );

                scanner.nextLine();

                return;
            }


            // =================================================
            // CANDIDATE SELECTION
            // =================================================

            while (true) {

                System.out.println(
                "\n--- Available Candidates ---"
                );


                // ------------------------------------------------
                // NORMAL CANDIDATES
                // ------------------------------------------------

                for (Candidate candidate :
                service.getCandidates()) {

                    if (candidate.getCandidateId()
                    .equalsIgnoreCase("NOTA")) {

                        continue;
                    }


                    System.out.printf(
                    "[%s] %s (%s)%n    Bio: %s%n",
                    candidate.getCandidateId(),
                    candidate.getName(),
                    candidate.getParty(),
                    candidate.getProfile().getBio()
                    );
                }


                // ------------------------------------------------
                // NOTA
                // ------------------------------------------------

                System.out.println(
                "\n--- Other Option ---"
                );


                for (Candidate candidate :
                service.getCandidates()) {

                    if (candidate.getCandidateId()
                    .equalsIgnoreCase("NOTA")) {

                        System.out.printf(
                        "[%s] %s (%s)%n    Bio: %s%n",
                        candidate.getCandidateId(),
                        candidate.getName(),
                        candidate.getParty(),
                        candidate.getProfile().getBio()
                        );
                    }
                }


                System.out.println(
                "\nEnter Candidate ID to Vote (or 'B' to Go Back)"
                );


                System.out.print(
                "Choice: "
                );


                String candidateChoice =
                scanner.nextLine().trim();


                if (candidateChoice.equalsIgnoreCase("B")) {
                    return;
                }


                // =================================================
                // CAST VOTE
                // =================================================

                boolean success =
                service.castVote(
                voter,
                candidateChoice,
                scanner
                );


                if (success) {
                    return;
                }


                // If voter was locked, return to main menu
                if (service.isVoterLocked(
                voter.getUserId())) {

                    return;
                }
            }
        }
    }


    // ========================================================
    // LOST ID / AADHAAR RECOVERY
    // ========================================================
    private static void recoverIDPortal(
    Scanner scanner,
    ElectionService service) {

        while (true) {

            System.out.println(
            ConsoleColors.CYAN +
            "\n----------------------------------" +
            ConsoleColors.RESET
            );

            System.out.println(
            ConsoleColors.BOLD +
            "      LOST ID / AADHAAR RECOVERY" +
            ConsoleColors.RESET
            );

            System.out.println(
            ConsoleColors.CYAN +
            "----------------------------------" +
            ConsoleColors.RESET
            );


            System.out.println(
            "Enter registered 10-digit Mobile Number (or 'B' to Go Back)"
            );


            System.out.print(
            "Mobile: "
            );


            String mobileInput =
            scanner.nextLine().trim();


            if (mobileInput.equalsIgnoreCase("B")) {
                return;
            }


            // =================================================
            // FIND VOTER
            // =================================================

            Voter voter =
            service.findVoterByMobile(
            mobileInput
            );


            if (voter == null) {

                System.out.println(
                ConsoleColors.RED +
                "\n[!] No voter found for mobile number: "
                + mobileInput +
                ConsoleColors.RESET
                );

                continue;
            }


            // =================================================
            // GENERATE OTP
            // =================================================

            int otp =
            service.generateOTP();


            System.out.println(
            ConsoleColors.YELLOW +
            "\n[SMS GATEWAY] OTP sent to "
            + mobileInput
            + ": "
            + otp +
            ConsoleColors.RESET
            );


            System.out.print(
            "Enter OTP to reveal Voter ID (or 'B' to Go Back): "
            );


            String otpInput =
            scanner.nextLine().trim();


            if (otpInput.equalsIgnoreCase("B")) {
                return;
            }


            try {

                if (Integer.parseInt(otpInput) == otp) {

                    System.out.println(
                    ConsoleColors.GREEN +
                    "\n==========================================" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    ConsoleColors.BOLD +
                    "     VERIFICATION SUCCESSFUL!" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    ConsoleColors.GREEN +
                    "==========================================" +
                    ConsoleColors.RESET
                    );

                    System.out.println(
                    "Voter Name : "
                    + voter.getName()
                    );

                    System.out.println(
                    "Aadhaar ID : "
                    + voter.getUserId()
                    );


                    System.out.println(
                    "\nPress ENTER to return to Main Menu..."
                    );

                    scanner.nextLine();

                    return;

                } else {

                    System.out.println(
                    ConsoleColors.RED +
                    "\n[!] Incorrect OTP!" +
                    ConsoleColors.RESET
                    );
                }

            } catch (NumberFormatException e) {

                System.out.println(
                ConsoleColors.RED +
                "\n[!] Invalid OTP format." +
                ConsoleColors.RESET
                );
            }
        }
    }
}
