package cz.cuni.mff.nesporys.GUIFinanceManager;

import cz.cuni.mff.nesporys.constants.Constants;
import cz.cuni.mff.nesporys.dataClasses.Record;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.controlsfx.control.CheckComboBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Controller class for the main vault UI.
 * Handles record management, category/currency addition, filtering, exporting, and savings goal logic.
 */
public class Vault {
    /**
     * List of record IDs currently displayed
     */
    private final ArrayList<Integer> ids = new ArrayList<>();
    @FXML
    private TableView<Record> recordsTable, overviewTable;
    @FXML
    private TableColumn<Record, String> nameColumn, overviewNameColumn, categoryColumn, overviewCategoryColumn, currencyColumn, overviewCurrencyColumn;
    @FXML
    private TableColumn<Record, LocalDate> dateColumn, overviewDateColumn;
    @FXML
    private TableColumn<Record, Double> amountColumn, overviewAmountColumn;
    @FXML
    private DatePicker dateFromField, dateToField;
    @FXML
    private CheckComboBox<String> categoryField;
    @FXML
    private Label usernameLabel, balanceLabel, savingsGoalLabel, totalSpent, totalAcquired, totalThisMonth;
    @FXML
    private TabPane tabPane;
    @FXML
    private Tab recordsTab;
    @FXML
    private ListView<String> currenciesList, categoriesList;

    /**
     * Initializes the vault UI, sets up tables, loads user and record data, and populates category/currency lists.
     */
    @FXML
    public void initialize() {
        usernameLabel.setText("Username: " + FMWrapper.getUsername());
        updateGoalAndAmount();
        updateMonthlyReport();

        setupTable(nameColumn, categoryColumn, dateColumn, amountColumn, currencyColumn);
        setupTable(overviewNameColumn, overviewCategoryColumn, overviewDateColumn, overviewAmountColumn, overviewCurrencyColumn);

        updateIds();

        categoryField.getItems().addAll(FMWrapper.getCategories());
        currenciesList.getItems().addAll(FMWrapper.getCurrencies());
        categoriesList.getItems().addAll(FMWrapper.getCategories());
    }

    /**
     * Sets up cell value factories for a table's columns.
     *
     * @param nameCol Name column
     * @param catCol  Category column
     * @param dateCol Date column
     * @param amtCol  Amount column
     * @param currCol Currency column
     */
    private void setupTable(TableColumn<Record, String> nameCol, TableColumn<Record, String> catCol,
                            TableColumn<Record, LocalDate> dateCol, TableColumn<Record, Double> amtCol, TableColumn<Record, String> currCol) {
        nameCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getName()));
        catCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getCategory()));
        dateCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getDate()));
        amtCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getAmount()));
        currCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getCurrency()));
    }

    /**
     * Updates the list of displayed record IDs and the records table.
     * Clears the current IDs and table items, then repopulates them with valid records from the data source.
     * Only records for which {@code isValid()} returns true are included.
     */
    private void updateIds() {
        ids.clear();
        recordsTable.getItems().clear();
        Map<Integer, Record> data = FMWrapper.getData();
        data.forEach((key, record) -> {
            if (record.isValid()) {
                ids.add(key);
                recordsTable.getItems().add(record);
            }
        });
    }

    /**
     * Shows a dialog for creating or editing a record.
     *
     * @param title    Dialog title
     * @param edit     True if editing, false if creating
     * @param name     Initial name value
     * @param category Initial category value
     * @param date     Initial date value
     * @param amount   Initial amount value
     * @param currency Initial currency value
     * @return Record object if confirmed, null otherwise
     */
    private Record popupRecordEdit(String title, boolean edit, String name, String category, LocalDate date, Double amount, String currency) {
        Dialog<Record> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText("Enter data:");
        TextField nameField = new TextField(name);
        ComboBox<String> categoryField = new ComboBox<>();
        categoryField.getItems().addAll(FMWrapper.getCategories());
        categoryField.setValue(edit ? category : Constants.DEFAULT_CATEGORY);
        DatePicker datePicker = new DatePicker(edit ? date : LocalDate.now());
        TextField amountField = new TextField(edit && amount != null ? amount.toString() : "");
        ComboBox<String> currencyField = new ComboBox<>();
        currencyField.getItems().addAll(FMWrapper.getCurrencies());
        currencyField.setValue(edit ? currency : Constants.DEFAULT_CURRENCY);
        // TODO: labels
        dialog.getDialogPane().setContent(new VBox(
                new HBox(new Label("Name:"), nameField),
                new HBox(new Label("Category:"), categoryField),
                new HBox(new Label("Date:"), datePicker),
                new HBox(new Label("Amount:"), amountField),
                new HBox(new Label("Currency:"), currencyField)));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> btn == ButtonType.OK ? createRecord(nameField, categoryField, datePicker, amountField, currencyField) : null);
        return dialog.showAndWait().orElse(null);
    }

    /**
     * Creates a Record object from dialog input fields.
     *
     * @param nameField     Name field
     * @param categoryField Category field
     * @param datePicker    Date picker
     * @param amountField   Amount field
     * @param currencyField Currency field
     * @return Record object if valid, null otherwise
     */
    private Record createRecord(TextField nameField, ComboBox<String> categoryField, DatePicker datePicker, TextField amountField, ComboBox<String> currencyField) {
        try {
            if (nameField.getText() == null || amountField.getText() == null ||nameField.getText().trim().isEmpty() || amountField.getText().trim().isEmpty())
                throw new Exception("Name and amount cannot be empty");
            double newAmount = Double.parseDouble(amountField.getText().trim());
            if (newAmount <= 0) throw new NumberFormatException();
            return new Record(nameField.getText(), categoryField.getValue(), datePicker.getValue(), newAmount, currencyField.getValue());
        } catch (NumberFormatException e) {
            showAlert("Invalid amount");
        } catch (Exception e) {
            showAlert(e.getMessage());
        }
        return null;
    }

    /**
     * Shows an error alert dialog with the given message.
     *
     * @param msg Error message to display
     */
    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(msg);
        alert.showAndWait();
    }

    /**
     * Handles adding a new record via dialog.
     */
    @FXML
    void addRecord() {
        Record record = popupRecordEdit("Create Record", false, null, null, null, null, null);
        if (record != null) {
            FMWrapper.addRecord(record);
            updateIds();
            updateGoalAndAmount();
            updateMonthlyReport();
        }
    }

    /**
     * Handles editing the selected record via dialog.
     */
    @FXML
    void editRecord() {
        if (!tabPane.getSelectionModel().getSelectedItem().equals(recordsTab)) return;
        int index = recordsTable.getSelectionModel().getSelectedIndex();
        if (index == -1) return;
        Record selectedRecord = recordsTable.getSelectionModel().getSelectedItem();
        int id = ids.get(index);
        Record record = popupRecordEdit("Edit Record", true, selectedRecord.getName(), selectedRecord.getCategory(),
                selectedRecord.getDate(), selectedRecord.getAmount(), selectedRecord.getCurrency());
        if (record != null) {
            FMWrapper.editRecord(id, record);
            recordsTable.getItems().set(recordsTable.getSelectionModel().getSelectedIndex(), record);
            updateGoalAndAmount();
            updateMonthlyReport();
        }
    }

    /**
     * Handles deleting the selected record.
     */
    @FXML
    void deleteRecord() {
        if (!tabPane.getSelectionModel().getSelectedItem().equals(recordsTab)) return;
        int index = recordsTable.getSelectionModel().getSelectedIndex();
        if (index == -1) return;
        FMWrapper.removeRecord(ids.get(index));
        ids.remove(index);
        recordsTable.getItems().remove(index);
        updateGoalAndAmount();
        updateMonthlyReport();
    }

    /**
     * Handles adding a new currency via dialog.
     */
    @FXML
    void addCurrency() {
        List<String> result = showCurrencyDialog();
        if (result != null) {
            FMWrapper.addCurrency(result);
            currenciesList.getItems().add(result.getFirst());
        }
    }

    /**
     * Shows a dialog for adding a new currency.
     *
     * @return List containing currency name and exchange rate, or null if cancelled/invalid
     */
    private List<String> showCurrencyDialog() {
        Dialog<List<String>> dialog = new Dialog<>();
        dialog.setTitle("Add Currency");
        dialog.setHeaderText("Enter the currency data:");
        TextField currencyNameField = new TextField();
        TextField exchangeRateField = new TextField();
        dialog.getDialogPane().setContent(new VBox(new HBox(new Label("Currency Name:"), currencyNameField),
                new HBox(new Label("Exchange Rate:"), exchangeRateField)));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    double rate = Double.parseDouble(exchangeRateField.getText().trim());
                    if (rate <= 0) throw new NumberFormatException();
                    return List.of(currencyNameField.getText().trim(), exchangeRateField.getText().trim());
                } catch (NumberFormatException e) {
                    showAlert("Invalid exchange rate");
                }
            }
            return null;
        });
        return dialog.showAndWait().orElse(null);
    }

    /**
     * Handles adding new categories via dialog.
     */
    @FXML
    void addCategory() {
        String result = showCategoryDialog();
        if (result != null) {
            List<String> trimmedNames = Arrays.stream(result.split(",")).map(String::trim).toList();
            categoryField.getItems().addAll(trimmedNames);
            FMWrapper.addCategory(trimmedNames);
            categoriesList.getItems().addAll(trimmedNames);
        }
    }

    /**
     * Shows a dialog for adding new categories.
     *
     * @return Comma-separated category names, or null if cancelled
     */
    private String showCategoryDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Add Category");
        dialog.setHeaderText("Enter the category name(s):");
        TextField textField = new TextField();
        textField.setPromptText("Category 1, Category 2, Category 3...");
        dialog.getDialogPane().setContent(new HBox(new Label("Category Name(s):"), textField));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> btn == ButtonType.OK ? textField.getText() : null);
        return dialog.showAndWait().orElse(null);
    }

    /**
     * Handles user logout, clears data and returns to login screen.
     */
    @FXML
    void logout() {
        FMWrapper.clear();
        Main.setScene("/login.fxml");
    }

    /**
     * Handles setting a new savings goal via dialog.
     */
    @FXML
    void setSavingsGoal() {
        Double goal = showGoalDialog();
        if (goal != null) {
            FMWrapper.setSavingsGoal(goal);
            updateGoalAndAmount();
        }
    }

    /**
     * Shows a dialog for setting the savings goal.
     *
     * @return Savings goal value, or null if cancelled/invalid
     */
    private Double showGoalDialog() {
        Dialog<Double> dialog = new Dialog<>();
        dialog.setTitle("Set Savings Goal");
        dialog.setHeaderText("Enter the savings goal:");
        TextField textField = new TextField();
        dialog.getDialogPane().setContent(new HBox(new Label("Savings Goal:"), textField));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    double goal = Double.parseDouble(textField.getText().trim());
                    if (goal <= 0) throw new NumberFormatException();
                    return goal;
                } catch (NumberFormatException e) {
                    showAlert("Invalid savings goal");
                }
            }
            return null;
        });
        return dialog.showAndWait().orElse(null);
    }

    /**
     * Filters records by selected categories and date range.
     * Updates the records table with filtered results.
     */
    @FXML
    void filter() {
        List<String> selectedCategories = categoryField.getCheckModel().getCheckedItems();
        LocalDate fromDate = dateFromField.getValue();
        LocalDate toDate = dateToField.getValue();
        String from = fromDate == null ? null : fromDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String to = toDate == null ? null : toDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        ArrayList<Integer> filteredIds = FMWrapper.filterRecords(selectedCategories, from, to);

        recordsTable.getItems().clear();
        ids.clear();
        Map<Integer, Record> data = FMWrapper.getData();
        for (int id : filteredIds) {
            Record record = data.get(id);
            if (record.isValid()) {
                recordsTable.getItems().add(record);
                ids.add(id);
            }
        }
    }

    /**
     * Exports filtered records to a file.
     */
    @FXML
    void export() {
        String filename = showExportDialog();
        if (filename == null) return;
        List<String> selectedCategories = categoryField.getCheckModel().getCheckedItems();
        String from = formatDate(dateFromField.getValue());
        String to = formatDate(dateToField.getValue());
        FMWrapper.export(filename, selectedCategories, from, to);
    }

    /**
     * Shows a dialog for entering the export filename.
     *
     * @return Filename string, or null if cancelled
     */
    private String showExportDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Export");
        dialog.setHeaderText("Enter the filename:");
        TextField textField = new TextField();
        dialog.getDialogPane().setContent(new HBox(new Label("Filename:"), textField));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> btn == ButtonType.OK ? textField.getText() : null);
        return dialog.showAndWait().orElse(null);
    }

    /**
     * Formats a LocalDate as a string in yyyy-MM-dd format.
     *
     * @param date LocalDate to format
     * @return Formatted date string, or null if date is null
     */
    private String formatDate(LocalDate date) {
        return date == null ? null : date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    /**
     * Updates the savings goal and balance labels.
     */
    private void updateGoalAndAmount() {
        double amount = FMWrapper.getCurrentBalance();
        double goal = FMWrapper.getSavingsGoal();
        savingsGoalLabel.setText(String.format("%.2f", amount) + "/" + String.format("%.2f", goal));
        balanceLabel.setText("Balance: " + String.format("%.2f", amount));
    }

    /**
     * Updates the monthly report overview table and summary labels.
     */
    private void updateMonthlyReport() {
        overviewTable.getItems().clear();
        double total = 0;
        String firstDayOfMonth = LocalDate.now().withDayOfMonth(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        List<Integer> ids = FMWrapper.filterRecords(null, firstDayOfMonth, today);

        Map<Integer, Record> data = FMWrapper.getData();
        double income = 0, expenses = 0;
        Map<String, Double> exchangeRates = FMWrapper.getExchangeRates();

        for (int id : ids) {
            Record record = data.get(id);
            if (!record.isValid()) continue;
            double value = record.getAmount() * exchangeRates.get(record.getCurrency());
            if (record.getCategory().equals(Constants.INCOME_CATEGORY)) income += value;
            else expenses += value;
            overviewTable.getItems().add(record);
        }

        total = income - expenses;
        totalSpent.setText("Total spent: " + String.format("%.2f", expenses));
        totalAcquired.setText("Total income: " + String.format("%.2f", income));
        totalThisMonth.setText("Total: " + String.format("%.2f", total));
    }


}
