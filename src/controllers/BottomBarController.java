package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BottomBarController {
    @FXML private Label dateLabel;

    @FXML
    private void initialize() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy");
        dateLabel.setText(LocalDate.now().format(fmt));
    }
}
