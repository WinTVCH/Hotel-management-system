package hotel.ui;

import hotel.errors.ValidationException;
import hotel.finance.CashPayment;
import hotel.finance.Invoice;
import hotel.finance.InvoiceLine;
import hotel.finance.Payment;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class BillingScreen extends Screen {
    private TableView<Invoice> invoiceTable = new TableView<>();
    private TableView<InvoiceLine> lineTable = new TableView<>();
    private CheckBox showPaid = new CheckBox("Show paid invoices");
    private Label detailTitle = new Label("Choose an invoice");
    private Label totalLabel = new Label();
    private Label paidLabel = new Label();
    private Label outstandingLabel = new Label();
    private TextField amount = new TextField();
    private TextField reference = new TextField();
    private ToggleGroup method = new ToggleGroup();
    private Label hint = caption("");

    public BillingScreen(ScreenManager app){
        super(app);
    }

    @Override
    public String getTitle(){
        return "Billing";
    }

    @Override
    public Node build(){
        this.invoiceTable.getColumns().add(column("Invoice", Invoice::getNumber, 80));
        this.invoiceTable.getColumns().add(column("Guest Name", i -> i.getStay().getBooking().getDisplayName(), 150));
        this.invoiceTable.getColumns().add(column("Room",i -> i.getStay().getBooking().getRoomNumbers(),70));
        this.invoiceTable.getColumns().add(column("Outstanding",i -> money(i.outstanding()), 90));
        this.invoiceTable.setPrefHeight(440);
        this.invoiceTable.setPlaceholder(new Label("No open invoices"));
        this.invoiceTable.getSelectionModel().selectedItemProperty().addListener((obs, old, invoice) -> showInvoice(invoice));
        this.showPaid.setOnAction(e -> loadInvoices());
        final VBox list = card("Invoices (largest balance first)", this.invoiceTable, showPaid);

        this.lineTable.getColumns().add(column("Item",InvoiceLine::getItem, 230));
        this.lineTable.getColumns().add(column("Qty", InvoiceLine::getQuantity,50));
        this.lineTable.getColumns().add(column("Price", l -> money(l.getUnitPrice()),90));
        this.lineTable.getColumns().add(column("Amount", l -> money(l.getAmount()), 90));
        this.lineTable.setPrefHeight(200);
        this.detailTitle.setStyle("-fx-font-weight: bold;");
        this.outstandingLabel.setStyle("-fx-font-weight: bold;");
        final GridPane totals = form();
        addRow(totals, 0, "Total:", this.totalLabel);
        addRow(totals, 1, "Paid:",paidLabel);
        addRow(totals, 2, "Outstanding (THB):", this.outstandingLabel);
        final VBox detail = card("Invoice Detail",detailTitle,this.lineTable, totals);

        final HBox methods = row();
        for (String name : new String[] {"Cash", "Transfer", "Card"}){
            final RadioButton button = new RadioButton(name);
            button.setUserData(name);
            button.setToggleGroup(this.method);
            button.setSelected(name.equals("Cash"));
            methods.getChildren().add(button);
        }
        this.method.selectedToggleProperty().addListener((obs, old, value) -> updateHint());
        updateHint();
        this.amount.setPrefWidth(120);
        final Button record = new Button("Record Payment");
        record.setDefaultButton(true);
        record.setOnAction(e -> recordPayment());
        VBox payment = card("Take Payment",methods,this.hint, row(new Label("Amount:"),this.amount, new Label("Reference:"), this.reference, record));

        final VBox right = new VBox(12,detail, payment);
        final HBox root = new HBox(12, list,right);
        HBox.setHgrow(right, Priority.ALWAYS);
        root.setPadding(new Insets(14));
        loadInvoices();
        return root;
    }

    private void loadInvoices(){
        final Invoice keep = this.invoiceTable.getSelectionModel().getSelectedItem();
        final List<Invoice> invoices;
        if (this.showPaid.isSelected()){
            invoices = this.app.getBilling().invoicesByOutstanding();
        } else {
            invoices = this.app.getBilling().openInvoices();
        }
        this.invoiceTable.getItems().setAll(invoices);
        if (keep != null && this.invoiceTable.getItems().contains(keep)){
            this.invoiceTable.getSelectionModel().select(keep);
        } else {
            this.invoiceTable.getSelectionModel().selectFirst();
        }
        showInvoice(this.invoiceTable.getSelectionModel().getSelectedItem());
    }

    private void showInvoice(Invoice invoice){
        if (invoice == null){
            this.detailTitle.setText("Choose an invoice");
            this.lineTable.getItems().clear();
            this.totalLabel.setText("");
            this.paidLabel.setText("");
            this.outstandingLabel.setText("");
            this.amount.clear();
            return;
        }
        this.detailTitle.setText(invoice.getNumber() + " - " + invoice.getStay().getBooking().getCode() + " - " + invoice.getStay().getBooking().getCheckIn() + " to " + invoice.getStay().getBooking().getCheckOut());
        this.lineTable.getItems().setAll(invoice.getLines());
        this.totalLabel.setText(money(invoice.total()));
        paidLabel.setText(money(invoice.paid()));
        this.outstandingLabel.setText(money(invoice.outstanding()));
        this.amount.setText(String.format("%.2f", invoice.outstanding()));
    }

    private String selectedMethod(){
        final Toggle selectedMethod = this.method.getSelectedToggle();
        if (selectedMethod == null){
            return "Cash";
        }
        return (String) selectedMethod.getUserData();
    }

    private void updateHint(){
        final String name = selectedMethod();
        this.reference.setPromptText(referenceHint(name));
        if (name.equals("Cash")){
            this.hint.setText("Enter the cash received in Reference. Change is shown after recording.");
        } else if (name.equals("Transfer")){
            this.hint.setText("Enter the bank reference from the transfer slip.");
        } else {
            this.hint.setText("Run the card on the terminal, then enter the last 4 digits.");
        }
    }

    private void recordPayment(){
        final Invoice invoice = this.invoiceTable.getSelectionModel().getSelectedItem();
        if (invoice == null){
            app.error("Choose an invoice first.");
            return;
        }
        double value;
        try {
            value = Double.parseDouble(this.amount.getText().replace(",", "").trim());
        } catch (NumberFormatException e){
            app.error("Enter the amount as a number.");
            return;
        }
        try {
            Payment payment = app.getBilling().createPayment(selectedMethod(), value,this.reference.getText());
            app.getBilling().pay(invoice, payment);
            String message = money(value) + " THB paid by " + payment.getMethod().toLowerCase() + " on " + invoice.getNumber() + ".";
            if (payment instanceof CashPayment){
                message += "\nChange: " + money(((CashPayment) payment).change()) + " THB";
            }
            if (invoice.isPaid()){
                message += "\nThe invoice is now paid in full.";
            } else {
                message += "\nStill outstanding: " + money(invoice.outstanding()) + " THB";
            }
            app.info("Payment recorded successfully",message);
            this.reference.clear();
            loadInvoices();
        } catch (ValidationException e){
            app.error(e.getMessage());
        }
    }

}
