package com.alarmclock;

import com.alarmclock.model.CustomAlarm;
import com.alarmclock.ui.AlarmCardCell;
import com.alarmclock.util.SoundPlayer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Main application class for the Desktop Alarm Clock.
 * Sets up the UI, handles user input, schedules alarms on a background thread,
 * and launches custom alert modals and voice notifications when triggered.
 */
public class AlarmClockApp extends Application {

    private final ObservableList<CustomAlarm> alarmsList = FXCollections.observableArrayList();
    private ScheduledExecutorService scheduler;
    private final SoundPlayer soundPlayer = new SoundPlayer();
    
    // UI controls
    private DatePicker datePicker;
    private Spinner<Integer> hourSpinner;
    private Spinner<Integer> minuteSpinner;
    private TextField messageField;
    private File selectedVoiceFile;
    private Label voiceFileLabel;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Aether Alarms - Custom Desktop Alarm Clock");
        
        // Root container
        VBox root = new VBox(20);
        root.setPadding(new Insets(24));
        root.getStyleClass().add("root");

        // Header Section
        VBox header = new VBox(4);
        Label titleLabel = new Label("AETHER ALARMS");
        titleLabel.getStyleClass().add("header-title");
        Label subtitleLabel = new Label("Set custom date reminders with personalized voice recordings");
        subtitleLabel.getStyleClass().add("header-subtitle");
        header.getChildren().addAll(titleLabel, subtitleLabel);

        // Content split pane
        GridPane mainGrid = new GridPane();
        mainGrid.setHgap(20);
        mainGrid.setVgap(20);
        VBox.setVgrow(mainGrid, Priority.ALWAYS);

        // Define column widths (Form occupies ~45%, List occupies ~55%)
        ColumnConstraints formColumn = new ColumnConstraints();
        formColumn.setPercentWidth(45);
        ColumnConstraints listColumn = new ColumnConstraints();
        listColumn.setPercentWidth(55);
        mainGrid.getColumnConstraints().addAll(formColumn, listColumn);

        // Left Panel: Alarm Form Card
        VBox formPanel = createAlarmFormCard(primaryStage);
        mainGrid.add(formPanel, 0, 0);

        // Right Panel: Alarms List Card
        VBox listPanel = createAlarmsListCard();
        mainGrid.add(listPanel, 1, 0);

        root.getChildren().addAll(header, mainGrid);

        // Setup scene
        Scene scene = new Scene(root, 880, 580);
        
        // Load stylesheet
        String cssPath = getClass().getResource("/styles.css").toExternalForm();
        scene.getStylesheets().add(cssPath);

        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        // Start background scheduler
        startAlarmScheduler();
    }

    /**
     * Creates the form panel to schedule new alarms.
     */
    private VBox createAlarmFormCard(Stage parentStage) {
        VBox formCard = new VBox(15);
        formCard.setPadding(new Insets(20));
        formCard.getStyleClass().add("panel-card");

        Label formTitle = new Label("Schedule New Alarm");
        formTitle.getStyleClass().add("panel-title");
        formTitle.setMaxWidth(Double.MAX_VALUE);

        // Date selector
        VBox dateBox = new VBox(5);
        Label dateLabel = new Label("SELECT DATE");
        dateLabel.getStyleClass().add("form-label");
        datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        dateBox.getChildren().addAll(dateLabel, datePicker);

        // Time selector (Hours & Minutes)
        VBox timeBox = new VBox(5);
        Label timeLabel = new Label("SELECT TIME");
        timeLabel.getStyleClass().add("form-label");
        
        HBox timeSpinners = new HBox(10);
        timeSpinners.setAlignment(Pos.CENTER_LEFT);
        
        hourSpinner = new Spinner<>(0, 23, LocalTime.now().getHour());
        hourSpinner.setEditable(true);
        hourSpinner.getStyleClass().add("spinner");
        hourSpinner.setPrefWidth(90);
        
        Label colonLabel = new Label(":");
        colonLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
        
        minuteSpinner = new Spinner<>(0, 59, LocalTime.now().getMinute());
        minuteSpinner.setEditable(true);
        minuteSpinner.getStyleClass().add("spinner");
        minuteSpinner.setPrefWidth(90);
        
        timeSpinners.getChildren().addAll(hourSpinner, colonLabel, minuteSpinner);
        timeBox.getChildren().addAll(timeLabel, timeSpinners);

        // Text Message field
        VBox messageBox = new VBox(5);
        Label messageLabel = new Label("REMINDER TEXT MESSAGE");
        messageLabel.getStyleClass().add("form-label");
        messageField = new TextField();
        messageField.setPromptText("Enter your task details (e.g. Gift for Dad's birthday)");
        messageField.getStyleClass().add("text-field");
        messageBox.getChildren().addAll(messageLabel, messageField);

        // Voice File selector
        VBox voiceBox = new VBox(5);
        Label voiceLabel = new Label("VOICE NOTIFICATION (.WAV)");
        voiceLabel.getStyleClass().add("form-label");
        
        HBox voiceSelectorBox = new HBox(10);
        voiceSelectorBox.setAlignment(Pos.CENTER_LEFT);
        
        Button selectVoiceBtn = new Button("Choose WAV File");
        selectVoiceBtn.getStyleClass().add("btn-secondary");
        selectVoiceBtn.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Audio File (.wav)");
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio Files (*.wav)", "*.wav")
            );
            File file = fileChooser.showOpenDialog(parentStage);
            if (file != null) {
                selectedVoiceFile = file;
                voiceFileLabel.setText(file.getName());
                voiceFileLabel.setStyle("-fx-text-fill: #55efc4;"); // Accent color for active choice
            }
        });

        voiceFileLabel = new Label("No voice message selected");
        voiceFileLabel.getStyleClass().add("header-subtitle");
        voiceFileLabel.setStyle("-fx-text-fill: #6e6e7d;");
        HBox.setHgrow(voiceFileLabel, Priority.ALWAYS);
        
        voiceSelectorBox.getChildren().addAll(selectVoiceBtn, voiceFileLabel);
        voiceBox.getChildren().addAll(voiceLabel, voiceSelectorBox);

        // Set Alarm Button
        Button setAlarmBtn = new Button("Set Alarm");
        setAlarmBtn.getStyleClass().add("btn-primary");
        setAlarmBtn.setMaxWidth(Double.MAX_VALUE);
        setAlarmBtn.setPadding(new Insets(10));
        setAlarmBtn.setOnAction(event -> handleSetAlarm());

        formCard.getChildren().addAll(formTitle, dateBox, timeBox, messageBox, voiceBox, setAlarmBtn);
        return formCard;
    }

    /**
     * Creates the list panel to display upcoming alarms.
     */
    private VBox createAlarmsListCard() {
        VBox listCard = new VBox(15);
        listCard.setPadding(new Insets(20));
        listCard.getStyleClass().add("panel-card");
        VBox.setVgrow(listCard, Priority.ALWAYS);

        Label listTitle = new Label("Active Alarms");
        listTitle.getStyleClass().add("panel-title");
        listTitle.setMaxWidth(Double.MAX_VALUE);

        ListView<CustomAlarm> alarmsListView = new ListView<>(alarmsList);
        alarmsListView.getStyleClass().add("list-view");
        VBox.setVgrow(alarmsListView, Priority.ALWAYS);

        // Bind our custom card layout cells to the list view
        alarmsListView.setCellFactory(listView -> new AlarmCardCell(alarm -> {
            alarmsList.remove(alarm);
        }));

        listCard.getChildren().addAll(listTitle, alarmsListView);
        return listCard;
    }

    /**
     * Handles inputs validation and creation of a new Alarm.
     */
    private void handleSetAlarm() {
        LocalDate date = datePicker.getValue();
        Integer hour = hourSpinner.getValue();
        Integer minute = minuteSpinner.getValue();
        String message = messageField.getText();

        if (date == null) {
            showAlert(Alert.AlertType.ERROR, "Invalid Date", "Please select a date for the alarm.");
            return;
        }

        if (hour == null || minute == null) {
            showAlert(Alert.AlertType.ERROR, "Invalid Time", "Please select a valid time.");
            return;
        }

        // Check if a voice file has been chosen
        if (selectedVoiceFile == null) {
            showAlert(Alert.AlertType.ERROR, "Audio Missing", "Please select a custom .wav voice notification file.");
            return;
        }

        LocalDateTime alarmTime = LocalDateTime.of(date, LocalTime.of(hour, minute, 0));
        
        // Ensure alarm is in the future
        if (alarmTime.isBefore(LocalDateTime.now())) {
            showAlert(Alert.AlertType.WARNING, "Past Time", "The selected time is in the past. Please set a future alarm.");
            return;
        }

        // Create new CustomAlarm
        CustomAlarm alarm = new CustomAlarm(alarmTime, message, selectedVoiceFile.getAbsolutePath());
        
        // Add to view list
        alarmsList.add(alarm);
        
        // Sort list so earliest alarm is displayed first
        alarmsList.sort((a1, a2) -> a1.getAlarmDateTime().compareTo(a2.getAlarmDateTime()));

        // Clear fields
        messageField.clear();
        selectedVoiceFile = null;
        voiceFileLabel.setText("No voice message selected");
        voiceFileLabel.setStyle("-fx-text-fill: #6e6e7d;");
        
        showAlert(Alert.AlertType.INFORMATION, "Alarm Set Successfully", 
            String.format("Alarm set for %s at %02d:%02d.", date.format(DateTimeFormatter.ofPattern("dd MMM yyyy")), hour, minute));
    }

    /**
     * Standard Alert Helper
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        
        // Style alert dialog slightly to match dark theme
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        dialogPane.getStyleClass().add("root");
        
        alert.showAndWait();
    }

    /**
     * Starts background scheduler which checks every second for triggered alarms
     */
    private void startAlarmScheduler() {
        scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread t = new Thread(runnable, "AlarmSchedulerThread");
            t.setDaemon(true);
            return t;
        });

        scheduler.scheduleAtFixedRate(() -> {
            LocalDateTime now = LocalDateTime.now();
            List<CustomAlarm> triggeredAlarms = new ArrayList<>();

            // Identify alarms to trigger
            for (CustomAlarm alarm : alarmsList) {
                if (!alarm.isTriggered() && (now.isAfter(alarm.getAlarmDateTime()) || now.isEqual(alarm.getAlarmDateTime()))) {
                    alarm.markAsTriggered();
                    triggeredAlarms.add(alarm);
                }
            }

            // Trigger action on the UI thread
            if (!triggeredAlarms.isEmpty()) {
                Platform.runLater(() -> {
                    for (CustomAlarm alarm : triggeredAlarms) {
                        alarmsList.remove(alarm); // Remove from upcoming list
                        triggerAlarmAction(alarm);
                    }
                });
            }
        }, 0, 1, TimeUnit.SECONDS);
    }

    /**
     * Executes the actual alarm event: plays custom WAV audio and displays the screen popup modal.
     */
    private void triggerAlarmAction(CustomAlarm alarm) {
        // 1. Play Voice Notification
        soundPlayer.play(alarm.getVoiceFilePath());

        // 2. Open Custom Beautiful Alert Popup Modal
        Stage popupStage = new Stage();
        popupStage.initStyle(StageStyle.UNDECORATED); // clean borderless modal
        popupStage.initModality(Modality.APPLICATION_MODAL); // forces completion before returning
        
        VBox popupContainer = new VBox(20);
        popupContainer.setAlignment(Pos.CENTER);
        popupContainer.getStyleClass().add("popup-container");
        popupContainer.setMinWidth(480);
        popupContainer.setMinHeight(300);

        Label alarmIcon = new Label("🔔");
        alarmIcon.getStyleClass().add("popup-icon");

        Label popupTitle = new Label("ALARM REMINDER");
        popupTitle.getStyleClass().add("popup-title");

        String formattedTime = alarm.getAlarmDateTime().format(DateTimeFormatter.ofPattern("hh:mm a, dd MMM yyyy"));
        Label timeBadge = new Label(formattedTime);
        timeBadge.getStyleClass().add("popup-time-badge");

        Label msgLabel = new Label(alarm.getTextMessage());
        msgLabel.getStyleClass().add("popup-msg");
        msgLabel.setWrapText(true);
        msgLabel.setMaxWidth(400);

        File voiceFile = new File(alarm.getVoiceFilePath());
        Label voiceFileStatus = new Label("Playing voice memo: " + voiceFile.getName());
        voiceFileStatus.getStyleClass().add("popup-voice-status");

        Button dismissBtn = new Button("DISMISS ALARM");
        dismissBtn.getStyleClass().add("popup-dismiss-btn");
        dismissBtn.setOnAction(event -> {
            soundPlayer.stop(); // Stop audio playback
            popupStage.close(); // Close alert popup
        });

        popupContainer.getChildren().addAll(alarmIcon, popupTitle, timeBadge, msgLabel, voiceFileStatus, dismissBtn);

        Scene scene = new Scene(popupContainer);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        
        popupStage.setScene(scene);
        
        // Stop audio if window is closed forcefully
        popupStage.setOnCloseRequest(event -> soundPlayer.stop());
        
        popupStage.show();
    }

    @Override
    public void stop() throws Exception {
        // Shutdown resources cleanly on application exit
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        soundPlayer.stop();
        super.stop();
    }
}
