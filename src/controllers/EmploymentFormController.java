package controllers;

import com.example.fxlab.DBUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class EmploymentFormController {

    // ====== FXML fields from EmploymentForm.fxml ======
    @FXML private TextField firstName;
    @FXML private TextField lastName;
    @FXML private TextField email;
    @FXML private TextField portfolio;
    @FXML private TextField position;
    @FXML private TextField salary;
    @FXML private TextField startDate;
    @FXML private TextField phone;
    @FXML private TextField fax;
    @FXML private TextField lastCompany;
    @FXML private TextArea comments;

    @FXML private ToggleGroup relocateGroup;    // defined in <fx:define>
    @FXML private TextArea outputArea;          // bottom “Database Output” area

    // ====== Lifecycle ======
    @FXML
    private void initialize() {
        // remove red border as user types in *required* fields
        TextField[] required = { firstName, lastName, email, position, phone };
        for (TextField tf : required) {
            tf.textProperty().addListener((obs, o, n) -> tf.setStyle(null));
        }
    }

    // ====== Button handlers ======
    @FXML
    private void onSubmit() {
        // Required-field validation
        if (!validateRequiredFields()) return;

        String relocate = getRelocateValue();

        String sql = """
            INSERT INTO applications
            (first_name, last_name, email, portfolio, position_applied, salary_req, start_when,
             phone, fax, relocate, last_company, comments)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
            """;

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1,  val(firstName));
            ps.setString(2,  val(lastName));
            ps.setString(3,  val(email));
            ps.setString(4,  val(portfolio));
            ps.setString(5,  val(position));
            ps.setString(6,  val(salary));
            ps.setString(7,  val(startDate));
            ps.setString(8,  val(phone));
            ps.setString(9,  val(fax));
            ps.setString(10, relocate);
            ps.setString(11, val(lastCompany));
            ps.setString(12, comments == null ? "" : comments.getText());

            int rows = ps.executeUpdate();
            System.out.println("Application Sent (" + rows + " row).");
            setOutput("Inserted " + rows + " row(s).");
            clearForm(); // optional: clear after submit

        } catch (Exception e) {
            e.printStackTrace();
            setOutput("Insert failed: " + e.getMessage());
            showError("Insert failed", e.getMessage());
        }
    }

    @FXML
    private void onRead() {
        String sql = """
            SELECT id, first_name, last_name, email, position_applied, phone, relocate, created_at
            FROM applications
            ORDER BY created_at DESC
            """;

        StringBuilder sb = new StringBuilder();

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                sb.append(String.format(
                        "#%d | %s %s | %s | %s | %s | relocate:%s | %s%n",
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("position_applied"),
                        rs.getString("phone"),
                        rs.getString("relocate"),
                        rs.getTimestamp("created_at")
                ));
            }
            if (sb.length() == 0) sb.append("(no data found here)");
            setOutput(sb.toString());
            System.out.println("All inserted data");

        } catch (Exception e) {
            e.printStackTrace();
            setOutput("Read failed: " + e.getMessage());
            showError("Read failed", e.getMessage());
        }
    }

    // ====== Helpers ======
    private boolean validateRequiredFields() {
        TextField[] required = { firstName, lastName, email, position, phone };
        boolean ok = true;

        for (TextField tf : required) {
            if (tf.getText() == null || tf.getText().trim().isEmpty()) {
                tf.setStyle("-fx-border-color: red; -fx-border-width: 2;");
                ok = false;
            } else {
                tf.setStyle(null);
            }
        }
        if (!ok) {
            setOutput("you can't submit empty field");
            showWarn("Please fill the required field field",
                    "Please fill the required field");
        }
        return ok;
    }

    private String getRelocateValue() {
        if (relocateGroup != null && relocateGroup.getSelectedToggle() != null) {
            String txt = ((RadioButton) relocateGroup.getSelectedToggle()).getText();
            return switch (txt) {
                case "No" -> "NO";
                case "Not sure" -> "MAYBE";
                default -> "YES";
            };
        }
        return "YES";
    }

    private String val(TextField tf) {
        return tf == null ? "" : tf.getText().trim();
    }

    private void setOutput(String msg) {
        if (outputArea != null) outputArea.setText(msg);
        else System.out.println(msg);
    }

    private void showWarn(String header, String content) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle("Validation");
        a.setHeaderText(header);
        a.setContentText(content);
        a.showAndWait();
    }

    private void showError(String header, String content) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(header);
        a.setContentText(content);
        a.showAndWait();
    }

    private void clearForm() {
        TextField[] fields = { firstName, lastName, email, portfolio, position, salary, startDate, phone, fax, lastCompany };
        for (TextField tf : fields) {
            if (tf != null) tf.clear();
        }
        if (comments != null) comments.clear();
        if (relocateGroup != null && relocateGroup.getToggles().size() > 0) {
            // keep default selection (first toggle)
            relocateGroup.selectToggle(relocateGroup.getToggles().get(0));
        }
    }
}
