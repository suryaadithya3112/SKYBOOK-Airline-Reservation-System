package com.airline.controller;

import com.airline.model.FareBreakdown;
import com.airline.model.Flight;
import com.airline.model.Gender;
import com.airline.model.Passenger;
import com.airline.model.PaymentMethod;
import com.airline.service.BookingService;
import com.airline.service.CouponService;
import com.airline.service.PaymentService;
import com.airline.util.AlertUtils;
import com.airline.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 3-Step Wizard Controller for Flight Booking, Coupon Application, Simulated Payment, and E-Ticket confirmation.
 */
public class BookingDialogController {

    // Step 1 Header & Details
    @FXML private Label flightNumberBadge;
    @FXML private Label aircraftModelBadge;
    @FXML private Label airlineLabel;
    @FXML private Label routeLabel;
    @FXML private Label departureLabel;
    @FXML private Label unitPriceLabel;

    // Wizard Navigation
    @FXML private TabPane wizardTabPane;
    @FXML private Tab tabStep1;
    @FXML private Tab tabStep2;
    @FXML private Tab tabStep3;

    // Step 1 Controls
    @FXML private Spinner<Integer> passengerCountSpinner;
    @FXML private Label availableSeatsNotice;
    @FXML private DatePicker travelDatePicker;
    @FXML private VBox passengersContainer;
    @FXML private TextField couponCodeField;
    @FXML private Label couponNoticeLabel;
    @FXML private Label subtotalLabel;
    @FXML private Label discountLabel;
    @FXML private Label taxesLabel;
    @FXML private Label totalFareLabel;

    // Step 2 Simulated Payment Controls
    @FXML private TabPane paymentMethodTabs;
    @FXML private TextField upiIdField;
    @FXML private TextField cardHolderField;
    @FXML private TextField cardNumberField;
    @FXML private TextField cardExpiryField;
    @FXML private PasswordField cardCvvField;
    @FXML private ComboBox<String> netBankingCombo;
    @FXML private ComboBox<String> walletCombo;
    @FXML private TextField walletMobileField;
    @FXML private Label paymentAmountDisplayLabel;
    @FXML private Button payButton;
    private boolean isProcessingPayment = false;

    // Step 3 E-Ticket Controls
    @FXML private VBox ticketCard;
    @FXML private Label ticketPnrLabel;
    @FXML private Label ticketFlightNoLabel;
    @FXML private Label ticketAircraftLabel;
    @FXML private Label ticketRouteLabel;
    @FXML private Label ticketTravelDateLabel;
    @FXML private Label ticketTotalPaidLabel;
    @FXML private TextArea ticketPassengersArea;

    private final BookingService bookingService = new BookingService();
    private final CouponService couponService = new CouponService();
    private final PaymentService paymentService = new PaymentService();
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));

    private Flight flight;
    private Stage dialogStage;
    private boolean bookingSuccessful = false;
    private String generatedPNR = null;
    private FareBreakdown currentFareBreakdown;
    private String appliedCouponCode = null;

    private final List<PassengerInputRow> passengerRows = new ArrayList<>();

    @FXML
    public void initialize() {
        if (travelDatePicker != null) {
            travelDatePicker.setValue(LocalDate.now());
            travelDatePicker.setDayCellFactory(picker -> new DateCell() {
                @Override
                public void updateItem(LocalDate date, boolean empty) {
                    super.updateItem(date, empty);
                    setDisable(empty || date.isBefore(LocalDate.now()));
                }
            });
        }

        // Populate Net Banking bank options
        if (netBankingCombo != null) {
            netBankingCombo.setItems(FXCollections.observableArrayList(
                    "State Bank of India (SBI)",
                    "HDFC Bank",
                    "ICICI Bank",
                    "Axis Bank",
                    "Punjab National Bank (PNB)",
                    "Kotak Mahindra Bank"
            ));
            netBankingCombo.getSelectionModel().select(1); // Default HDFC Bank
        }

        // Populate Mobile Wallet options
        if (walletCombo != null) {
            walletCombo.setItems(FXCollections.observableArrayList(
                    "Paytm Wallet",
                    "Amazon Pay",
                    "PhonePe Wallet",
                    "MobiKwik"
            ));
            walletCombo.getSelectionModel().select(0); // Default Paytm
        }

        // Pre-fill valid demo values for seamless customer testing
        if (upiIdField != null) upiIdField.setText("john@upi");
        if (cardHolderField != null) cardHolderField.setText("John Doe");
        if (cardNumberField != null) cardNumberField.setText("4111 1111 1111 1111");
        if (cardExpiryField != null) cardExpiryField.setText("12/28");
        if (cardCvvField != null) cardCvvField.setText("123");
        if (walletMobileField != null) walletMobileField.setText("9876543210");
    }

    public void setFlight(Flight flight) {
        this.flight = flight;

        if (flightNumberBadge != null) flightNumberBadge.setText(flight.getFlightNumber());
        if (aircraftModelBadge != null) aircraftModelBadge.setText(flight.getAircraftModel());
        if (airlineLabel != null) airlineLabel.setText(flight.getAirline());
        if (routeLabel != null) routeLabel.setText(flight.getRoute());
        if (departureLabel != null) departureLabel.setText(flight.getFormattedDeparture());
        if (unitPriceLabel != null) unitPriceLabel.setText(currencyFormatter.format(flight.getPrice()));
        if (availableSeatsNotice != null) availableSeatsNotice.setText("(" + flight.getAvailableSeats() + " seats available)");

        if (flight.getDepartureTime() != null && travelDatePicker != null) {
            travelDatePicker.setValue(flight.getDepartureTime().toLocalDate());
        }

        int maxSeats = Math.min(flight.getAvailableSeats(), 10);
        SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, Math.max(1, maxSeats), 1);
        if (passengerCountSpinner != null) {
            passengerCountSpinner.setValueFactory(valueFactory);
            passengerCountSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    updatePassengerInputs(newVal);
                    recalculateFare();
                }
            });
        }

        updatePassengerInputs(1);
        recalculateFare();
    }

    public void setFlightAndStage(Flight flight, Stage stage) {
        this.dialogStage = stage;
        setFlight(flight);
    }

    private void updatePassengerInputs(int count) {
        if (passengersContainer == null) return;
        passengersContainer.getChildren().clear();
        passengerRows.clear();

        for (int i = 1; i <= count; i++) {
            PassengerInputRow row = new PassengerInputRow(i);
            passengerRows.add(row);
            passengersContainer.getChildren().add(row.getView());
        }
    }

    private void recalculateFare() {
        if (flight == null || flight.getPrice() == null) return;

        int count = passengerCountSpinner != null && passengerCountSpinner.getValue() != null
                ? passengerCountSpinner.getValue()
                : 1;

        int userId = SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getId() : 1;

        try {
            this.currentFareBreakdown = couponService.calculateFareBreakdown(
                    flight.getPrice(),
                    count,
                    appliedCouponCode,
                    userId
            );

            if (subtotalLabel != null) {
                subtotalLabel.setText(currencyFormatter.format(currentFareBreakdown.getSubtotal()));
            }
            if (discountLabel != null) {
                discountLabel.setText("- " + currencyFormatter.format(currentFareBreakdown.getDiscountAmount()));
            }
            if (taxesLabel != null) {
                taxesLabel.setText(currencyFormatter.format(currentFareBreakdown.getTaxAmount()));
            }
            if (totalFareLabel != null) {
                totalFareLabel.setText(currencyFormatter.format(currentFareBreakdown.getFinalAmount()));
            }
            if (paymentAmountDisplayLabel != null) {
                paymentAmountDisplayLabel.setText("Total: " + currencyFormatter.format(currentFareBreakdown.getFinalAmount()));
            }

        } catch (Exception e) {
            // In case coupon failed
            appliedCouponCode = null;
            if (couponNoticeLabel != null) {
                couponNoticeLabel.setText("Coupon error: " + e.getMessage());
                couponNoticeLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 11px;");
            }
            try {
                this.currentFareBreakdown = couponService.calculateFareBreakdown(flight.getPrice(), count, null, userId);
                if (subtotalLabel != null) subtotalLabel.setText(currencyFormatter.format(currentFareBreakdown.getSubtotal()));
                if (discountLabel != null) discountLabel.setText("- ₹0.00");
                if (taxesLabel != null) taxesLabel.setText(currencyFormatter.format(currentFareBreakdown.getTaxAmount()));
                if (totalFareLabel != null) totalFareLabel.setText(currencyFormatter.format(currentFareBreakdown.getFinalAmount()));
                if (paymentAmountDisplayLabel != null) paymentAmountDisplayLabel.setText("Total: " + currencyFormatter.format(currentFareBreakdown.getFinalAmount()));
            } catch (Exception ex) {
                System.err.println("[BookingDialogController] Fallback fare notice: " + ex.getMessage());
            }
        }
    }

    @FXML
    public void handleApplyCoupon() {
        String code = couponCodeField != null ? couponCodeField.getText() : null;
        if (code == null || code.trim().isEmpty()) {
            AlertUtils.showError("Coupon Error", "Please enter a coupon code (e.g. WELCOME10, FLY500).");
            return;
        }

        int userId = SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getId() : 1;
        int count = passengerCountSpinner != null ? passengerCountSpinner.getValue() : 1;

        try {
            FareBreakdown breakdown = couponService.calculateFareBreakdown(flight.getPrice(), count, code.trim(), userId);
            this.appliedCouponCode = code.trim().toUpperCase();
            this.currentFareBreakdown = breakdown;

            if (couponNoticeLabel != null) {
                couponNoticeLabel.setText("✔ Applied " + appliedCouponCode + " (Saved " +
                        currencyFormatter.format(breakdown.getDiscountAmount()) + "!)");
                couponNoticeLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold; -fx-font-size: 11px;");
            }

            recalculateFare();
            AlertUtils.showInfo("Coupon Applied", "Coupon '" + appliedCouponCode + "' applied successfully!\n" +
                    "Discount: " + currencyFormatter.format(breakdown.getDiscountAmount()));

        } catch (Exception e) {
            AlertUtils.showError("Invalid Coupon", e.getMessage());
            if (couponNoticeLabel != null) {
                couponNoticeLabel.setText("✖ " + e.getMessage());
                couponNoticeLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 11px;");
            }
        }
    }

    @FXML
    public void handleRemoveCoupon() {
        this.appliedCouponCode = null;
        if (couponCodeField != null) couponCodeField.clear();
        if (couponNoticeLabel != null) {
            couponNoticeLabel.setText("Coupon removed.");
            couponNoticeLabel.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");
        }
        recalculateFare();
    }

    @FXML
    public void handleProceedToPayment() {
        if (flight == null || SessionManager.getCurrentUser() == null) {
            AlertUtils.showError("Booking Error", "No active user session or flight selected.");
            return;
        }

        LocalDate travelDate = travelDatePicker != null ? travelDatePicker.getValue() : null;
        if (travelDate == null) {
            AlertUtils.showError("Validation Error", "Please select a travel date.");
            return;
        }
        if (travelDate.isBefore(LocalDate.now())) {
            AlertUtils.showError("Validation Error", "Travel date cannot be in the past.");
            return;
        }

        // Validate all passenger inputs
        for (PassengerInputRow row : passengerRows) {
            String name = row.getNameField().getText();
            String ageStr = row.getAgeField().getText();

            if (name == null || name.trim().isEmpty()) {
                AlertUtils.showError("Validation Error", "Please enter a legal name for Passenger #" + row.getIndex() + ".");
                return;
            }

            try {
                int age = Integer.parseInt(ageStr.trim());
                if (age < 0 || age > 120) throw new IllegalArgumentException("Age out of range: " + age);
            } catch (Exception e) {
                AlertUtils.showError("Validation Error", "Please enter a valid age (0-120) for Passenger #" + row.getIndex() + " (" + e.getMessage() + ").");
                return;
            }
        }

        recalculateFare();

        // Advance to Step 2
        tabStep2.setDisable(false);
        wizardTabPane.getSelectionModel().select(tabStep2);
    }

    @FXML
    public void handleBackToDetails() {
        wizardTabPane.getSelectionModel().select(tabStep1);
    }

    @FXML
    public void handleExecutePayment() {
        if (isProcessingPayment) {
            return;
        }

        if (flight == null || SessionManager.getCurrentUser() == null) {
            AlertUtils.showError("Session Error", "No active user session.");
            return;
        }

        int selectedTabIndex = paymentMethodTabs != null
                ? paymentMethodTabs.getSelectionModel().getSelectedIndex()
                : 0;

        PaymentMethod selectedMethod = PaymentMethod.UPI;

        try {
            switch (selectedTabIndex) {
                case 0: // UPI
                    selectedMethod = PaymentMethod.UPI;
                    String upiId = upiIdField != null ? upiIdField.getText() : "";
                    paymentService.validateUPI(upiId);
                    break;
                case 1: // Card
                    selectedMethod = PaymentMethod.CREDIT_CARD;
                    String name = cardHolderField != null ? cardHolderField.getText() : "";
                    String num = cardNumberField != null ? cardNumberField.getText() : "";
                    String exp = cardExpiryField != null ? cardExpiryField.getText() : "";
                    String cvv = cardCvvField != null ? cardCvvField.getText() : "";
                    paymentService.validateCard(name, num, exp, cvv);
                    break;
                case 2: // Net Banking
                    selectedMethod = PaymentMethod.NET_BANKING;
                    String bank = netBankingCombo != null ? netBankingCombo.getValue() : null;
                    paymentService.validateNetBanking(bank);
                    break;
                case 3: // Wallet
                    selectedMethod = PaymentMethod.WALLET;
                    String wallet = walletCombo != null ? walletCombo.getValue() : null;
                    String mobile = walletMobileField != null ? walletMobileField.getText() : "";
                    paymentService.validateWallet(wallet, mobile);
                    break;
            }
        } catch (IllegalArgumentException ex) {
            AlertUtils.showError("Payment Details Error", ex.getMessage());
            return;
        }

        // Prevent duplicate bookings if clicked multiple times
        isProcessingPayment = true;
        if (payButton != null) {
            payButton.setDisable(true);
        }

        // Collect Passenger objects
        List<Passenger> passengers = new ArrayList<>();
        for (PassengerInputRow row : passengerRows) {
            String name = row.getNameField().getText().trim();
            int age = Integer.parseInt(row.getAgeField().getText().trim());
            Gender gender = row.getGenderCombo().getValue();
            String seat = row.getSeatField().getText();
            String idProof = row.getIdProofField().getText();

            passengers.add(new Passenger(name, age, gender,
                    seat != null && !seat.trim().isEmpty() ? seat.trim() : null,
                    idProof != null && !idProof.trim().isEmpty() ? idProof.trim() : null));
        }

        LocalDate travelDate = travelDatePicker.getValue();
        int userId = SessionManager.getCurrentUser().getId();

        try {
            // Atomically create booking, record payment transaction, and update seat inventory
            String pnr = bookingService.bookFlightWithPayment(
                    userId, flight.getId(), travelDate, passengers, currentFareBreakdown, selectedMethod, paymentService);
            this.generatedPNR = pnr;
            this.bookingSuccessful = true;

            // Success feedback message
            AlertUtils.showInfo("Payment Successful", "Payment Successful! Your flight reservation has been confirmed.");

            // Prepare Step 3 (Boarding Pass & Confirmation)
            ticketPnrLabel.setText("PNR: " + pnr);
            ticketFlightNoLabel.setText(flight.getFlightNumber());
            ticketAircraftLabel.setText(flight.getAircraftModel());
            ticketRouteLabel.setText(flight.getRoute());
            ticketTravelDateLabel.setText(travelDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
            ticketTotalPaidLabel.setText(currencyFormatter.format(currentFareBreakdown.getFinalAmount()));

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < passengers.size(); i++) {
                Passenger p = passengers.get(i);
                sb.append(String.format("• Passenger %d: %-22s | Age: %-3d | Gender: %-6s | Seat: %-4s | ID: %s\n",
                        (i + 1),
                        p.getName(),
                        p.getAge(),
                        p.getGender(),
                        p.getSeatNumber() != null ? p.getSeatNumber() : "Assigned",
                        p.getIdProof() != null ? p.getIdProof() : "Verified"));
            }
            ticketPassengersArea.setText(sb.toString());

            // Switch to Step 3 and disable Steps 1 and 2
            tabStep1.setDisable(true);
            tabStep2.setDisable(true);
            tabStep3.setDisable(false);
            wizardTabPane.getSelectionModel().select(tabStep3);

        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertUtils.showError("Payment Failed", e.getMessage());
            isProcessingPayment = false;
            if (payButton != null) {
                payButton.setDisable(false);
            }
        } catch (Exception e) {
            AlertUtils.showError("System Error", "Could not complete transaction: " + e.getMessage());
            e.printStackTrace();
            isProcessingPayment = false;
            if (payButton != null) {
                payButton.setDisable(false);
            }
        }
    }

    @FXML
    public void handlePrintBoardingPass() {
        if (generatedPNR == null) {
            AlertUtils.showError("Export Error", "No confirmed reservation available to print.");
            return;
        }

        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Boarding Pass");
            fileChooser.setInitialFileName("BoardingPass_" + generatedPNR + ".txt");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text File (*.txt)", "*.txt"));

            Stage stage = dialogStage != null ? dialogStage : (Stage) wizardTabPane.getScene().getWindow();
            File file = fileChooser.showSaveDialog(stage);

            if (file != null) {
                try (FileWriter writer = new FileWriter(file)) {
                    writer.write("=================================================================\n");
                    writer.write("           ✈ SKYBOOK AIRLINES - OFFICIAL BOARDING PASS           \n");
                    writer.write("=================================================================\n");
                    writer.write(" PNR NUMBER      : " + generatedPNR + "\n");
                    writer.write(" FLIGHT NUMBER   : " + flight.getFlightNumber() + " (" + flight.getAirline() + ")\n");
                    writer.write(" AIRCRAFT MODEL  : " + flight.getAircraftModel() + "\n");
                    writer.write(" ROUTE           : " + flight.getRoute() + "\n");
                    writer.write(" TRAVEL DATE     : " + ticketTravelDateLabel.getText() + "\n");
                    writer.write(" PAYMENT STATUS  : CONFIRMED & PAID (" + PaymentService.DEMO_PAYMENT_DISCLAIMER + ")\n");
                    writer.write(" TOTAL AMOUNT    : " + ticketTotalPaidLabel.getText() + "\n");
                    writer.write("-----------------------------------------------------------------\n");
                    writer.write(" PASSENGER ROSTER:\n");
                    writer.write(ticketPassengersArea.getText() + "\n");
                    writer.write("=================================================================\n");
                    writer.write(" Thank you for flying with SKYBOOK Airlines! Safe Travels.\n");
                    writer.write("=================================================================\n");
                }
                AlertUtils.showInfo("Export Successful", "Boarding Pass exported successfully to:\n" + file.getAbsolutePath());
            }
        } catch (Exception e) {
            AlertUtils.showError("Export Failed", "Could not save boarding pass: " + e.getMessage());
        }
    }

    @FXML
    public void handleCloseSuccess() {
        closeStage();
    }

    @FXML
    public void handleCancel() {
        closeStage();
    }

    private void closeStage() {
        if (dialogStage != null) {
            dialogStage.close();
        } else if (wizardTabPane != null && wizardTabPane.getScene() != null) {
            ((Stage) wizardTabPane.getScene().getWindow()).close();
        }
    }

    public boolean isBookingSuccessful() {
        return bookingSuccessful;
    }

    public String getGeneratedPNR() {
        return generatedPNR;
    }

    /**
     * Helper component for generating passenger input forms dynamically.
     */
    private static class PassengerInputRow {
        private final int index;
        private final VBox card = new VBox(6);
        private final TextField nameField = new TextField();
        private final TextField ageField = new TextField();
        private final ComboBox<Gender> genderCombo = new ComboBox<>(FXCollections.observableArrayList(Gender.values()));
        private final TextField seatField = new TextField();
        private final TextField idProofField = new TextField();

        public PassengerInputRow(int index) {
            this.index = index;
            card.getStyleClass().add("card");
            card.setPadding(new Insets(10, 12, 10, 12));

            Label header = new Label("Passenger #" + index);
            header.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e3a8a; -fx-font-size: 13px;");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(6);

            nameField.setPromptText("Full Legal Name");
            ageField.setPromptText("Age (e.g. 28)");
            ageField.setPrefWidth(90);
            genderCombo.setValue(Gender.MALE);
            seatField.setPromptText("Seat (e.g. " + (index + 10) + "A)");
            seatField.setPrefWidth(90);
            idProofField.setPromptText("Govt ID / Passport / Aadhaar");

            grid.add(new Label("Name:"), 0, 0);
            grid.add(nameField, 1, 0);

            grid.add(new Label("Age:"), 2, 0);
            grid.add(ageField, 3, 0);

            grid.add(new Label("Gender:"), 0, 1);
            grid.add(genderCombo, 1, 1);

            grid.add(new Label("ID Proof:"), 2, 1);
            grid.add(idProofField, 3, 1);

            card.getChildren().addAll(header, grid);
        }

        public int getIndex() {
            return index;
        }

        public VBox getView() {
            return card;
        }

        public TextField getNameField() {
            return nameField;
        }

        public TextField getAgeField() {
            return ageField;
        }

        public ComboBox<Gender> getGenderCombo() {
            return genderCombo;
        }

        public TextField getSeatField() {
            return seatField;
        }

        public TextField getIdProofField() {
            return idProofField;
        }
    }
}
