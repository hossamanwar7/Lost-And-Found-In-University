package gui.components;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class UIStyles {

    // COLORS
    public static final String PRIMARY_COLOR = "#6366F1";
    public static final String PRIMARY_HOVER = "#4F46E5";

    public static final String DARK_COLOR = "#1E1B4B";

    public static final String BACKGROUND_COLOR = "#F5F3FF";
    public static final String CARD_COLOR = "#FFFFFF";

    public static final String TEXT_COLOR = "#312E81";
    public static final String SECONDARY_TEXT = "#71717A";

    public static final String BORDER_COLOR = "#E4E4E7";

    public static final String SUCCESS_COLOR = "#16A34A";
    public static final String DANGER_COLOR = "#DC2626";
    public static final String WARNING_COLOR = "#F59E0B";

    // SIZES
    public static final double SIDEBAR_WIDTH = 220;
    public static final double BUTTON_HEIGHT = 43;
    public static final double FIELD_HEIGHT = 44;

    public static final double PAGE_PADDING = 25;
    public static final double CARD_PADDING = 20;

    private UIStyles() {
    }

    // TEXT FIELD
    public static void styleField(TextField field) {

        field.setPrefHeight(FIELD_HEIGHT);
        field.setMaxWidth(Double.MAX_VALUE);

        field.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-border-color: " + BORDER_COLOR + ";" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + TEXT_COLOR + ";" +
                        "-fx-prompt-text-fill: #A1A1AA;" +
                        "-fx-padding: 10 12;"
        );
    }

    // TEXT AREA
    public static void styleTextArea(TextArea area) {

        area.setPrefRowCount(4);
        area.setWrapText(true);
        area.setMaxWidth(Double.MAX_VALUE);

        area.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-control-inner-background: #FFFFFF;" +
                        "-fx-border-color: " + BORDER_COLOR + ";" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + TEXT_COLOR + ";" +
                        "-fx-padding: 8;"
        );
    }

    // PRIMARY BUTTON
    public static void styleButton(Button button) {

        button.setPrefHeight(BUTTON_HEIGHT);
        button.setMaxWidth(350);

        button.setStyle(
                "-fx-background-color: " + PRIMARY_COLOR + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 18;" +
                        "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(event -> {
            button.setStyle(
                    "-fx-background-color: " + PRIMARY_HOVER + ";" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 8;" +
                            "-fx-padding: 10 18;" +
                            "-fx-cursor: hand;"
            );
        });

        button.setOnMouseExited(event -> {
            button.setStyle(
                    "-fx-background-color: " + PRIMARY_COLOR + ";" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 8;" +
                            "-fx-padding: 10 18;" +
                            "-fx-cursor: hand;"
            );
        });
    }

    // SIDEBAR BUTTON
    public static void styleSidebarButton(Button button) {

        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(BUTTON_HEIGHT);
        button.setMinHeight(BUTTON_HEIGHT);
        button.setAlignment(Pos.CENTER_LEFT);

        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #E0E7FF;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10 12;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(event -> {
            button.setStyle(
                    "-fx-background-color: #37336D;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 13px;" +
                            "-fx-padding: 10 12;" +
                            "-fx-background-radius: 8;" +
                            "-fx-cursor: hand;"
            );
        });

        button.setOnMouseExited(event -> {
            button.setStyle(
                    "-fx-background-color: transparent;" +
                            "-fx-text-fill: #E0E7FF;" +
                            "-fx-font-size: 13px;" +
                            "-fx-padding: 10 12;" +
                            "-fx-background-radius: 8;" +
                            "-fx-cursor: hand;"
            );
        });
    }

    // SECONDARY BUTTON
    public static void styleSecondaryButton(Button button) {

        button.setPrefHeight(BUTTON_HEIGHT);
        button.setMaxWidth(350);

        button.setStyle(
                "-fx-background-color: #EEF2FF;" +
                        "-fx-text-fill: " + PRIMARY_COLOR + ";" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-border-color: #C7D2FE;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 18;" +
                        "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(event -> {
            button.setStyle(
                    "-fx-background-color: #E0E7FF;" +
                            "-fx-text-fill: " + PRIMARY_HOVER + ";" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-border-color: #A5B4FC;" +
                            "-fx-border-radius: 8;" +
                            "-fx-background-radius: 8;" +
                            "-fx-padding: 10 18;" +
                            "-fx-cursor: hand;"
            );
        });

        button.setOnMouseExited(event -> {
            button.setStyle(
                    "-fx-background-color: #EEF2FF;" +
                            "-fx-text-fill: " + PRIMARY_COLOR + ";" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-border-color: #C7D2FE;" +
                            "-fx-border-radius: 8;" +
                            "-fx-background-radius: 8;" +
                            "-fx-padding: 10 18;" +
                            "-fx-cursor: hand;"
            );
        });
    }
}