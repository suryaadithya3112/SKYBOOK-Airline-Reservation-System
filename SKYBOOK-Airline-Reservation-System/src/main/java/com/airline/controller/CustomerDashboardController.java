package com.airline.controller;

import com.airline.MainApp;
import com.airline.model.*;
import com.airline.service.BookingService;
import com.airline.service.CouponService;
import com.airline.service.FlightService;
import com.airline.util.AlertUtils;
import com.airline.util.AnimationUtils;
import com.airline.util.CurrencyUtils;
import com.airline.util.SessionManager;
import javafx.animation.RotateTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Controller for SKYBOOK 2.0 Customer Portal.
 * Supports Flight Cards, Filter Sidebar, All Scheduled Flights catalog,
 * Tiered Cancellation, Rescheduling, Offers, and E-Tickets.
 */
public class CustomerDashboardController {

    @FXML private Label navPlaneIcon;
    @FXML private Label userGreetingLabel;
    @FXML private TabPane customerTabPane;

    // --- Search & Filter Controls ---
    @FXML private ComboBox<String> sourceComboBox;
    @FXML private ComboBox<String> destinationComboBox;
    @FXML private Button swapAirportsButton;
    @FXML private DatePicker searchDatePicker;
    @FXML private Label resultsHeaderLabel;
    @FXML private ComboBox<String> sortByComboBox;
    @FXML private VBox flightCardsContainer;
    private List<Flight> currentSearchResults = new ArrayList<>();

    // Filter Sidebar Controls
    @FXML private ComboBox<String> filterManufacturerCombo;
    @FXML private ComboBox<String> filterAirlineCombo;
    @FXML private ComboBox<String> filterTimeSlotCombo;
    @FXML private TextField filterMaxPriceField;
    @FXML private CheckBox filterAvailableOnlyCheck;

    // --- All Scheduled Flights Table ---
    @FXML private TableView<Flight> allFlightsTable;
    @FXML private TableColumn<Flight, String> colSchedFlightNo;
    @FXML private TableColumn<Flight, String> colSchedAirline;
    @FXML private TableColumn<Flight, String> colSchedManufacturer;
    @FXML private TableColumn<Flight, String> colSchedModel;
    @FXML private TableColumn<Flight, String> colSchedRoute;
    @FXML private TableColumn<Flight, String> colSchedDeparture;
    @FXML private TableColumn<Flight, String> colSchedArrival;
    @FXML private TableColumn<Flight, String> colSchedDuration;
    @FXML private TableColumn<Flight, Integer> colSchedAvailableSeats;
    @FXML private TableColumn<Flight, String> colSchedPrice;

    // --- Bookings Table & Controls ---
    @FXML private TextField pnrSearchField;
    @FXML private Label bookingsHeaderLabel;
    @FXML private TableView<Booking> bookingsTable;
    @FXML private TableColumn<Booking, String> colPnr;
    @FXML private TableColumn<Booking, String> colBookedFlightNo;
    @FXML private TableColumn<Booking, String> colBookedAirline;
    @FXML private TableColumn<Booking, String> colBookedAircraft;
    @FXML private TableColumn<Booking, String> colBookedRoute;
    @FXML private TableColumn<Booking, String> colTravelDate;
    @FXML private TableColumn<Booking, Integer> colTotalPassengers;
    @FXML private TableColumn<Booking, String> colTotalAmount;
    @FXML private TableColumn<Booking, BookingStatus> colBookingStatus;
    @FXML private TableColumn<Booking, String> colBookingDate;

    @FXML private Button viewPassengersButton;
    @FXML private Button printTicketButton;
    @FXML private Button rescheduleButton;
    @FXML private Button cancelBookingButton;

    // --- Offers Tab ---
    @FXML private FlowPane offersContainer;

    // --- Profile Tab ---
    @FXML private Label profileNameLabel;
    @FXML private Label profileUsernameLabel;
    @FXML private Label profileEmailLabel;
    @FXML private Label profilePhoneLabel;
    @FXML private Label profileRoleLabel;

    private final FlightService flightService = new FlightService();
    private final BookingService bookingService = new BookingService();
    private final CouponService couponService = new CouponService();

    private final ObservableList<Flight> allScheduledList = FXCollections.observableArrayList();
    private final ObservableList<Booking> bookingList = FXCollections.observableArrayList();
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));

    @FXML
    public void initialize() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            userGreetingLabel.setText("👤 " + currentUser.getFullName());
            loadProfileData(currentUser);
        }

        setupScheduledFlightsTable();
        setupBookingsTable();
        loadRouteAndFilterOptions();
        loadOffers();
        AnimationUtils.enableSmoothTabTransitions(customerTabPane);
        AnimationUtils.startGentleFlightFloat(navPlaneIcon);
        if (searchDatePicker != null) {
            searchDatePicker.setValue(LocalDate.now());
        }
        handleSearchFlights();
        handleLoadScheduledFlights();
        handleLoadUserBookings();
    }

    private void loadProfileData(User user) {
        if (profileNameLabel != null) profileNameLabel.setText(user.getFullName());
        if (profileUsernameLabel != null) profileUsernameLabel.setText(user.getUsername());
        if (profileEmailLabel != null) profileEmailLabel.setText(user.getEmail());
        if (profilePhoneLabel != null) profilePhoneLabel.setText(user.getPhone() != null ? user.getPhone() : "Not provided");
        if (profileRoleLabel != null) profileRoleLabel.setText(user.getRole().name());
    }

    private void loadRouteAndFilterOptions() {
        try {
            List<String> sources = flightService.getSources();
            List<String> destinations = flightService.getDestinations();
            if (sourceComboBox != null) sourceComboBox.setItems(FXCollections.observableArrayList(sources));
            if (destinationComboBox != null) destinationComboBox.setItems(FXCollections.observableArrayList(destinations));

            // Load Filter Sidebar Options
            if (filterManufacturerCombo != null) {
                filterManufacturerCombo.setItems(FXCollections.observableArrayList("All Manufacturers", "Airbus", "Boeing"));
                filterManufacturerCombo.setValue("All Manufacturers");
            }
            if (filterAirlineCombo != null) {
                List<String> airlines = flightService.getDistinctAirlines();
                airlines.add(0, "All Airlines");
                filterAirlineCombo.setItems(FXCollections.observableArrayList(airlines));
                filterAirlineCombo.setValue("All Airlines");
            }
            if (filterTimeSlotCombo != null) {
                filterTimeSlotCombo.setItems(FXCollections.observableArrayList(
                        "ANY", "Morning (06:00 - 12:00)", "Afternoon (12:00 - 18:00)",
                        "Evening (18:00 - 24:00)", "Night (00:00 - 06:00)"
                ));
                filterTimeSlotCombo.setValue("ANY");
            }
            if (sortByComboBox != null) {
                sortByComboBox.setItems(FXCollections.observableArrayList(
                        "Earliest Departure",
                        "Lowest Fare",
                        "Highest Fare",
                        "Shortest Duration"
                ));
                sortByComboBox.setValue("Earliest Departure");
                sortByComboBox.valueProperty().addListener((obs, oldV, newV) -> applySortingAndRender());
            }
        } catch (Exception e) {
            System.err.println("Could not load route filters: " + e.getMessage());
        }
    }

    private void setupScheduledFlightsTable() {
        if (allFlightsTable == null) return;

        colSchedFlightNo.setCellValueFactory(new PropertyValueFactory<>("flightNumber"));
        colSchedAirline.setCellValueFactory(new PropertyValueFactory<>("airline"));
        colSchedManufacturer.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAircraftManufacturer()));
        colSchedModel.setCellValueFactory(new PropertyValueFactory<>("aircraftModel"));
        colSchedRoute.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFullRouteDisplay()));
        colSchedDeparture.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFormattedDeparture()));
        colSchedArrival.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFormattedArrival()));
        colSchedDuration.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDurationFormatted()));
        colSchedAvailableSeats.setCellValueFactory(new PropertyValueFactory<>("availableSeats"));

        colSchedPrice.setCellValueFactory(cellData -> {
            BigDecimal price = cellData.getValue().getPrice();
            return new SimpleStringProperty(price != null ? currencyFormatter.format(price) : "₹0.00");
        });

        // Seat color coding
        colSchedAvailableSeats.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer seats, boolean empty) {
                super.updateItem(seats, empty);
                if (empty || seats == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(seats.toString());
                    if (seats <= 10) {
                        setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                    }
                }
            }
        });

        allFlightsTable.setItems(allScheduledList);
    }

    private void setupBookingsTable() {
        if (bookingsTable == null) return;

        colPnr.setCellValueFactory(new PropertyValueFactory<>("pnr"));
        colBookedFlightNo.setCellValueFactory(new PropertyValueFactory<>("flightNumber"));
        colBookedAirline.setCellValueFactory(new PropertyValueFactory<>("airline"));
        colBookedAircraft.setCellValueFactory(cellData -> new SimpleStringProperty("Airbus / Boeing Fleet"));
        colBookedRoute.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRoute()));
        colTravelDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFormattedTravelDate()));
        colTotalPassengers.setCellValueFactory(new PropertyValueFactory<>("totalPassengers"));

        colTotalAmount.setCellValueFactory(cellData -> {
            BigDecimal total = cellData.getValue().getTotalAmount();
            return new SimpleStringProperty(total != null ? currencyFormatter.format(total) : "₹0.00");
        });

        colBookingStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colBookingStatus.setCellFactory(col -> new TableCell<>() {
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

        colBookingDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFormattedBookingDate()));

        bookingsTable.setItems(bookingList);

        bookingsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            boolean hasSelection = selected != null;
            boolean isConfirmed = hasSelection && selected.getStatus() == BookingStatus.CONFIRMED;

            if (viewPassengersButton != null) viewPassengersButton.setDisable(!hasSelection);
            if (printTicketButton != null) printTicketButton.setDisable(!hasSelection);
            if (rescheduleButton != null) rescheduleButton.setDisable(!isConfirmed);
            if (cancelBookingButton != null) cancelBookingButton.setDisable(!isConfirmed);
        });
    }

    @FXML
    public void handleSearchFlights() {
        FlightFilterCriteria criteria = new FlightFilterCriteria();
        if (sourceComboBox != null) criteria.setSource(sourceComboBox.getValue());
        if (destinationComboBox != null) criteria.setDestination(destinationComboBox.getValue());
        if (searchDatePicker != null) criteria.setTravelDate(searchDatePicker.getValue());

        // Apply Sidebar Filters
        if (filterManufacturerCombo != null) {
            String mfg = filterManufacturerCombo.getValue();
            if (mfg != null && !mfg.equalsIgnoreCase("All Manufacturers")) {
                criteria.setManufacturer(mfg);
            }
        }

        if (filterAirlineCombo != null) {
            String airline = filterAirlineCombo.getValue();
            if (airline != null && !airline.equalsIgnoreCase("All Airlines")) {
                criteria.setAirline(airline);
            }
        }

        if (filterTimeSlotCombo != null) {
            String slot = filterTimeSlotCombo.getValue();
            if (slot != null && slot.startsWith("Morning")) criteria.setTimeSlot("MORNING");
            else if (slot != null && slot.startsWith("Afternoon")) criteria.setTimeSlot("AFTERNOON");
            else if (slot != null && slot.startsWith("Evening")) criteria.setTimeSlot("EVENING");
            else if (slot != null && slot.startsWith("Night")) criteria.setTimeSlot("NIGHT");
        }

        if (filterMaxPriceField != null && !filterMaxPriceField.getText().isBlank()) {
            try {
                criteria.setMaxPrice(new BigDecimal(filterMaxPriceField.getText().trim()));
            } catch (Exception ignored) {}
        }

        if (filterAvailableOnlyCheck != null && filterAvailableOnlyCheck.isSelected()) {
            criteria.setMinAvailableSeats(1);
        }

        try {
            currentSearchResults = flightService.searchFlightsAdvanced(criteria);
            applySortingAndRender();
            if (resultsHeaderLabel != null) {
                resultsHeaderLabel.setText("Available Flights (" + currentSearchResults.size() + " flights found)");
            }
        } catch (Exception e) {
            AlertUtils.showError("Search Error", "Could not fetch flights: " + e.getMessage());
        }
    }

    private void applySortingAndRender() {
        if (currentSearchResults == null || currentSearchResults.isEmpty()) {
            renderFlightCards(Collections.emptyList());
            return;
        }

        List<Flight> sorted = new ArrayList<>(currentSearchResults);
        String sortOption = sortByComboBox != null ? sortByComboBox.getValue() : "Earliest Departure";
        if (sortOption == null) sortOption = "Earliest Departure";

        switch (sortOption) {
            case "Lowest Fare":
                sorted.sort(Comparator.comparing(Flight::getPrice, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Flight::getDepartureTime, Comparator.nullsLast(Comparator.naturalOrder())));
                break;
            case "Highest Fare":
                sorted.sort(Comparator.comparing(Flight::getPrice, Comparator.nullsFirst(Comparator.reverseOrder()))
                        .thenComparing(Flight::getDepartureTime, Comparator.nullsLast(Comparator.naturalOrder())));
                break;
            case "Shortest Duration":
                sorted.sort((f1, f2) -> {
                    long d1 = (f1.getDepartureTime() != null && f1.getArrivalTime() != null)
                            ? Duration.between(f1.getDepartureTime(), f1.getArrivalTime()).toMinutes() : Long.MAX_VALUE;
                    long d2 = (f2.getDepartureTime() != null && f2.getArrivalTime() != null)
                            ? Duration.between(f2.getDepartureTime(), f2.getArrivalTime()).toMinutes() : Long.MAX_VALUE;
                    return Long.compare(d1, d2);
                });
                break;
            case "Earliest Departure":
            default:
                sorted.sort(Comparator.comparing(Flight::getDepartureTime, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Flight::getFlightNumber));
                break;
        }

        renderFlightCards(sorted);
    }

    /**
     * Renders modern interactive flight cards inspired by redBus/AbhiBus layout.
     */
    private void renderFlightCards(List<Flight> flights) {
        if (flightCardsContainer == null) return;
        flightCardsContainer.getChildren().clear();

        if (flights.isEmpty()) {
            VBox emptyBox = new VBox(10);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(40));
            Label emptyIcon = new Label("✈");
            emptyIcon.setStyle("-fx-font-size: 36px; -fx-text-fill: #94a3b8;");
            Label emptyTitle = new Label("No operating flights match your selected search & filters.");
            emptyTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #475569;");
            Label emptySub = new Label("Try clearing filters or selecting different departure dates.");
            emptySub.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
            emptyBox.getChildren().addAll(emptyIcon, emptyTitle, emptySub);
            flightCardsContainer.getChildren().add(emptyBox);
            return;
        }

        for (int i = 0; i < flights.size(); i++) {
            Flight f = flights.get(i);
            VBox card = createFlightCardNode(f);
            flightCardsContainer.getChildren().add(card);
            AnimationUtils.fadeAndSlideUp(card, 220, Math.min(i * 35.0, 280.0));
        }
    }

    @FXML
    public void handleSwapAirports() {
        if (sourceComboBox == null || destinationComboBox == null) return;
        String src = sourceComboBox.getValue();
        String dst = destinationComboBox.getValue();
        sourceComboBox.setValue(dst);
        destinationComboBox.setValue(src);

        if (swapAirportsButton != null) {
            RotateTransition rt = new RotateTransition(javafx.util.Duration.millis(220), swapAirportsButton);
            rt.setByAngle(180);
            rt.play();
        }
        handleSearchFlights();
    }

    private VBox createFlightCardNode(Flight f) {
        VBox card = new VBox(12);
        card.getStyleClass().add("flight-card");

        // Row 1: Airline Name + Flight No + Aircraft Model Pill + Status Badge
        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label airlineLbl = new Label("✈ " + f.getAirline());
        airlineLbl.getStyleClass().add("flight-card-airline");

        Label flightNoLbl = new Label(f.getFlightNumber());
        flightNoLbl.getStyleClass().add("flight-card-number");

        Label modelPill = new Label(f.getAircraftModel());
        modelPill.getStyleClass().add("flight-card-model-pill");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label seatsBadge = new Label(f.getAvailableSeats() + " seats left");
        if (f.getAvailableSeats() <= 10) {
            seatsBadge.getStyleClass().addAll("badge-cancelled");
        } else {
            seatsBadge.getStyleClass().addAll("badge-scheduled");
        }

        topRow.getChildren().addAll(airlineLbl, flightNoLbl, modelPill, spacer, seatsBadge);

        // Row 2: Route, Timings, Duration, and Price
        HBox bodyRow = new HBox(20);
        bodyRow.setAlignment(Pos.CENTER_LEFT);

        // Departure Block
        VBox depBox = new VBox(2);
        depBox.setAlignment(Pos.CENTER_LEFT);
        Label depTime = new Label(f.getDepartureTimeOnly());
        depTime.getStyleClass().add("flight-card-time");
        Label depAirport = new Label((f.getSourceAirportCode() != null ? f.getSourceAirportCode() : "---") + " · " + f.getSource());
        depAirport.getStyleClass().add("flight-card-airport-code");
        Label depFullTime = new Label(f.getFormattedDeparture());
        depFullTime.getStyleClass().add("flight-card-city");
        depBox.getChildren().addAll(depTime, depAirport, depFullTime);

        // Journey Arrow & Duration Block (Clean Aviation Timeline)
        VBox journeyBox = new VBox(5);
        journeyBox.setAlignment(Pos.CENTER);
        journeyBox.setPrefWidth(170);
        Label durLabel = new Label(f.getDurationFormatted());
        durLabel.getStyleClass().add("flight-card-duration");

        HBox routeTrack = new HBox(4);
        routeTrack.setAlignment(Pos.CENTER);
        Region startDot = new Region();
        startDot.getStyleClass().add("flight-route-dot");
        Region leftLine = new Region();
        leftLine.getStyleClass().add("flight-route-line");
        HBox.setHgrow(leftLine, Priority.ALWAYS);
        Label planeIcon = new Label("✈");
        planeIcon.setStyle("-fx-font-size: 14px; -fx-text-fill: #2563eb;");
        Region rightLine = new Region();
        rightLine.getStyleClass().add("flight-route-line");
        HBox.setHgrow(rightLine, Priority.ALWAYS);
        Region endDot = new Region();
        endDot.getStyleClass().add("flight-route-dot");
        routeTrack.getChildren().addAll(startDot, leftLine, planeIcon, rightLine, endDot);

        Label nonStop = new Label("Non-Stop Direct");
        nonStop.setStyle("-fx-font-size: 10px; -fx-text-fill: #16a34a; -fx-font-weight: bold;");
        journeyBox.getChildren().addAll(durLabel, routeTrack, nonStop);

        // Arrival Block
        VBox arrBox = new VBox(2);
        arrBox.setAlignment(Pos.CENTER_LEFT);
        HBox arrTimeRow = new HBox(6);
        arrTimeRow.setAlignment(Pos.CENTER_LEFT);
        Label arrTime = new Label(f.getArrivalTimeOnly());
        arrTime.getStyleClass().add("flight-card-time");
        arrTimeRow.getChildren().add(arrTime);
        if (f.getDepartureTime() != null && f.getArrivalTime() != null
                && f.getArrivalTime().toLocalDate().isAfter(f.getDepartureTime().toLocalDate())) {
            Label nextDayBadge = new Label("+1d");
            nextDayBadge.getStyleClass().add("flight-overnight-badge");
            arrTimeRow.getChildren().add(nextDayBadge);
        }
        Label arrAirport = new Label((f.getDestinationAirportCode() != null ? f.getDestinationAirportCode() : "---") + " · " + f.getDestination());
        arrAirport.getStyleClass().add("flight-card-airport-code");
        Label arrFullTime = new Label(f.getFormattedArrival());
        arrFullTime.getStyleClass().add("flight-card-city");
        arrBox.getChildren().addAll(arrTimeRow, arrAirport, arrFullTime);

        Region bodySpacer = new Region();
        HBox.setHgrow(bodySpacer, Priority.ALWAYS);

        // Fare & Action Button
        VBox actionBox = new VBox(4);
        actionBox.setAlignment(Pos.CENTER_RIGHT);
        Label priceLbl = new Label(currencyFormatter.format(f.getPrice()));
        priceLbl.getStyleClass().add("flight-card-price");
        Label perSeat = new Label("per adult passenger");
        perSeat.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748b;");

        Button bookBtn = new Button("Book Now ➔");
        bookBtn.getStyleClass().add("btn-primary");
        bookBtn.setOnAction(e -> openBookingWizard(f));

        actionBox.getChildren().addAll(priceLbl, perSeat, bookBtn);

        bodyRow.getChildren().addAll(depBox, journeyBox, arrBox, bodySpacer, actionBox);
        card.getChildren().addAll(topRow, bodyRow);

        AnimationUtils.attachFlightCardAnimations(card, planeIcon);

        return card;
    }

    private void openBookingWizard(Flight flight) {
        if (flight == null) return;

        // Flight Eligibility Guards
        if (flight.getDepartureTime() != null && flight.getDepartureTime().isBefore(LocalDateTime.now())) {
            AlertUtils.showWarning("Flight Departed", "Flight " + flight.getFlightNumber() + " has already departed and is no longer available for booking.");
            return;
        }
        if (flight.getStatus() == FlightStatus.CANCELLED) {
            AlertUtils.showWarning("Flight Cancelled", "Flight " + flight.getFlightNumber() + " has been cancelled and cannot be booked.");
            return;
        }
        if (flight.getAvailableSeats() <= 0) {
            AlertUtils.showWarning("Flight Fully Booked", "Flight " + flight.getFlightNumber() + " is completely sold out. No seats are available.");
            return;
        }

        try {
            java.net.URL resource = getClass().getResource("/com/airline/views/BookingDialogView.fxml");
            if (resource == null) {
                resource = MainApp.class.getResource("/com/airline/views/BookingDialogView.fxml");
            }
            if (resource == null) {
                throw new IllegalStateException("BookingDialogView.fxml resource not found on classpath");
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            BookingDialogController dialogController = loader.getController();
            dialogController.setFlight(flight);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Reserve Flight - " + flight.getFlightNumber() + " (" + flight.getAircraftModel() + ")");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(MainApp.getPrimaryStage());

            Scene scene = new Scene(root);
            var css = MainApp.class.getResource("/css/styles.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            dialogStage.setScene(scene);
            dialogStage.showAndWait();

            // Refresh data after booking wizard finishes
            handleSearchFlights();
            handleLoadScheduledFlights();
            handleLoadUserBookings();

        } catch (Exception ex) {
            System.err.println("[CustomerDashboardController] Failed to open booking wizard: " + ex.getMessage());
            ex.printStackTrace();
            AlertUtils.showError("Dialog Error", "Could not open booking dialog: " + ex.getMessage());
        }
    }

    @FXML
    public void handleLoadScheduledFlights() {
        try {
            List<Flight> all = flightService.getAllScheduledFlightsWithDetails();
            allScheduledList.setAll(all);
        } catch (Exception e) {
            System.err.println("Could not load scheduled flights: " + e.getMessage());
        }
    }

    @FXML
    public void handleBookSelectedFromTable() {
        if (allFlightsTable == null) return;
        Flight selected = allFlightsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            openBookingWizard(selected);
        } else {
            AlertUtils.showWarning("Select Flight", "Please select a flight row to book.");
        }
    }

    @FXML
    public void handleResetFilters() {
        if (sourceComboBox != null) sourceComboBox.setValue(null);
        if (destinationComboBox != null) destinationComboBox.setValue(null);
        if (searchDatePicker != null) searchDatePicker.setValue(null);
        if (filterManufacturerCombo != null) filterManufacturerCombo.setValue("All Manufacturers");
        if (filterAirlineCombo != null) filterAirlineCombo.setValue("All Airlines");
        if (filterTimeSlotCombo != null) filterTimeSlotCombo.setValue("ANY");
        if (filterMaxPriceField != null) filterMaxPriceField.clear();
        if (filterAvailableOnlyCheck != null) filterAvailableOnlyCheck.setSelected(false);

        handleSearchFlights();
    }

    @FXML
    public void handleLoadUserBookings() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) return;

        try {
            List<Booking> bookings = bookingService.getUserBookings(currentUser.getId());
            bookingList.setAll(bookings);
            if (bookingsHeaderLabel != null) {
                bookingsHeaderLabel.setText("My Reservations (" + bookings.size() + ")");
            }
        } catch (Exception e) {
            AlertUtils.showError("Load Error", "Could not fetch bookings: " + e.getMessage());
        }
    }

    @FXML
    public void handleLookupPNR() {
        String pnr = pnrSearchField.getText();
        if (pnr == null || pnr.trim().isEmpty()) {
            AlertUtils.showWarning("Input Required", "Please enter a 6-character PNR code.");
            return;
        }

        try {
            Booking booking = bookingService.getBookingByPNR(pnr.trim());
            if (booking == null) {
                AlertUtils.showInfo("Not Found", "No reservation found with PNR: " + pnr.trim().toUpperCase());
            } else {
                bookingList.setAll(List.of(booking));
                if (bookingsHeaderLabel != null) {
                    bookingsHeaderLabel.setText("Search Result for PNR: " + booking.getPnr());
                }
            }
        } catch (Exception e) {
            AlertUtils.showError("Lookup Error", e.getMessage());
        }
    }

    @FXML
    public void handleViewPassengers() {
        Booking selected = bookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("Reservation PNR: ").append(selected.getPnr()).append("\n");
        sb.append("Flight: ").append(selected.getFlightNumber()).append(" (").append(selected.getAirline()).append(")\n");
        sb.append("Route: ").append(selected.getRoute()).append("\n");
        sb.append("Travel Date: ").append(selected.getFormattedTravelDate()).append("\n\n");
        sb.append("Passenger Manifest:\n");
        sb.append("--------------------------------------------------\n");

        List<Passenger> passengers = selected.getPassengers();
        if (passengers == null || passengers.isEmpty()) {
            sb.append("No individual passenger records loaded.");
        } else {
            for (int i = 0; i < passengers.size(); i++) {
                Passenger p = passengers.get(i);
                sb.append(i + 1).append(". ")
                        .append(p.getName()).append(" (Age: ").append(p.getAge()).append(", ")
                        .append(p.getGender()).append(")")
                        .append(" | Seat: ").append(p.getSeatNumber() != null ? p.getSeatNumber() : "Assigned at Check-In")
                        .append(" | ID: ").append(p.getIdProof() != null ? p.getIdProof() : "N/A")
                        .append("\n");
            }
        }

        AlertUtils.showInfo("Passenger Manifest - " + selected.getPnr(), sb.toString());
    }

    @FXML
    public void handleCancelBooking() {
        Booking selected = bookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) return;

        if (selected.getStatus() == BookingStatus.COMPLETED || selected.isCompleted()) {
            AlertUtils.showWarning("Cancellation Not Permitted",
                    "Cannot cancel booking: Flight departure time has already passed and the journey is COMPLETED.");
            return;
        }
        if (selected.getStatus() == BookingStatus.CANCELLED) {
            AlertUtils.showWarning("Cancellation Not Permitted",
                    "This booking is already CANCELLED.");
            return;
        }

        try {
            CancellationQuote quote = bookingService.getCancelQuote(selected.getPnr());

            String message = String.format(
                    "Are you sure you want to cancel booking %s?\n\n" +
                    "• Original Booking Amount: %s\n" +
                    "• Cancellation Charge: %s (%d%% fee)\n" +
                    "• Simulated Refund Amount: %s\n\n" +
                    "Policy Tier: %s\n\n" +
                    "Note: This is a simulated environment. The reserved seats will be restored to flight inventory.",
                    selected.getPnr(),
                    currencyFormatter.format(quote.getOriginalAmount()),
                    currencyFormatter.format(quote.getCancellationFee()),
                    (int)((1.0 - quote.getRefundPercentage()) * 100),
                    currencyFormatter.format(quote.getRefundAmount()),
                    quote.getPolicyDescription()
            );

            boolean confirmed = AlertUtils.showConfirmation("Confirm Cancellation & Refund", message);
            if (confirmed) {
                CancellationRecord record = bookingService.cancelBookingWithPolicy(
                        selected.getPnr(), currentUser.getId(), false, "Customer Online Cancellation");

                AlertUtils.showInfo("Cancellation Successful",
                        "Booking " + selected.getPnr() + " has been cancelled.\n" +
                        "Simulated refund of " + currencyFormatter.format(record.getRefundAmount()) +
                        " has been processed to your original payment method.");

                handleLoadUserBookings();
                handleLoadScheduledFlights();
            }

        } catch (Exception e) {
            AlertUtils.showError("Cancellation Failed", e.getMessage());
        }
    }

    @FXML
    public void handleReschedule() {
        Booking selected = bookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) return;

        if (selected.getStatus() == BookingStatus.COMPLETED || selected.isCompleted()) {
            AlertUtils.showWarning("Reschedule Not Permitted",
                    "Cannot reschedule booking: Flight departure time has already passed and the journey is COMPLETED.");
            return;
        }
        if (selected.getStatus() == BookingStatus.CANCELLED) {
            AlertUtils.showWarning("Reschedule Not Permitted",
                    "Cannot reschedule a CANCELLED booking.");
            return;
        }

        try {
            List<Flight> alternativeFlights = flightService.getAlternativeFlightsForReschedule(
                    selected.getFlightId(), selected.getTotalPassengers());

            if (alternativeFlights.isEmpty()) {
                AlertUtils.showWarning("No Alternative Flights", "No alternative flights are currently available for this route.");
                return;
            }

            Dialog<Flight> dialog = new Dialog<>();
            dialog.setTitle("Reschedule Flight - " + selected.getPnr());
            dialog.setHeaderText("Select an alternative flight on the same route (" + selected.getRoute() + ") for " + selected.getTotalPassengers() + " passenger(s):");

            // Setup action buttons
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            // Construct clean horizontal layout
            Label targetFlightLabel = new Label("Target Flight:");
            targetFlightLabel.setWrapText(false);
            targetFlightLabel.setMinWidth(Region.USE_PREF_SIZE);
            targetFlightLabel.setPrefWidth(95);
            targetFlightLabel.setStyle("-fx-font-weight: 700; -fx-text-fill: #334155;");

            ComboBox<Flight> flightComboBox = new ComboBox<>(FXCollections.observableArrayList(alternativeFlights));
            flightComboBox.getSelectionModel().select(0);
            flightComboBox.setPrefWidth(580);
            flightComboBox.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(flightComboBox, Priority.ALWAYS);

            HBox contentBox = new HBox(12, targetFlightLabel, flightComboBox);
            contentBox.setAlignment(Pos.CENTER_LEFT);
            contentBox.setPadding(new Insets(16, 20, 16, 20));

            dialog.getDialogPane().setContent(contentBox);
            dialog.getDialogPane().setPrefWidth(740);
            dialog.setResizable(true);

            if (customerTabPane != null && customerTabPane.getScene() != null) {
                dialog.getDialogPane().getStylesheets().addAll(customerTabPane.getScene().getStylesheets());
            }

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == ButtonType.OK) {
                    return flightComboBox.getValue();
                }
                return null;
            });

            Optional<Flight> result = dialog.showAndWait();
            if (result.isPresent()) {
                Flight newFlight = result.get();
                ReschedulingQuote quote = bookingService.getRescheduleQuote(selected.getPnr(), newFlight.getId());

                String diffMessage;
                if (quote.isAdditionalPaymentRequired()) {
                    diffMessage = "Additional simulated payment required: " + currencyFormatter.format(quote.getFareDifference());
                } else if (quote.isRefundDue()) {
                    diffMessage = "Simulated refund due to you: " + currencyFormatter.format(quote.getFareDifference().abs());
                } else {
                    diffMessage = "No fare difference. 1-to-1 transfer.";
                }

                String confirmPrompt = String.format(
                        "Reschedule Confirmation for PNR %s:\n\n" +
                        "• Current Flight: %s (%s)\n" +
                        "• New Target Flight: %s (%s)\n" +
                        "• Previous Total: %s\n" +
                        "• New Total: %s\n\n" +
                        "%s\n\nProceed with rescheduling?",
                        selected.getPnr(),
                        selected.getFlightNumber(), selected.getRoute(),
                        newFlight.getFlightNumber(), newFlight.getFullRouteDisplay(),
                        currencyFormatter.format(quote.getOldTotalFare()),
                        currencyFormatter.format(quote.getNewTotalFare()),
                        diffMessage
                );

                if (AlertUtils.showConfirmation("Confirm Flight Rescheduling", confirmPrompt)) {
                    bookingService.rescheduleBooking(
                            selected.getPnr(), currentUser.getId(), false, newFlight.getId(), newFlight.getDepartureTime().toLocalDate());

                    AlertUtils.showInfo("Rescheduled Successfully",
                            "Reservation " + selected.getPnr() + " successfully rescheduled to " +
                            newFlight.getFlightNumber() + " (" + newFlight.getAircraftModel() + ").");

                    handleLoadUserBookings();
                    handleLoadScheduledFlights();
                }
            }

        } catch (Exception e) {
            AlertUtils.showError("Rescheduling Error", e.getMessage());
        }
    }

    @FXML
    public void handlePrintTicket() {
        Booking selected = bookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        StringBuilder ticket = new StringBuilder();
        ticket.append("========================================================================\n");
        ticket.append("                    ✈ SKYBOOK AIRLINES - E-TICKET / BOARDING PASS      \n");
        ticket.append("========================================================================\n");
        ticket.append("PNR CODE:         ").append(selected.getPnr()).append("                 BOOKING STATUS: ").append(selected.getStatus()).append("\n");
        ticket.append("PRIMARY GUEST:    ").append(selected.getUserName() != null ? selected.getUserName() : "Customer").append("\n");
        ticket.append("------------------------------------------------------------------------\n");
        ticket.append("FLIGHT NUMBER:    ").append(selected.getFlightNumber()).append("                 AIRLINE: ").append(selected.getAirline()).append("\n");
        ticket.append("ROUTE:            ").append(selected.getRoute()).append("\n");
        ticket.append("TRAVEL DATE:      ").append(selected.getFormattedTravelDate()).append("\n");
        ticket.append("TOTAL PASSENGERS: ").append(selected.getTotalPassengers()).append(" seat(s)\n");
        ticket.append("TOTAL FARE PAID:  ").append(currencyFormatter.format(selected.getTotalAmount())).append(" (PAID - SIMULATED GATEWAY)\n");
        ticket.append("------------------------------------------------------------------------\n");
        ticket.append("PASSENGERS & SEAT ASSIGNMENTS:\n");

        if (selected.getPassengers() != null && !selected.getPassengers().isEmpty()) {
            for (int i = 0; i < selected.getPassengers().size(); i++) {
                Passenger p = selected.getPassengers().get(i);
                ticket.append("  ").append(i + 1).append(". ").append(p.getName())
                        .append(" | Seat: ").append(p.getSeatNumber() != null ? p.getSeatNumber() : "AUTO-ASSIGNED")
                        .append(" | ID: ").append(p.getIdProof() != null ? p.getIdProof() : "VERIFIED")
                        .append("\n");
            }
        } else {
            ticket.append("  Confirmed traveler manifest recorded in database.\n");
        }

        ticket.append("------------------------------------------------------------------------\n");
        ticket.append("IMPORTANT PASSENGER INFORMATION:\n");
        ticket.append("• Please arrive at the airport at least 2 hours before scheduled departure.\n");
        ticket.append("• Carry a valid government ID or passport matching traveler credentials.\n");
        ticket.append("• Demonstration ticket generated via SKYBOOK Enterprise 2.0.\n");
        ticket.append("========================================================================\n");

        AlertUtils.showInfo("E-Ticket & Boarding Pass - " + selected.getPnr(), ticket.toString());
    }

    private void loadOffers() {
        if (offersContainer == null) return;
        offersContainer.getChildren().clear();

        try {
            List<Coupon> coupons = couponService.getActiveCoupons();
            for (Coupon c : coupons) {
                VBox card = new VBox(8);
                card.getStyleClass().add("coupon-card");
                card.setPrefWidth(300);

                Label codePill = new Label(c.getCouponCode());
                codePill.getStyleClass().add("coupon-code-pill");

                Label discLbl = new Label(c.getFormattedDiscount());
                discLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: 800; -fx-text-fill: #15803d;");

                Label descLbl = new Label(c.getDescription());
                descLbl.setWrapText(true);
                descLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

                Label minSpendLbl = new Label("Min Spend: " + CurrencyUtils.format(c.getMinimumBookingAmount()));
                minSpendLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b; -fx-font-weight: 600;");

                Label validityLbl = new Label("Valid until: " + c.getValidUntil());
                validityLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8;");

                card.getChildren().addAll(codePill, discLbl, descLbl, minSpendLbl, validityLbl);
                offersContainer.getChildren().add(card);
                AnimationUtils.attachHoverLift(card);
                AnimationUtils.fadeAndSlideUp(card, 220, 40);
            }
        } catch (Exception e) {
            System.err.println("Could not load offers: " + e.getMessage());
        }
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        SessionManager.clearSession();
        MainApp.showLogin();
    }
}
