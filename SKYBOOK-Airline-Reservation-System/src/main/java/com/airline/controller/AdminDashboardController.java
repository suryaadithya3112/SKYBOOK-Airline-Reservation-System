package com.airline.controller;

import com.airline.MainApp;
import com.airline.model.*;
import com.airline.service.*;
import com.airline.util.AlertUtils;
import com.airline.util.AnimationUtils;
import com.airline.util.CurrencyUtils;
import com.airline.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Enterprise Administration Controller for Version 2.0 (SKYBOOK).
 * Manages Flights, Aircraft Fleet, Airports, Reservations, Cancellations, Rescheduling, Coupons, Simulated Payments, and Reports.
 */
public class AdminDashboardController {

    private static final DateTimeFormatter TIME_PARSE_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    @FXML private Label adminGreetingLabel;
    @FXML private TabPane adminTabPane;

    // ==========================================
    // TAB 1: FLIGHT MANAGEMENT CONTROLS
    // ==========================================
    @FXML private Label flightsCountLabel;
    @FXML private Button editFlightButton;
    @FXML private Button deleteFlightButton;

    @FXML private TableView<Flight> flightsTable;
    @FXML private TableColumn<Flight, Integer> colId;
    @FXML private TableColumn<Flight, String> colFlightNumber;
    @FXML private TableColumn<Flight, String> colAirline;
    @FXML private TableColumn<Flight, String> colAircraftModel;
    @FXML private TableColumn<Flight, String> colSource;
    @FXML private TableColumn<Flight, String> colDestination;
    @FXML private TableColumn<Flight, String> colDeparture;
    @FXML private TableColumn<Flight, String> colArrival;
    @FXML private TableColumn<Flight, String> colPrice;
    @FXML private TableColumn<Flight, Integer> colTotalSeats;
    @FXML private TableColumn<Flight, Integer> colAvailableSeats;
    @FXML private TableColumn<Flight, FlightStatus> colStatus;

    // Flight Form Fields
    @FXML private Label formTitleLabel;
    @FXML private TextField flightNumberField;
    @FXML private TextField airlineField;
    @FXML private ComboBox<AircraftModel> aircraftModelComboBox;
    @FXML private ComboBox<Airport> sourceAirportComboBox;
    @FXML private ComboBox<Airport> destAirportComboBox;
    @FXML private TextField totalSeatsField;
    @FXML private DatePicker departureDatePicker;
    @FXML private TextField departureTimeField;
    @FXML private DatePicker arrivalDatePicker;
    @FXML private TextField arrivalTimeField;
    @FXML private TextField priceField;
    @FXML private ComboBox<FlightStatus> statusComboBox;
    @FXML private Button saveFlightButton;

    // ==========================================
    // TAB 2: AIRCRAFT MODELS FLEET CONTROLS
    // ==========================================
    @FXML private TableView<AircraftModel> aircraftModelsTable;
    @FXML private TableColumn<AircraftModel, Integer> colAmId;
    @FXML private TableColumn<AircraftModel, String> colAmModelName;
    @FXML private TableColumn<AircraftModel, String> colAmManufacturer;
    @FXML private TableColumn<AircraftModel, Integer> colAmCapacity;
    @FXML private TableColumn<AircraftModel, String> colAmConfig;
    @FXML private TableColumn<AircraftModel, String> colAmRange;
    @FXML private TableColumn<AircraftModel, String> colAmStatus;

    @FXML private TextField amModelNameField;
    @FXML private ComboBox<String> amManufacturerCombo;
    @FXML private TextField amCapacityField;
    @FXML private TextField amConfigField;
    @FXML private TextField amRangeField;
    @FXML private CheckBox amActiveCheckBox;

    // ==========================================
    // TAB 3: AIRPORTS MASTER REGISTRY
    // ==========================================
    @FXML private TableView<Airport> airportsTable;
    @FXML private TableColumn<Airport, Integer> colApId;
    @FXML private TableColumn<Airport, String> colApCode;
    @FXML private TableColumn<Airport, String> colApName;
    @FXML private TableColumn<Airport, String> colApCity;
    @FXML private TableColumn<Airport, String> colApCountry;
    @FXML private TableColumn<Airport, String> colApTerminals;

    @FXML private TextField apCodeField;
    @FXML private TextField apNameField;
    @FXML private TextField apCityField;
    @FXML private TextField apCountryField;
    @FXML private TextField apTerminalField;

    // ==========================================
    // TAB 4: ALL RESERVATIONS & MANIFEST
    // ==========================================
    @FXML private TextField adminPnrFilterField;
    @FXML private Button adminViewPassengersButton;
    @FXML private Button adminCancelBookingButton;
    @FXML private TableView<Booking> allBookingsTable;
    @FXML private TableColumn<Booking, String> colAdminPnr;
    @FXML private TableColumn<Booking, String> colCustomerName;
    @FXML private TableColumn<Booking, String> colCustomerEmail;
    @FXML private TableColumn<Booking, String> colAdminFlightNo;
    @FXML private TableColumn<Booking, String> colAdminAircraft;
    @FXML private TableColumn<Booking, String> colAdminAirline;
    @FXML private TableColumn<Booking, String> colAdminRoute;
    @FXML private TableColumn<Booking, String> colAdminTravelDate;
    @FXML private TableColumn<Booking, Integer> colAdminSeats;
    @FXML private TableColumn<Booking, String> colAdminTotalAmount;
    @FXML private TableColumn<Booking, BookingStatus> colAdminStatus;
    @FXML private TableColumn<Booking, String> colAdminBookingDate;

    // ==========================================
    // TAB 5: CANCELLATIONS & RESCHEDULING AUDIT
    // ==========================================
    @FXML private TableView<CancellationRecord> cancellationsTable;
    @FXML private TableColumn<CancellationRecord, Integer> colCanId;
    @FXML private TableColumn<CancellationRecord, String> colCanPnr;
    @FXML private TableColumn<CancellationRecord, String> colCanOrigAmount;
    @FXML private TableColumn<CancellationRecord, String> colCanPenalty;
    @FXML private TableColumn<CancellationRecord, String> colCanRefund;
    @FXML private TableColumn<CancellationRecord, String> colCanTier;
    @FXML private TableColumn<CancellationRecord, String> colCanDate;
    @FXML private TableColumn<CancellationRecord, String> colCanReason;

    @FXML private TableView<ReschedulingRecord> reschedTable;
    @FXML private TableColumn<ReschedulingRecord, Integer> colResId;
    @FXML private TableColumn<ReschedulingRecord, String> colResPnr;
    @FXML private TableColumn<ReschedulingRecord, String> colResOldFlight;
    @FXML private TableColumn<ReschedulingRecord, String> colResNewFlight;
    @FXML private TableColumn<ReschedulingRecord, String> colResOldFare;
    @FXML private TableColumn<ReschedulingRecord, String> colResNewFare;
    @FXML private TableColumn<ReschedulingRecord, String> colResDiff;
    @FXML private TableColumn<ReschedulingRecord, String> colResStatus;
    @FXML private TableColumn<ReschedulingRecord, String> colResDate;

    // ==========================================
    // TAB 6: PROMOTIONAL COUPONS
    // ==========================================
    @FXML private TableView<Coupon> couponsTable;
    @FXML private TableColumn<Coupon, String> colCpnCode;
    @FXML private TableColumn<Coupon, String> colCpnDesc;
    @FXML private TableColumn<Coupon, String> colCpnType;
    @FXML private TableColumn<Coupon, String> colCpnVal;
    @FXML private TableColumn<Coupon, String> colCpnMax;
    @FXML private TableColumn<Coupon, String> colCpnMinSpend;
    @FXML private TableColumn<Coupon, String> colCpnValidUntil;
    @FXML private TableColumn<Coupon, String> colCpnUsed;
    @FXML private TableColumn<Coupon, String> colCpnStatus;

    @FXML private TextField cpnCodeField;
    @FXML private TextField cpnDescField;
    @FXML private ComboBox<DiscountType> cpnTypeCombo;
    @FXML private TextField cpnValField;
    @FXML private TextField cpnMaxField;
    @FXML private TextField cpnMinSpendField;
    @FXML private DatePicker cpnValidFromPicker;
    @FXML private DatePicker cpnValidUntilPicker;
    @FXML private TextField cpnUsageLimitField;
    @FXML private CheckBox cpnActiveCheckBox;

    // ==========================================
    // TAB 7: SIMULATED PAYMENTS AUDIT
    // ==========================================
    @FXML private TableView<Payment> paymentsTable;
    @FXML private TableColumn<Payment, Integer> colPayId;
    @FXML private TableColumn<Payment, Integer> colPayBookingId;
    @FXML private TableColumn<Payment, String> colPayTxRef;
    @FXML private TableColumn<Payment, PaymentMethod> colPayMethod;
    @FXML private TableColumn<Payment, String> colPayAmount;
    @FXML private TableColumn<Payment, PaymentStatus> colPayStatus;
    @FXML private TableColumn<Payment, String> colPayDate;
    @FXML private TableColumn<Payment, String> colPayNotes;

    // ==========================================
    // TAB 8: REPORTS & KPI METRICS
    // ==========================================
    @FXML private Label statTotalRevenueLabel;
    @FXML private Label statTotalBookingsLabel;
    @FXML private Label statConfirmedBookingsLabel;
    @FXML private Label statCancelledBookingsLabel;
    @FXML private Label statTotalPassengersLabel;

    @FXML private TableView<RevenueReport.FlightRevenueItem> revenueBreakdownTable;
    @FXML private TableColumn<RevenueReport.FlightRevenueItem, String> colRepFlightNo;
    @FXML private TableColumn<RevenueReport.FlightRevenueItem, String> colRepAirline;
    @FXML private TableColumn<RevenueReport.FlightRevenueItem, String> colRepRoute;
    @FXML private TableColumn<RevenueReport.FlightRevenueItem, Integer> colRepBookings;
    @FXML private TableColumn<RevenueReport.FlightRevenueItem, Integer> colRepPassengers;
    @FXML private TableColumn<RevenueReport.FlightRevenueItem, String> colRepRevenue;

    // Services
    private final FlightService flightService = new FlightService();
    private final BookingService bookingService = new BookingService();
    private final ReportService reportService = new ReportService();
    private final AuthService authService = new AuthService();
    private final AircraftModelService aircraftModelService = new AircraftModelService();
    private final AirportService airportService = new AirportService();
    private final CouponService couponService = new CouponService();
    private final PaymentService paymentService = new PaymentService();

    // Data lists
    private final ObservableList<Flight> flightList = FXCollections.observableArrayList();
    private final ObservableList<AircraftModel> aircraftModelList = FXCollections.observableArrayList();
    private final ObservableList<Airport> airportList = FXCollections.observableArrayList();
    private final ObservableList<Booking> allBookingsList = FXCollections.observableArrayList();
    private final ObservableList<CancellationRecord> cancellationList = FXCollections.observableArrayList();
    private final ObservableList<ReschedulingRecord> reschedulingList = FXCollections.observableArrayList();
    private final ObservableList<Coupon> couponList = FXCollections.observableArrayList();
    private final ObservableList<Payment> paymentList = FXCollections.observableArrayList();
    private final ObservableList<RevenueReport.FlightRevenueItem> revenueItemsList = FXCollections.observableArrayList();

    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));
    private int editingFlightId = 0;

    @FXML
    public void initialize() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            adminGreetingLabel.setText("Logged in as: " + currentUser.getFullName());
        }
        AnimationUtils.enableSmoothTabTransitions(adminTabPane);

        // Setup dropdowns
        statusComboBox.setItems(FXCollections.observableArrayList(FlightStatus.values()));
        statusComboBox.setValue(FlightStatus.SCHEDULED);

        if (amManufacturerCombo != null) {
            amManufacturerCombo.setItems(FXCollections.observableArrayList("Airbus", "Boeing", "Embraer", "Bombardier"));
            amManufacturerCombo.setValue("Airbus");
        }

        if (cpnTypeCombo != null) {
            cpnTypeCombo.setItems(FXCollections.observableArrayList(DiscountType.values()));
            cpnTypeCombo.setValue(DiscountType.PERCENTAGE);
        }

        departureDatePicker.setValue(LocalDate.now().plusDays(1));
        arrivalDatePicker.setValue(LocalDate.now().plusDays(1));
        if (cpnValidFromPicker != null) cpnValidFromPicker.setValue(LocalDate.now());
        if (cpnValidUntilPicker != null) cpnValidUntilPicker.setValue(LocalDate.now().plusMonths(6));

        // Auto-fill capacity when an aircraft model is selected in flight form
        if (aircraftModelComboBox != null) {
            aircraftModelComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && totalSeatsField != null) {
                    totalSeatsField.setText(String.valueOf(newVal.getDefaultCapacity()));
                }
            });
        }

        // Setup all tables
        setupFlightsTable();
        setupAircraftModelsTable();
        setupAirportsTable();
        setupBookingsTable();
        setupCancellationsAndReschedulingTables();
        setupCouponsTable();
        setupPaymentsTable();
        setupReportsTable();

        // Load data across all modules
        loadAircraftModels();
        loadAirports();
        loadFlights();
        loadAllBookings();
        loadCancellationsAudit();
        loadReschedulingHistory();
        loadCoupons();
        loadPaymentsAudit();
        loadRevenueReport();
    }

    // ==========================================
    // TAB 1: FLIGHTS LOGIC
    // ==========================================
    private void setupFlightsTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFlightNumber.setCellValueFactory(new PropertyValueFactory<>("flightNumber"));
        colAirline.setCellValueFactory(new PropertyValueFactory<>("airline"));
        colAircraftModel.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAircraftModel()));
        colSource.setCellValueFactory(new PropertyValueFactory<>("source"));
        colDestination.setCellValueFactory(new PropertyValueFactory<>("destination"));
        colDeparture.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFormattedDeparture()));
        colArrival.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFormattedArrival()));
        colTotalSeats.setCellValueFactory(new PropertyValueFactory<>("totalSeats"));
        colAvailableSeats.setCellValueFactory(new PropertyValueFactory<>("availableSeats"));

        colPrice.setCellValueFactory(cellData -> {
            BigDecimal p = cellData.getValue().getPrice();
            return new SimpleStringProperty(p != null ? currencyFormatter.format(p) : "₹0.00");
        });

        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(FlightStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(status.name());
                    if (status == FlightStatus.SCHEDULED) {
                        badge.getStyleClass().add("badge-scheduled");
                    } else if (status == FlightStatus.CANCELLED) {
                        badge.getStyleClass().add("badge-cancelled");
                    } else {
                        badge.getStyleClass().add("badge-confirmed");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        flightsTable.setItems(flightList);
        flightsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            boolean hasSelection = selected != null;
            editFlightButton.setDisable(!hasSelection);
            deleteFlightButton.setDisable(!hasSelection);
        });
    }

    @FXML
    public void loadFlights() {
        try {
            List<Flight> flights = flightService.getAllFlights();
            flightList.setAll(flights);
            flightsCountLabel.setText("Flight Schedules Catalog (" + flights.size() + " flights)");
        } catch (Exception e) {
            AlertUtils.showError("Catalog Error", "Could not load flight list: " + e.getMessage());
        }
    }

    @FXML
    public void handleNewFlight() {
        editingFlightId = 0;
        formTitleLabel.setText("Add New Flight Schedule");
        saveFlightButton.setText("Save Flight Schedule");
        handleClearForm();
    }

    @FXML
    public void handleEditSelectedFlight() {
        Flight selected = flightsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        editingFlightId = selected.getId();
        formTitleLabel.setText("Edit Flight Schedule (ID: " + selected.getId() + " - " + selected.getFlightNumber() + ")");
        saveFlightButton.setText("Update Flight Schedule");

        flightNumberField.setText(selected.getFlightNumber());
        airlineField.setText(selected.getAirline());

        // Select matching AircraftModel
        if (aircraftModelComboBox != null && selected.getAircraftModel() != null) {
            for (AircraftModel am : aircraftModelList) {
                if (am.getModelName().equalsIgnoreCase(selected.getAircraftModel())) {
                    aircraftModelComboBox.setValue(am);
                    break;
                }
            }
        }

        // Select matching Source and Destination Airports
        if (sourceAirportComboBox != null) {
            for (Airport ap : airportList) {
                if (ap.getCity().equalsIgnoreCase(selected.getSource()) ||
                        (selected.getSourceAirportCode() != null && ap.getAirportCode().equalsIgnoreCase(selected.getSourceAirportCode()))) {
                    sourceAirportComboBox.setValue(ap);
                    break;
                }
            }
        }

        if (destAirportComboBox != null) {
            for (Airport ap : airportList) {
                if (ap.getCity().equalsIgnoreCase(selected.getDestination()) ||
                        (selected.getDestinationAirportCode() != null && ap.getAirportCode().equalsIgnoreCase(selected.getDestinationAirportCode()))) {
                    destAirportComboBox.setValue(ap);
                    break;
                }
            }
        }

        if (selected.getDepartureTime() != null) {
            departureDatePicker.setValue(selected.getDepartureTime().toLocalDate());
            departureTimeField.setText(selected.getDepartureTime().toLocalTime().format(TIME_PARSE_FORMAT));
        }
        if (selected.getArrivalTime() != null) {
            arrivalDatePicker.setValue(selected.getArrivalTime().toLocalDate());
            arrivalTimeField.setText(selected.getArrivalTime().toLocalTime().format(TIME_PARSE_FORMAT));
        }

        priceField.setText(selected.getPrice() != null ? selected.getPrice().toPlainString() : "");
        totalSeatsField.setText(String.valueOf(selected.getTotalSeats()));
        statusComboBox.setValue(selected.getStatus());
    }

    @FXML
    public void handleSaveFlight() {
        try {
            String flightNo = flightNumberField.getText();
            String airline = airlineField.getText();

            Airport sourceAp = sourceAirportComboBox.getValue();
            Airport destAp = destAirportComboBox.getValue();

            if (sourceAp == null) throw new IllegalArgumentException("Please select a Source Airport.");
            if (destAp == null) throw new IllegalArgumentException("Please select a Destination Airport.");
            if (sourceAp.getAirportCode().equalsIgnoreCase(destAp.getAirportCode())) {
                throw new IllegalArgumentException("Source and Destination airports cannot be the same!");
            }

            AircraftModel selectedModel = aircraftModelComboBox.getValue();
            String modelName = selectedModel != null ? selectedModel.getModelName() : "Airbus A320";
            Integer modelId = selectedModel != null ? selectedModel.getId() : null;

            LocalDate depDate = departureDatePicker.getValue();
            String depTimeStr = departureTimeField.getText();
            LocalDate arrDate = arrivalDatePicker.getValue();
            String arrTimeStr = arrivalTimeField.getText();
            String priceStr = priceField.getText();
            String totalSeatsStr = totalSeatsField.getText();
            FlightStatus status = statusComboBox.getValue();

            if (depDate == null || depTimeStr == null || depTimeStr.trim().isEmpty()) {
                throw new IllegalArgumentException("Departure Date and Time (HH:mm) are required.");
            }
            if (arrDate == null || arrTimeStr == null || arrTimeStr.trim().isEmpty()) {
                throw new IllegalArgumentException("Arrival Date and Time (HH:mm) are required.");
            }

            LocalTime depTime = LocalTime.parse(depTimeStr.trim(), TIME_PARSE_FORMAT);
            LocalTime arrTime = LocalTime.parse(arrTimeStr.trim(), TIME_PARSE_FORMAT);
            LocalDateTime departureDateTime = LocalDateTime.of(depDate, depTime);
            LocalDateTime arrivalDateTime = LocalDateTime.of(arrDate, arrTime);

            BigDecimal price = new BigDecimal(priceStr.trim());
            int totalSeats = Integer.parseInt(totalSeatsStr.trim());

            if (editingFlightId == 0) {
                Flight newFlight = new Flight(
                        0, flightNo, airline, sourceAp.getCity(), destAp.getCity(),
                        sourceAp.getAirportCode(), destAp.getAirportCode(), modelName, modelId,
                        departureDateTime, arrivalDateTime, price, totalSeats, totalSeats, status, null
                );
                flightService.addFlight(newFlight);
                AlertUtils.showInfo("Flight Scheduled", "Flight " + flightNo + " (" + modelName + ") successfully added to the catalog.");
            } else {
                Flight existing = flightService.getFlightById(editingFlightId);
                int currentAvailable = existing != null ? existing.getAvailableSeats() : totalSeats;

                Flight updatedFlight = new Flight(
                        editingFlightId, flightNo, airline, sourceAp.getCity(), destAp.getCity(),
                        sourceAp.getAirportCode(), destAp.getAirportCode(), modelName, modelId,
                        departureDateTime, arrivalDateTime, price, totalSeats, currentAvailable, status, null
                );
                flightService.updateFlight(updatedFlight);
                AlertUtils.showInfo("Flight Updated", "Flight " + flightNo + " updated successfully.");
            }

            handleClearForm();
            loadFlights();
            loadRevenueReport();

        } catch (IllegalArgumentException e) {
            AlertUtils.showError("Validation Error", e.getMessage());
        } catch (Exception e) {
            AlertUtils.showError("Database Error", "Failed to save flight: " + e.getMessage());
        }
    }

    @FXML
    public void handleDeleteSelectedFlight() {
        Flight selected = flightsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        boolean confirm = AlertUtils.showConfirmation(
                "Delete Flight Schedule",
                "Are you sure you want to delete flight " + selected.getFlightNumber() + " (" + selected.getRoute() + ")?\n" +
                "This action cannot be undone."
        );
        if (!confirm) return;

        try {
            flightService.deleteFlight(selected.getId());
            AlertUtils.showInfo("Flight Deleted", "Flight " + selected.getFlightNumber() + " removed successfully.");
            loadFlights();
            loadRevenueReport();
        } catch (Exception e) {
            AlertUtils.showError("Delete Error", "Could not delete flight: " + e.getMessage());
        }
    }

    @FXML
    public void handleClearForm() {
        editingFlightId = 0;
        formTitleLabel.setText("Add New Flight Schedule");
        saveFlightButton.setText("Save Flight Schedule");

        flightNumberField.clear();
        airlineField.clear();
        if (aircraftModelComboBox != null && !aircraftModelList.isEmpty()) {
            aircraftModelComboBox.setValue(aircraftModelList.get(0));
        }
        if (sourceAirportComboBox != null && !airportList.isEmpty()) {
            sourceAirportComboBox.setValue(airportList.get(0));
        }
        if (destAirportComboBox != null && airportList.size() > 1) {
            destAirportComboBox.setValue(airportList.get(1));
        }
        departureDatePicker.setValue(LocalDate.now().plusDays(1));
        departureTimeField.setText("10:00");
        arrivalDatePicker.setValue(LocalDate.now().plusDays(1));
        arrivalTimeField.setText("12:30");
        priceField.clear();
        totalSeatsField.setText("180");
        statusComboBox.setValue(FlightStatus.SCHEDULED);
    }

    // ==========================================
    // TAB 2: AIRCRAFT FLEET LOGIC
    // ==========================================
    private void setupAircraftModelsTable() {
        colAmId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAmModelName.setCellValueFactory(new PropertyValueFactory<>("modelName"));
        colAmManufacturer.setCellValueFactory(new PropertyValueFactory<>("manufacturer"));
        colAmCapacity.setCellValueFactory(new PropertyValueFactory<>("defaultCapacity"));
        colAmConfig.setCellValueFactory(cellData -> {
            int cap = cellData.getValue().getDefaultCapacity();
            return new SimpleStringProperty(cap > 250 ? "3-3-3 Widebody" : "3-3 Standard");
        });
        colAmRange.setCellValueFactory(cellData -> {
            int cap = cellData.getValue().getDefaultCapacity();
            return new SimpleStringProperty(cap > 300 ? "15,000 km" : "6,500 km");
        });
        colAmStatus.setCellValueFactory(cellData -> new SimpleStringProperty("Active in Fleet"));

        aircraftModelsTable.setItems(aircraftModelList);
    }

    @FXML
    public void loadAircraftModels() {
        try {
            List<AircraftModel> models = aircraftModelService.getAllModels();
            aircraftModelList.setAll(models);
            if (aircraftModelComboBox != null) {
                aircraftModelComboBox.setItems(aircraftModelList);
                if (!aircraftModelList.isEmpty() && aircraftModelComboBox.getValue() == null) {
                    aircraftModelComboBox.setValue(aircraftModelList.get(0));
                }
            }
        } catch (Exception e) {
            AlertUtils.showError("Fleet Error", "Could not load aircraft models: " + e.getMessage());
        }
    }

    @FXML
    public void handleSaveAircraftModel() {
        try {
            String name = amModelNameField.getText();
            String mfg = amManufacturerCombo.getValue();
            String capStr = amCapacityField.getText();

            if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Model Name is required.");
            if (mfg == null || mfg.trim().isEmpty()) throw new IllegalArgumentException("Manufacturer is required.");
            if (capStr == null || capStr.trim().isEmpty()) throw new IllegalArgumentException("Capacity is required.");

            int capacity = Integer.parseInt(capStr.trim());
            AircraftModel model = new AircraftModel(name.trim(), mfg.trim(), capacity);
            aircraftModelService.saveModel(model);

            AlertUtils.showInfo("Aircraft Model Saved", "Model '" + name + "' added to fleet successfully.");
            handleClearAircraftModelForm();
            loadAircraftModels();

        } catch (IllegalArgumentException e) {
            AlertUtils.showError("Validation Error", e.getMessage());
        } catch (Exception e) {
            AlertUtils.showError("Database Error", "Failed to save aircraft model: " + e.getMessage());
        }
    }

    @FXML
    public void handleClearAircraftModelForm() {
        amModelNameField.clear();
        amCapacityField.clear();
        if (amConfigField != null) amConfigField.clear();
        if (amRangeField != null) amRangeField.clear();
        amManufacturerCombo.setValue("Airbus");
    }

    // ==========================================
    // TAB 3: AIRPORTS LOGIC
    // ==========================================
    private void setupAirportsTable() {
        colApId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colApCode.setCellValueFactory(new PropertyValueFactory<>("airportCode"));
        colApName.setCellValueFactory(new PropertyValueFactory<>("airportName"));
        colApCity.setCellValueFactory(new PropertyValueFactory<>("city"));
        colApCountry.setCellValueFactory(new PropertyValueFactory<>("country"));
        colApTerminals.setCellValueFactory(new PropertyValueFactory<>("terminalInformation"));

        airportsTable.setItems(airportList);
    }

    @FXML
    public void loadAirports() {
        try {
            List<Airport> airports = airportService.getAllAirports();
            airportList.setAll(airports);
            if (sourceAirportComboBox != null) {
                sourceAirportComboBox.setItems(airportList);
                if (!airportList.isEmpty() && sourceAirportComboBox.getValue() == null) {
                    sourceAirportComboBox.setValue(airportList.get(0));
                }
            }
            if (destAirportComboBox != null) {
                destAirportComboBox.setItems(airportList);
                if (airportList.size() > 1 && destAirportComboBox.getValue() == null) {
                    destAirportComboBox.setValue(airportList.get(1));
                }
            }
        } catch (Exception e) {
            AlertUtils.showError("Airports Error", "Could not load airports registry: " + e.getMessage());
        }
    }

    @FXML
    public void handleSaveAirport() {
        try {
            String code = apCodeField.getText();
            String name = apNameField.getText();
            String city = apCityField.getText();
            String country = apCountryField.getText();
            String terminal = apTerminalField.getText();

            Airport ap = new Airport(code, name, city, country, terminal);
            airportService.saveAirport(ap);

            AlertUtils.showInfo("Airport Hub Registered", "Airport " + code.toUpperCase() + " registered successfully.");
            handleClearAirportForm();
            loadAirports();

        } catch (IllegalArgumentException e) {
            AlertUtils.showError("Validation Error", e.getMessage());
        } catch (Exception e) {
            AlertUtils.showError("Database Error", "Failed to register airport: " + e.getMessage());
        }
    }

    @FXML
    public void handleClearAirportForm() {
        apCodeField.clear();
        apNameField.clear();
        apCityField.clear();
        apCountryField.clear();
        apTerminalField.clear();
    }

    // ==========================================
    // TAB 4: RESERVATIONS LOGIC
    // ==========================================
    private void setupBookingsTable() {
        colAdminPnr.setCellValueFactory(new PropertyValueFactory<>("pnr"));
        colCustomerName.setCellValueFactory(new PropertyValueFactory<>("userName"));
        colCustomerEmail.setCellValueFactory(new PropertyValueFactory<>("userEmail"));
        colAdminFlightNo.setCellValueFactory(new PropertyValueFactory<>("flightNumber"));
        colAdminAircraft.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAircraftModel()));
        colAdminAirline.setCellValueFactory(new PropertyValueFactory<>("airline"));
        colAdminRoute.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRoute()));
        colAdminTravelDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFormattedTravelDate()));
        colAdminSeats.setCellValueFactory(new PropertyValueFactory<>("totalPassengers"));

        colAdminTotalAmount.setCellValueFactory(cellData -> {
            BigDecimal amount = cellData.getValue().getTotalAmount();
            return new SimpleStringProperty(amount != null ? currencyFormatter.format(amount) : "₹0.00");
        });

        colAdminStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colAdminStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BookingStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(status.name());
                    if (status == BookingStatus.CONFIRMED) {
                        badge.getStyleClass().add("badge-confirmed");
                    } else if (status == BookingStatus.COMPLETED) {
                        badge.getStyleClass().add("badge-completed");
                    } else {
                        badge.getStyleClass().add("badge-cancelled");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        colAdminBookingDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFormattedBookingDate()));

        allBookingsTable.setItems(allBookingsList);
        allBookingsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            boolean hasSelection = selected != null;
            adminViewPassengersButton.setDisable(!hasSelection);
            adminCancelBookingButton.setDisable(!hasSelection || selected.getStatus() != BookingStatus.CONFIRMED);
        });
    }

    @FXML
    public void loadAllBookings() {
        try {
            List<Booking> list = bookingService.getAllBookings();
            allBookingsList.setAll(list);
            adminPnrFilterField.clear();
        } catch (Exception e) {
            AlertUtils.showError("Error", "Could not load reservation manifest: " + e.getMessage());
        }
    }

    @FXML
    public void handleFilterBookings() {
        String filter = adminPnrFilterField.getText();
        if (filter == null || filter.trim().isEmpty()) {
            loadAllBookings();
            return;
        }

        String search = filter.trim().toLowerCase();
        try {
            List<Booking> all = bookingService.getAllBookings();
            List<Booking> matched = new ArrayList<>();
            for (Booking b : all) {
                if (b.getPnr().toLowerCase().contains(search) ||
                        (b.getUserName() != null && b.getUserName().toLowerCase().contains(search)) ||
                        (b.getFlightNumber() != null && b.getFlightNumber().toLowerCase().contains(search))) {
                    matched.add(b);
                }
            }
            allBookingsList.setAll(matched);
        } catch (Exception e) {
            AlertUtils.showError("Filter Error", e.getMessage());
        }
    }

    @FXML
    public void handleAdminViewPassengers() {
        Booking selected = allBookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        List<Passenger> passengers = selected.getPassengers();
        if (passengers == null || passengers.isEmpty()) {
            try {
                Booking fullBooking = bookingService.getBookingByPNR(selected.getPnr());
                if (fullBooking != null) passengers = fullBooking.getPassengers();
            } catch (Exception ignored) {}
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Reservation PNR: ").append(selected.getPnr()).append("\n");
        sb.append("Customer: ").append(selected.getUserName()).append(" (").append(selected.getUserEmail()).append(")\n");
        sb.append("Flight: ").append(selected.getFlightNumber()).append(" (").append(selected.getAircraftModel()).append(") - ").append(selected.getRoute()).append("\n");
        sb.append("Travel Date: ").append(selected.getFormattedTravelDate()).append("\n");
        sb.append("Status: ").append(selected.getStatus()).append("\n\n");
        sb.append("Passenger Manifest (").append(passengers != null ? passengers.size() : 0).append("):\n");
        sb.append("--------------------------------------------------\n");

        if (passengers != null && !passengers.isEmpty()) {
            for (int i = 0; i < passengers.size(); i++) {
                Passenger p = passengers.get(i);
                sb.append(i + 1).append(". ").append(p.getName())
                        .append(" | Age: ").append(p.getAge())
                        .append(" | Gender: ").append(p.getGender())
                        .append(" | Seat: ").append(p.getSeatNumber() != null ? p.getSeatNumber() : "N/A")
                        .append(p.getIdProof() != null ? " | ID: " + p.getIdProof() : "")
                        .append("\n");
            }
        } else {
            sb.append("No passenger details available.\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Passenger Manifest - PNR " + selected.getPnr());
        alert.setHeaderText(null);
        alert.setContentText(sb.toString());
        alert.showAndWait();
    }

    @FXML
    public void handleAdminCancelBooking() {
        Booking selected = allBookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try {
            CancellationQuote quote = bookingService.getCancelQuote(selected.getPnr());

            boolean confirm = AlertUtils.showConfirmation(
                    "Cancel Reservation (Admin Policy)",
                    "Cancel reservation PNR: " + selected.getPnr() + " for customer " + selected.getUserName() + "?\n\n" +
                    "• Original Booking Amount: " + currencyFormatter.format(quote.getOriginalFare()) + "\n" +
                    "• Policy Cancellation Penalty (" + (int) quote.getPenaltyPercentage() + "%): " + currencyFormatter.format(quote.getCancellationFee()) + "\n" +
                    "• Simulated Refund: " + currencyFormatter.format(quote.getRefundAmount()) + "\n\n" +
                    selected.getTotalPassengers() + " seat(s) will be atomically restored to flight inventory."
            );
            if (!confirm) return;

            int adminUserId = SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getId() : 1;
            bookingService.cancelBookingWithPolicy(selected.getPnr(), adminUserId, true, "Admin dashboard cancellation");

            AlertUtils.showInfo("Cancelled", "Reservation " + selected.getPnr() + " successfully cancelled. Seats restored and simulated refund calculated.");
            loadAllBookings();
            loadFlights();
            loadCancellationsAudit();
            loadRevenueReport();

        } catch (Exception e) {
            AlertUtils.showError("Cancellation Error", "Could not complete cancellation: " + e.getMessage());
        }
    }

    // ==========================================
    // TAB 5: CANCELLATIONS & RESCHEDULING LOGIC
    // ==========================================
    private void setupCancellationsAndReschedulingTables() {
        // Cancellations Table setup
        colCanId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCanPnr.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPnr() != null ? cellData.getValue().getPnr() : "N/A"));
        colCanOrigAmount.setCellValueFactory(cellData -> new SimpleStringProperty(currencyFormatter.format(cellData.getValue().getOriginalAmount())));
        colCanPenalty.setCellValueFactory(cellData -> new SimpleStringProperty(currencyFormatter.format(cellData.getValue().getCancellationFee())));
        colCanRefund.setCellValueFactory(cellData -> new SimpleStringProperty(currencyFormatter.format(cellData.getValue().getRefundAmount())));
        colCanTier.setCellValueFactory(cellData -> {
            BigDecimal orig = cellData.getValue().getOriginalAmount();
            BigDecimal fee = cellData.getValue().getCancellationFee();
            if (orig != null && orig.compareTo(BigDecimal.ZERO) > 0 && fee != null) {
                int pct = fee.multiply(BigDecimal.valueOf(100)).divide(orig, java.math.RoundingMode.HALF_UP).intValue();
                return new SimpleStringProperty(pct + "% Fee / " + (100 - pct) + "% Refund");
            }
            return new SimpleStringProperty("Standard");
        });
        colCanDate.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getCreatedAt() != null ? cellData.getValue().getCreatedAt().format(DATE_TIME_FORMATTER) : ""));
        colCanReason.setCellValueFactory(new PropertyValueFactory<>("cancellationReason"));

        cancellationsTable.setItems(cancellationList);

        // Rescheduling Table setup
        colResId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colResPnr.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPnr() != null ? cellData.getValue().getPnr() : "N/A"));
        colResOldFlight.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getOldFlightNumber() != null ? cellData.getValue().getOldFlightNumber() : "Flight #" + cellData.getValue().getOldFlightId()));
        colResNewFlight.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getNewFlightNumber() != null ? cellData.getValue().getNewFlightNumber() : "Flight #" + cellData.getValue().getNewFlightId()));
        colResOldFare.setCellValueFactory(cellData -> new SimpleStringProperty(currencyFormatter.format(cellData.getValue().getOldAmount())));
        colResNewFare.setCellValueFactory(cellData -> new SimpleStringProperty(currencyFormatter.format(cellData.getValue().getNewAmount())));
        colResDiff.setCellValueFactory(cellData -> {
            BigDecimal diff = cellData.getValue().getFareDifference();
            String prefix = diff != null && diff.compareTo(BigDecimal.ZERO) > 0 ? "+ " : "";
            return new SimpleStringProperty(prefix + currencyFormatter.format(diff != null ? diff : BigDecimal.ZERO));
        });
        colResStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colResDate.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getReschedulingDate() != null ? cellData.getValue().getReschedulingDate().format(DATE_TIME_FORMATTER) : ""));

        reschedTable.setItems(reschedulingList);
    }

    @FXML
    public void loadCancellationsAudit() {
        try {
            List<CancellationRecord> records = bookingService.getAllCancellations();
            cancellationList.setAll(records);
        } catch (Exception e) {
            AlertUtils.showError("Audit Error", "Failed to load cancellations log: " + e.getMessage());
        }
    }

    @FXML
    public void loadReschedulingHistory() {
        try {
            List<ReschedulingRecord> records = bookingService.getAllReschedulingHistory();
            reschedulingList.setAll(records);
        } catch (Exception e) {
            AlertUtils.showError("Audit Error", "Failed to load rescheduling log: " + e.getMessage());
        }
    }

    // ==========================================
    // TAB 6: PROMOTIONAL COUPONS LOGIC
    // ==========================================
    private void setupCouponsTable() {
        colCpnCode.setCellValueFactory(new PropertyValueFactory<>("couponCode"));
        colCpnDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colCpnType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDiscountType().name()));
        colCpnVal.setCellValueFactory(cellData -> {
            Coupon c = cellData.getValue();
            if (c.getDiscountType() == DiscountType.PERCENTAGE) {
                return new SimpleStringProperty(c.getDiscountValue().stripTrailingZeros().toPlainString() + "% OFF");
            } else {
                return new SimpleStringProperty(CurrencyUtils.format(c.getDiscountValue()) + " FLAT");
            }
        });
        colCpnMax.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getMaximumDiscount() != null ? CurrencyUtils.format(cellData.getValue().getMaximumDiscount()) : "No Cap"));
        colCpnMinSpend.setCellValueFactory(cellData -> new SimpleStringProperty(
                CurrencyUtils.format(cellData.getValue().getMinimumBookingAmount())));
        colCpnValidUntil.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getValidUntil() != null ? cellData.getValue().getValidUntil().toString() : "No Expiry"));
        colCpnUsed.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getUsedCount() + " / " + cellData.getValue().getUsageLimit()));
        colCpnStatus.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().isActiveStatus() ? "Active" : "Disabled"));

        couponsTable.setItems(couponList);
    }

    @FXML
    public void loadCoupons() {
        try {
            List<Coupon> list = couponService.getAllCoupons();
            couponList.setAll(list);
        } catch (Exception e) {
            AlertUtils.showError("Coupons Error", "Could not load promotional coupons: " + e.getMessage());
        }
    }

    @FXML
    public void handleSaveCoupon() {
        try {
            String code = cpnCodeField.getText();
            String desc = cpnDescField.getText();
            DiscountType type = cpnTypeCombo.getValue();
            String valStr = cpnValField.getText();
            String maxStr = cpnMaxField.getText();
            String minSpendStr = cpnMinSpendField.getText();
            LocalDate from = cpnValidFromPicker.getValue();
            LocalDate until = cpnValidUntilPicker.getValue();
            String limitStr = cpnUsageLimitField.getText();
            boolean active = cpnActiveCheckBox.isSelected();

            if (code == null || code.trim().isEmpty()) throw new IllegalArgumentException("Coupon code is required.");
            if (valStr == null || valStr.trim().isEmpty()) throw new IllegalArgumentException("Discount value is required.");

            BigDecimal val = new BigDecimal(valStr.trim());
            BigDecimal max = (maxStr != null && !maxStr.trim().isEmpty()) ? new BigDecimal(maxStr.trim()) : null;
            BigDecimal minSpend = (minSpendStr != null && !minSpendStr.trim().isEmpty()) ? new BigDecimal(minSpendStr.trim()) : BigDecimal.ZERO;
            int limit = (limitStr != null && !limitStr.trim().isEmpty()) ? Integer.parseInt(limitStr.trim()) : 500;

            Coupon c = new Coupon(0, code.trim().toUpperCase(), desc, type, val, max, minSpend, from, until, limit, 0, active, null);
            couponService.saveCoupon(c);

            AlertUtils.showInfo("Coupon Created", "Promotional coupon " + code.toUpperCase() + " created successfully!");
            handleClearCouponForm();
            loadCoupons();

        } catch (IllegalArgumentException e) {
            AlertUtils.showError("Validation Error", e.getMessage());
        } catch (Exception e) {
            AlertUtils.showError("Database Error", "Failed to save coupon: " + e.getMessage());
        }
    }

    @FXML
    public void handleClearCouponForm() {
        cpnCodeField.clear();
        cpnDescField.clear();
        cpnValField.clear();
        cpnMaxField.clear();
        cpnMinSpendField.clear();
        cpnUsageLimitField.clear();
        cpnTypeCombo.setValue(DiscountType.PERCENTAGE);
        cpnValidFromPicker.setValue(LocalDate.now());
        cpnValidUntilPicker.setValue(LocalDate.now().plusMonths(6));
        cpnActiveCheckBox.setSelected(true);
    }

    // ==========================================
    // TAB 7: SIMULATED PAYMENTS LOGIC
    // ==========================================
    private void setupPaymentsTable() {
        colPayId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPayBookingId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colPayTxRef.setCellValueFactory(new PropertyValueFactory<>("transactionReference"));
        colPayMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        colPayAmount.setCellValueFactory(cellData -> new SimpleStringProperty(currencyFormatter.format(cellData.getValue().getAmount())));
        colPayStatus.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        colPayDate.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getPaymentDate() != null ? cellData.getValue().getPaymentDate().format(DATE_TIME_FORMATTER) : ""));
        colPayNotes.setCellValueFactory(new PropertyValueFactory<>("notes"));

        paymentsTable.setItems(paymentList);
    }

    @FXML
    public void loadPaymentsAudit() {
        try {
            List<Payment> payments = paymentService.getAllPayments();
            paymentList.setAll(payments);
        } catch (Exception e) {
            AlertUtils.showError("Payments Error", "Could not load simulated payments: " + e.getMessage());
        }
    }

    // ==========================================
    // TAB 8: REPORTS & KPI METRICS
    // ==========================================
    private void setupReportsTable() {
        colRepFlightNo.setCellValueFactory(new PropertyValueFactory<>("flightNumber"));
        colRepAirline.setCellValueFactory(new PropertyValueFactory<>("airline"));
        colRepRoute.setCellValueFactory(new PropertyValueFactory<>("route"));
        colRepBookings.setCellValueFactory(new PropertyValueFactory<>("bookingsCount"));
        colRepPassengers.setCellValueFactory(new PropertyValueFactory<>("passengersCount"));
        colRepRevenue.setCellValueFactory(cellData -> {
            BigDecimal rev = cellData.getValue().getRevenue();
            return new SimpleStringProperty(rev != null ? currencyFormatter.format(rev) : "₹0.00");
        });

        revenueBreakdownTable.setItems(revenueItemsList);
    }

    @FXML
    public void loadRevenueReport() {
        try {
            RevenueReport report = reportService.generateReport();
            statTotalRevenueLabel.setText(currencyFormatter.format(report.getTotalRevenue()));
            statTotalBookingsLabel.setText(String.valueOf(report.getTotalBookings()));
            statConfirmedBookingsLabel.setText(String.valueOf(report.getConfirmedBookings()));
            statCancelledBookingsLabel.setText(String.valueOf(report.getCancelledBookings()));
            statTotalPassengersLabel.setText(String.valueOf(report.getTotalPassengers()));

            revenueItemsList.setAll(report.getFlightBreakdown());
        } catch (Exception e) {
            AlertUtils.showError("Analytics Error", "Failed loading revenue analytics: " + e.getMessage());
        }
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        authService.logout();
        MainApp.showLogin();
    }
}
