package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class EmploymentFormController {
    public RadioButton relocateMaybe;
    public RadioButton relocateYes;
    public RadioButton relocateNo;
    @FXML private TextField firstName, lastName, email, portfolio, position, salary, startDate, phone, fax, lastCompany;
    @FXML private TextArea comments;
    @FXML private ToggleGroup relocateGroup;

    @FXML
    private void onSend() {
        System.out.println("Application Sent");
        if (isEmpty(firstName) || isEmpty(lastName) || isEmpty(email) || isEmpty(position) || isEmpty(phone)) {
            System.out.println("Note: some required fields are empty.");
        }
    }

    private boolean isEmpty(TextField tf) {
        return tf.getText() == null || tf.getText().trim().isEmpty();
    }
}
