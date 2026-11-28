import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * The Fleet Management System of the Coconut Grove Sailing Club, which tracks
 * what each of the club's boats cost to buy and to maintain.
 * <p>
 * On the initializing run the name of a CSV file of boats is given as the
 * command line parameter, and the fleet is loaded from that file. On later
 * runs no parameter is given, and the fleet is loaded from the serialized
 * {@code FleetData.db} file. The user can then print the fleet, add a boat,
 * remove a boat, and request permission to spend money on a boat. On exit
 * the fleet is saved to {@code FleetData.db}.
 *
 * @author Cesur Ertekin
 * @version 1.0
 * @see Boat
 */
public class FleetManagement {

    /** The keyboard, for all of the user's input. */
    private static final Scanner keyboard = new Scanner(System.in);

    /** The name of the file that holds the serialized fleet. */
    private static final String DB_FILE_NAME = "FleetData.db";

    /** The menu option to print the fleet report. */
    private static final String PRINT_OPTION = "P";
    /** The menu option to add a boat. */
    private static final String ADD_OPTION = "A";
    /** The menu option to remove a boat. */
    private static final String REMOVE_OPTION = "R";
    /** The menu option to request permission to spend money on a boat. */
    private static final String EXPENSE_OPTION = "E";
    /** The menu option to exit the program. */
    private static final String EXIT_OPTION = "X";

    /** The layout of a prompt, which lines up the user's answers. */
    private static final String PROMPT_FORMAT = "%-44s: ";
    /** The prompt for a menu option. */
    private static final String MENU_PROMPT
            = "(P)rint, (A)dd, (R)emove, (E)xpense, e(X)it";
    /** The prompt for the CSV data of a boat to add. */
    private static final String ADD_PROMPT
            = "Please enter the new boat CSV data";
    /** The prompt for the name of a boat to remove. */
    private static final String REMOVE_PROMPT
            = "Which boat do you want to remove?";
    /** The prompt for the name of a boat to spend money on. */
    private static final String EXPENSE_BOAT_PROMPT
            = "Which boat do you want to spend on?";
    /** The prompt for the amount to spend on a boat. */
    private static final String EXPENSE_AMOUNT_PROMPT
            = "How much do you want to spend?";

    /** The indentation of each line of the fleet report. */
    private static final String REPORT_INDENT = "    ";
    /** The label of the totals line of the fleet report. */
    private static final String TOTAL_LABEL = "Total";

    /**
     * Runs the Fleet Management System.
     *
     * @param args the name of a CSV file to load the fleet from on the
     *             initializing run, or nothing to load the saved fleet
     */
    public static void main(String[] args) {

        ArrayList<Boat> fleet;

        // A command line parameter means this is the initializing run
        if (args.length > 0) {
            fleet = loadFleetFromCsv(args[0]);
        } else {
            fleet = loadFleetFromDb();
        }

        // Without a fleet there is nothing to manage, the error has been shown
        if (fleet != null) {
            System.out.println("Welcome to the Fleet Management System");
            System.out.println("--------------------------------------");
            System.out.println();
            runMenu(fleet);
            System.out.println();
            System.out.println("Exiting the Fleet Management System");
            saveFleetToDb(fleet);
        }
    } // End of the main method

    /**
     * Offers the menu and does what the user chooses, again and again, until
     * the user chooses to exit.
     *
     * @param fleet the boats that the club owns
     */
    private static void runMenu(ArrayList<Boat> fleet) {

        String option;

        do {
            // Upper case, so options are accepted in upper and lower case
            option = promptForLine(MENU_PROMPT).toUpperCase();
            switch (option) {
                case PRINT_OPTION:
                    printFleet(fleet);
                    break;
                case ADD_OPTION:
                    addBoat(fleet);
                    break;
                case REMOVE_OPTION:
                    removeBoat(fleet);
                    break;
                case EXPENSE_OPTION:
                    requestExpense(fleet);
                    break;
                case EXIT_OPTION:
                    break;
                default:
                    System.out.println("Invalid menu option, try again");
                    break;
            } // End of the switch
        } while (!option.equals(EXIT_OPTION)); // End of the do-while loop
    } // End of the runMenu method

    /**
     * Prompts the user and reads the line that the user types in reply.
     *
     * @param prompt what to ask the user for
     * @return the line the user typed, without leading or trailing spaces
     */
    private static String promptForLine(String prompt) {

        System.out.printf(PROMPT_FORMAT, prompt);
        return keyboard.nextLine().trim();
    } // End of the promptForLine method

    /**
     * Prints the fleet report: one line for each boat, followed by the total
     * paid for the boats and the total spent maintaining them.
     *
     * @param fleet the boats that the club owns
     */
    private static void printFleet(ArrayList<Boat> fleet) {

        double totalPaid = 0.0;
        double totalSpent = 0.0;

        System.out.println();
        System.out.println("Fleet report:");
        for (Boat boat : fleet) {
            System.out.println(REPORT_INDENT + boat);
            totalPaid += boat.getPurchasePrice();
            totalSpent += boat.getExpenses();
        } // End of the for loop

        // The totals are laid out under the costs columns of the boats
        System.out.printf(REPORT_INDENT + "%-" + Boat.DESCRIPTION_WIDTH + "s"
                + Boat.COSTS_FORMAT + "%n", TOTAL_LABEL, totalPaid, totalSpent);
        System.out.println();
    } // End of the printFleet method

    /**
     * Adds a boat to the fleet, from a line of CSV data typed by the user.
     *
     * @param fleet the boats that the club owns
     */
    private static void addBoat(ArrayList<Boat> fleet) {

        String csvData;

        csvData = promptForLine(ADD_PROMPT);
        try {
            fleet.add(Boat.parseCsv(csvData));
        } catch (IllegalArgumentException e) {
            // Mistyped data must not stop the program, the fleet is unchanged
            System.out.println("Invalid boat CSV data, boat not added");
        }
        System.out.println();
    } // End of the addBoat method

    /**
     * Removes the boat that the user names from the fleet, if it is there.
     *
     * @param fleet the boats that the club owns
     */
    private static void removeBoat(ArrayList<Boat> fleet) {

        String boatName;
        Boat boat;

        boatName = promptForLine(REMOVE_PROMPT);
        boat = findBoat(fleet, boatName);
        if (boat == null) {
            System.out.println("Cannot find boat " + boatName);
        } else {
            fleet.remove(boat);
        }
        System.out.println();
    } // End of the removeBoat method

    /**
     * Requests permission to spend an amount of money on the boat that the
     * user names. The boat decides, according to the Commodore's policy.
     *
     * @param fleet the boats that the club owns
     */
    private static void requestExpense(ArrayList<Boat> fleet) {

        String boatName;
        Boat boat;
        double amount;

        boatName = promptForLine(EXPENSE_BOAT_PROMPT);
        boat = findBoat(fleet, boatName);
        if (boat == null) {
            System.out.println("Cannot find boat " + boatName);
        } else {
            amount = Double.parseDouble(promptForLine(EXPENSE_AMOUNT_PROMPT));
            if (boat.spend(amount)) {
                System.out.printf("Expense authorized, $%.2f spent.%n",
                        boat.getExpenses());
            } else {
                System.out.printf(
                        "Expense not permitted, only $%.2f left to spend.%n",
                        boat.getAmountLeftToSpend());
            }
        }
        System.out.println();
    } // End of the requestExpense method

    /**
     * Finds the boat with a given name, without regard for case.
     *
     * @param fleet    the boats that the club owns
     * @param boatName the name of the boat to find
     * @return the boat with that name, or null if the fleet has no such boat
     */
    private static Boat findBoat(ArrayList<Boat> fleet, String boatName) {

        Boat foundBoat = null;
        int index = 0;

        // Stop looking as soon as the boat is found
        while (foundBoat == null && index < fleet.size()) {
            if (fleet.get(index).getName().equalsIgnoreCase(boatName)) {
                foundBoat = fleet.get(index);
            }
            index++;
        } // End of the while loop
        return foundBoat;
    } // End of the findBoat method

    /**
     * Loads the fleet from a CSV text file that has one boat on each line.
     *
     * @param fileName the name of the CSV file
     * @return the boats described in the file, or null if the file could not
     *         be read (an error message has then been shown)
     */
    private static ArrayList<Boat> loadFleetFromCsv(String fileName) {

        ArrayList<Boat> fleet = new ArrayList<>();
        String line;

        // The try-with-resources closes the file, even if reading it fails
        try (BufferedReader csvFile
                = new BufferedReader(new FileReader(fileName))) {
            line = csvFile.readLine();
            while (line != null) {
                // Blank lines, such as one at the end of the file, are skipped
                if (!line.trim().isEmpty()) {
                    fleet.add(Boat.parseCsv(line));
                }
                line = csvFile.readLine();
            } // End of the while loop
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("ERROR: Cannot load the fleet from "
                    + fileName + " - " + e.getMessage());
            fleet = null;
        }
        return fleet;
    } // End of the loadFleetFromCsv method

    /**
     * Loads the fleet from the serialized DB file, reading the whole list of
     * boats as one object.
     *
     * @return the boats saved by the previous run, or null if the file could
     *         not be read (an error message has then been shown)
     */
    @SuppressWarnings("unchecked")
    private static ArrayList<Boat> loadFleetFromDb() {

        ArrayList<Boat> fleet;

        // The try-with-resources closes the file, even if reading it fails
        try (ObjectInputStream dbFile
                = new ObjectInputStream(new FileInputStream(DB_FILE_NAME))) {
            // Only saveFleetToDb writes this file, so the cast is safe
            fleet = (ArrayList<Boat>) dbFile.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("ERROR: Cannot load the fleet from "
                    + DB_FILE_NAME + " - " + e.getMessage());
            System.out.println("For the first run, give the name of a CSV "
                    + "file as the command line parameter");
            fleet = null;
        }
        return fleet;
    } // End of the loadFleetFromDb method

    /**
     * Saves the fleet to the serialized DB file, writing the whole list of
     * boats as one object.
     *
     * @param fleet the boats that the club owns
     */
    private static void saveFleetToDb(ArrayList<Boat> fleet) {

        // The try-with-resources closes the file, even if writing it fails
        try (ObjectOutputStream dbFile
                = new ObjectOutputStream(new FileOutputStream(DB_FILE_NAME))) {
            dbFile.writeObject(fleet);
        } catch (IOException e) {
            System.out.println("ERROR: Cannot save the fleet to "
                    + DB_FILE_NAME + " - " + e.getMessage());
        }
    } // End of the saveFleetToDb method
} // End of the FleetManagement class
