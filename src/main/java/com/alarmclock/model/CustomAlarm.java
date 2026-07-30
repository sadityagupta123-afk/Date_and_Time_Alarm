package com.alarmclock.model;

import java.time.LocalDateTime;

/**
 * Model class representing a custom alarm with a date-time, text message,
 * voice file notification path, and triggered state.
 */
public class CustomAlarm {
    private LocalDateTime alarmDateTime;
    private String textMessage;
    private String voiceFilePath;
    private boolean isTriggered;

    public CustomAlarm(LocalDateTime alarmDateTime, String textMessage, String voiceFilePath) {
        this.alarmDateTime = alarmDateTime;
        this.textMessage = textMessage;
        this.voiceFilePath = voiceFilePath;
        this.isTriggered = false;
    }

    public LocalDateTime getAlarmDateTime() {
        return alarmDateTime;
    }

    public void setAlarmDateTime(LocalDateTime alarmDateTime) {
        this.alarmDateTime = alarmDateTime;
    }

    public String getTextMessage() {
        return textMessage;
    }

    public void setTextMessage(String textMessage) {
        this.textMessage = textMessage;
    }

    public String getVoiceFilePath() {
        return voiceFilePath;
    }

    public void setVoiceFilePath(String voiceFilePath) {
        this.voiceFilePath = voiceFilePath;
    }

    public boolean isTriggered() {
        return isTriggered;
    }

    public void setTriggered(boolean triggered) {
        isTriggered = triggered;
    }

    public void markAsTriggered() {
        this.isTriggered = true;
    }

    @Override
    public String toString() {
        return String.format("Alarm at %s - Message: %s", alarmDateTime, textMessage);
    }
}
