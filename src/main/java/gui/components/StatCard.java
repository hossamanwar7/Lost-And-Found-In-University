package gui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class StatCard {

    private StatCard() {
    }

    public static VBox create(
            String title,
            String value,
            String cardColor
    ) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: normal;" +
                        "-fx-text-fill: " + UIStyles.SECONDARY_TEXT + ";"
        );

        titleLabel.setWrapText(true);

        Label valueLabel = new Label(value);

        valueLabel.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + UIStyles.TEXT_COLOR + ";"
        );

        valueLabel.setWrapText(true);

        VBox card = new VBox(
                15,
                titleLabel,
                valueLabel
        );

        card.setPadding(
                new Insets(UIStyles.CARD_PADDING)
        );

        card.setPrefWidth(180);
        card.setMinWidth(140);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: " + cardColor + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + UIStyles.BORDER_COLOR + ";" +
                        "-fx-border-radius: 12;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }
}