package com.alarmclock.ui;

import com.alarmclock.model.CustomAlarm;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * A custom ListCell that displays a CustomAlarm as a beautiful modern card
 * containing formatted time, message, voice file badge, and a delete button.
 */
public class AlarmCardCell extends ListCell<CustomAlarm> {
    private final HBox cardContent;
    private final Label timeLabel;
    private final Label dateLabel;
    private final Label messageLabel;
    private final Label voiceBadge;
    private final Button deleteButton;
    
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public AlarmCardCell(Consumer<CustomAlarm> onDeleteHandler) {
        super();
        
        // Define UI components for the card
        cardContent = new HBox();
        cardContent.getStyleClass().add("alarm-card");
        cardContent.setPadding(new Insets(12, 16, 12, 16));
        cardContent.setAlignment(Pos.CENTER_LEFT);
        cardContent.setSpacing(16);

        // Time and Date column (Left)
        VBox dateTimeContainer = new VBox(2);
        dateTimeContainer.setAlignment(Pos.CENTER_LEFT);
        dateTimeContainer.setPrefWidth(100);
        
        timeLabel = new Label();
        timeLabel.getStyleClass().add("alarm-card-time");
        
        dateLabel = new Label();
        dateLabel.getStyleClass().add("alarm-card-date");
        
        dateTimeContainer.getChildren().addAll(timeLabel, dateLabel);

        // Message and Voice File Details (Center)
        VBox detailsContainer = new VBox(4);
        detailsContainer.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(detailsContainer, Priority.ALWAYS);
        
        messageLabel = new Label();
        messageLabel.getStyleClass().add("alarm-card-message");
        messageLabel.setWrapText(true);
        
        voiceBadge = new Label();
        voiceBadge.getStyleClass().add("alarm-card-voice-badge");
        
        detailsContainer.getChildren().addAll(messageLabel, voiceBadge);

        // Delete Button (Right)
        deleteButton = new Button("Delete");
        deleteButton.getStyleClass().add("alarm-card-delete-btn");
        deleteButton.setOnAction(event -> {
            CustomAlarm alarm = getItem();
            if (alarm != null && onDeleteHandler != null) {
                onDeleteHandler.accept(alarm);
            }
        });

        cardContent.getChildren().addAll(dateTimeContainer, detailsContainer, deleteButton);
    }

    @Override
    protected void updateItem(CustomAlarm alarm, boolean empty) {
        super.updateItem(alarm, empty);

        if (empty || alarm == null) {
            setGraphic(null);
            getStyleClass().remove("alarm-cell-active");
        } else {
            // Bind model properties to cell UI components
            timeLabel.setText(alarm.getAlarmDateTime().format(TIME_FORMATTER));
            dateLabel.setText(alarm.getAlarmDateTime().format(DATE_FORMATTER));
            
            // Set message or default helper
            String msg = alarm.getTextMessage();
            if (msg == null || msg.trim().isEmpty()) {
                messageLabel.setText("No message set");
                messageLabel.setStyle("-fx-font-style: italic; -fx-opacity: 0.6;");
            } else {
                messageLabel.setText(msg);
                messageLabel.setStyle(""); // reset style
            }
            
            // Voice file details
            String voicePath = alarm.getVoiceFilePath();
            if (voicePath != null && !voicePath.trim().isEmpty()) {
                File file = new File(voicePath);
                voiceBadge.setText("🎵 Voice: " + file.getName());
                voiceBadge.setVisible(true);
                voiceBadge.setManaged(true);
            } else {
                voiceBadge.setVisible(false);
                voiceBadge.setManaged(false);
            }

            setGraphic(cardContent);
            getStyleClass().add("alarm-cell-active");
        }
    }
}
