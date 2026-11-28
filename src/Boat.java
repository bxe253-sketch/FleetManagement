import java.io.Serializable;

/**
 * One boat owned by the Coconut Grove Sailing Club.
 * <p>
 * A boat knows what it is (type, name, year of manufacture, make/model and
 * length), what it cost to buy, and how much has been spent maintaining it.
 * It also enforces the Commodore's policy: the club may not spend more on a
 * boat than it cost to buy the boat.
 * <p>
 * Boats are {@link Serializable} so that the whole fleet can be saved to, and
 * loaded from, an object file.
 *
 * @author Cesur Ertekin
 * @version 1.0
 */
public class Boat implements Serializable {

    /**
     * The types of boat that the club owns.
     */
    public enum BoatType {
        /** A boat driven by sails. */
        SAILING,
        /** A coach boat driven by an engine. */
        POWER
    } // End of the BoatType enum

    /** Version of the serialized form of a boat. */
    private static final long serialVersionUID = 1L;

    /** The separator between the fields of a line of CSV data. */
    private static final String CSV_SEPARATOR = ",";
    /** The number of fields in a line of CSV data. */
    private static final int CSV_FIELD_COUNT = 6;
    /** The position of the boat type in a line of CSV data. */
    private static final int TYPE_FIELD = 0;
    /** The position of the boat name in a line of CSV data. */
    private static final int NAME_FIELD = 1;
    /** The position of the year of manufacture in a line of CSV data. */
    private static final int YEAR_FIELD = 2;
    /** The position of the make/model in a line of CSV data. */
    private static final int MAKE_MODEL_FIELD = 3;
    /** The position of the length in a line of CSV data. */
    private static final int LENGTH_FIELD = 4;
    /** The position of the purchase price in a line of CSV data. */
    private static final int PRICE_FIELD = 5;

    /** The expenses of a boat that has just been bought. */
    private static final double NO_EXPENSES = 0.0;
    /**
     * Half a cent, allowed for when comparing amounts of money so that
     * floating point rounding cannot refuse an expense that fits exactly.
     */
    private static final double MONEY_TOLERANCE = 0.005;

    /** The layout of the descriptive part of a line of the fleet report. */
    private static final String DESCRIPTION_FORMAT
            = "%-7s %-20s %4d %-10s %3d'";
    /** The width, in characters, of the descriptive part of a report line. */
    public static final int DESCRIPTION_WIDTH = 49;
    /** The layout of the costs part of a line of the fleet report. */
    public static final String COSTS_FORMAT = " : Paid $ %8.2f : Spent $ %8.2f";

    /** Whether this is a sailing boat or a power boat. */
    private BoatType type;
    /** The name of the boat. */
    private String name;
    /** The year the boat was built - a short holds any year. */
    private short yearOfManufacture;
    /** The make/model of the boat. */
    private String makeModel;
    /** The length in feet - a byte holds any length up to 100'. */
    private byte lengthInFeet;
    /** What the club paid for the boat, in dollars. */
    private double purchasePrice;
    /** What the club has spent maintaining the boat, in dollars. */
    private double expenses;

    /**
     * Creates a newly bought boat, which has no maintenance expenses yet.
     *
     * @param type              whether the boat is a sailing or a power boat
     * @param name              the name of the boat
     * @param yearOfManufacture the year the boat was built
     * @param makeModel         the make/model of the boat
     * @param lengthInFeet      the length of the boat in feet, up to 100
     * @param purchasePrice     what the boat cost to buy, in dollars
     */
    public Boat(BoatType type, String name, short yearOfManufacture,
            String makeModel, byte lengthInFeet, double purchasePrice) {

        this.type = type;
        this.name = name;
        this.yearOfManufacture = yearOfManufacture;
        this.makeModel = makeModel;
        this.lengthInFeet = lengthInFeet;
        this.purchasePrice = purchasePrice;
        expenses = NO_EXPENSES;
    } // End of the Boat constructor

    /**
     * Creates a boat from one line of CSV data, in the form
     * {@code type,name,year,make/model,length,price}, for example
     * {@code SAILING,Finesse,1974,Tartan,34,9200.50}.
     *
     * @param csvData one line of CSV data describing a boat
     * @return the boat described by the CSV data
     * @throws IllegalArgumentException if the data does not have six fields,
     *                                  or a field does not hold a legal value
     */
    public static Boat parseCsv(String csvData) {

        String[] fields;

        fields = csvData.split(CSV_SEPARATOR);
        if (fields.length != CSV_FIELD_COUNT) {
            throw new IllegalArgumentException("expected " + CSV_FIELD_COUNT
                    + " comma separated values but found " + fields.length);
        }

        // The enum values are upper case, so the type is accepted in any case
        return new Boat(
                BoatType.valueOf(fields[TYPE_FIELD].trim().toUpperCase()),
                fields[NAME_FIELD].trim(),
                Short.parseShort(fields[YEAR_FIELD].trim()),
                fields[MAKE_MODEL_FIELD].trim(),
                Byte.parseByte(fields[LENGTH_FIELD].trim()),
                Double.parseDouble(fields[PRICE_FIELD].trim()));
    } // End of the parseCsv method

    /**
     * Gets the name of the boat.
     *
     * @return the name of the boat
     */
    public String getName() {

        return name;
    } // End of the getName method

    /**
     * Gets what the club paid for the boat.
     *
     * @return the purchase price, in dollars
     */
    public double getPurchasePrice() {

        return purchasePrice;
    } // End of the getPurchasePrice method

    /**
     * Gets what the club has spent maintaining the boat.
     *
     * @return the total expenses so far, in dollars
     */
    public double getExpenses() {

        return expenses;
    } // End of the getExpenses method

    /**
     * Works out how much may still be spent on the boat under the
     * Commodore's policy.
     *
     * @return the purchase price less the expenses so far, in dollars
     */
    public double getAmountLeftToSpend() {

        return purchasePrice - expenses;
    } // End of the getAmountLeftToSpend method

    /**
     * Requests permission to spend money on the boat. The Commodore's policy
     * is that the total spent on a boat may not be more than it cost to buy,
     * so the amount is added to the expenses only if it is within that limit.
     *
     * @param amount the amount to spend, in dollars
     * @return true if the expense was permitted and has been recorded, false
     *         if it was refused (the expenses are then unchanged)
     */
    public boolean spend(double amount) {

        boolean permitted;

        permitted = expenses + amount <= purchasePrice + MONEY_TOLERANCE;
        if (permitted) {
            expenses += amount;
        }
        return permitted;
    } // End of the spend method

    /**
     * Describes the boat as one line of the fleet report, with the costs
     * part laid out like {@code : Paid $  5500.00 : Spent $     0.00}.
     *
     * @return the type, name, year, make/model, length, purchase price and
     *         expenses of the boat, laid out in columns
     */
    @Override
    public String toString() {

        return String.format(DESCRIPTION_FORMAT + COSTS_FORMAT, type, name,
                yearOfManufacture, makeModel, lengthInFeet, purchasePrice,
                expenses);
    } // End of the toString method
} // End of the Boat class
