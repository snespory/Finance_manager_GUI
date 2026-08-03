package cz.cuni.mff.nesporys.GUIFinanceManager;

import cz.cuni.mff.nesporys.dataClasses.CommandData;
import cz.cuni.mff.nesporys.dataClasses.Operation;
import cz.cuni.mff.nesporys.dataClasses.Record;
import cz.cuni.mff.nesporys.financeManager.FinanceManager;

import java.lang.reflect.Field;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Wrapper class for accessing and manipulating the FinanceManager instance.
 * Provides static methods for interacting with finance data, categories, currencies, records, and user information.
 */
public class FMWrapper {

    private FMWrapper() {}

    /**
     * Initializes the FinanceManager instance.
     */
    public static void init() {
        fm = new FinanceManager();
    }

    /** Singleton instance of FinanceManager */
    private static FinanceManager fm;


    /**
     * Returns the singleton FinanceManager instance.
     * @return FinanceManager instance
     */
    public static FinanceManager getVault() {
        return fm;
    }

    /**
     * Uses reflection to access a private field of the FinanceManager instance.
     * Returns the value of the specified field, cast to the desired type.
     *
     * @param fieldName the name of the field to access
     * @param <T> the expected type of the field value
     * @return the value of the field, cast to type T
     * @throws RuntimeException if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(String fieldName) {
        try {
            Field field = fm.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return (T) field.get(fm);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves the exchange rates map from the FinanceManager using reflection.
     * @return Map of currency codes to exchange rates
     */
    public static Map<String, Double> getExchangeRates() {
        return getField("curs");
    }

    /**
     * Returns a list of all currency codes.
     * @return ArrayList of currency codes
     */
    public static ArrayList<String> getCurrencies() {
        return new ArrayList<>(getExchangeRates().keySet());
    }

    /**
     * Retrieves the set of categories from the FinanceManager using reflection.
     * @return ArrayList of category names
     */
    public static ArrayList<String> getCategories() {
        return new ArrayList<>(getField("cats"));
    }

    /**
     * Retrieves the data map of records from the FinanceManager using reflection.
     * @return Map of record IDs to Record objects
     */
    public static Map<Integer, Record> getData() {
        return getField("data");
    }

    /**
     * Resets the FinanceManager instance, clearing all data.
     */
    public static void clear() {
        fm = new FinanceManager();
    }

    /**
     * Adds new categories to the FinanceManager.
     * @param categories List of category names to add
     */
    public static void addCategory(List<String> categories) {
        fm.execute(new CommandData(Operation.ADD_CAT, categories, null));
    }

    /**
     * Adds new currencies to the FinanceManager.
     * @param currency List of currency codes to add
     */
    public static void addCurrency(List<String> currency) {
        fm.execute(new CommandData(Operation.ADD_CURR, currency, null));
    }

    /**
     * Adds a new record to the FinanceManager.
     * @param record Record object to add
     */
    public static void addRecord(Record record) {
        List<String> args = List.of(
                "name=" + record.getName(),
                "amount=" + record.getAmount(),
                "date=" + record.getDate(),
                "cur=" + record.getCurrency(),
                "cat=" + record.getCategory()
        );
        fm.execute(new CommandData(Operation.ADD_REC, args, null));
    }

    /**
     * Removes a record by its ID.
     * @param id Record ID to remove
     */
    public static void removeRecord(int id) {
        fm.removeRecord(id);
    }

    /**
     * Edits an existing record.
     * @param id Record ID to edit
     * @param record New Record data
     */
    public static void editRecord(int id, Record record) {
        fm.editRecord(id, record);
    }

    /**
     * Retrieves the username associated with the current FinanceManager data file.
     * @return Username string
     */
    public static String getUsername() {
        String path = getField("dataFilePath");
        String filename = Paths.get(path).getFileName().toString();
        return filename.split("\\.")[0];
    }

    /**
     * Gets the current savings goal.
     * @return Savings goal value
     */
    public static double getSavingsGoal() {
        return fm.getSavingsGoal();
    }

    /**
     * Sets a new savings goal.
     * @param goal New savings goal value
     */
    public static void setSavingsGoal(Double goal) {
        fm.execute(new CommandData(Operation.SET_GOAL, List.of(goal.toString()), null));
    }

    /**
     * Gets the current balance.
     * @return Current balance value
     */
    public static double getCurrentBalance() {
        return fm.getCurrentBalance();
    }

    /**
     * Exports filtered records to a file.
     * @param filename Output file name
     * @param selectedCategories List of categories to filter
     * @param from Start date (inclusive), format as string
     * @param to End date (inclusive), format as string
     */
    public static void export(String filename, List<String> selectedCategories, String from, String to) {
        CommandData cd = new CommandData(Operation.EXPORT, List.of(filename), new ArrayList<>());
        if (!selectedCategories.isEmpty())
            cd.subCommands.add(new CommandData(Operation.FILTER_CAT, selectedCategories, null));
        if (from != null || to != null) {
            CommandData filterDate = new CommandData(Operation.FILTER_DATE, new ArrayList<>(), null);
            if (from != null) filterDate.commandArgs.add(from);
            if (to != null) filterDate.commandArgs.add(to);
            cd.subCommands.add(filterDate);
        }
        fm.execute(cd);
    }

    /**
     * Filters records by categories and date range.
     * @param categories List of categories to filter (nullable)
     * @param from Start date (inclusive), format as string (nullable)
     * @param to End date (inclusive), format as string (nullable)
     * @return ArrayList of filtered record IDs
     */
    public static ArrayList<Integer> filterRecords(List<String> categories, String from, String to) {
        CommandData cd = new CommandData(Operation.PASS, null, new ArrayList<>());
        if (categories != null && !categories.isEmpty())
            cd.subCommands.add(new CommandData(Operation.FILTER_CAT, categories, null));
        if (from != null || to != null) {
            CommandData filterDate = new CommandData(Operation.FILTER_DATE, new ArrayList<>(), null);
            if (from != null) filterDate.commandArgs.add(from);
            if (to != null) filterDate.commandArgs.add(to);
            cd.subCommands.add(filterDate);
        }
        return fm.filterData(cd);
    }

}
