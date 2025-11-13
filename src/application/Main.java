package application;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Main extends Application {

    // JDBC constants 
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DATABASE_URL =
            "jdbc:mysql://localhost:3306/wk10_lab_briannadionisio"; 
    private static final String USERNAME = "root";      
    private static final String PASSWORD = "admin123";  

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Employment Application");

        // ----------- Personal Information controls -----------
        TextField txtFullName   = new TextField();
        TextField txtAddress    = new TextField();
        TextField txtContact    = new TextField();
        TextField txtEmail      = new TextField();
        TextField txtEducation  = new TextField();

        ToggleGroup genderGroup = new ToggleGroup();
        RadioButton rbMale   = new RadioButton("Male");
        RadioButton rbFemale = new RadioButton("Female");
        RadioButton rbOther  = new RadioButton("Other");
        rbMale.setToggleGroup(genderGroup);
        rbFemale.setToggleGroup(genderGroup);
        rbOther.setToggleGroup(genderGroup);

        // ----------- Employment Eligibility controls -----------
        DatePicker dpDateAvailable   = new DatePicker();
        TextField txtDesiredPosition = new TextField();
        TextField txtDesiredSalary   = new TextField();

        ToggleGroup authorizedGroup = new ToggleGroup();
        RadioButton rbAuthYes = new RadioButton("Yes");
        RadioButton rbAuthNo  = new RadioButton("No");
        rbAuthYes.setToggleGroup(authorizedGroup);
        rbAuthNo.setToggleGroup(authorizedGroup);

        ToggleGroup relativesGroup = new ToggleGroup();
        RadioButton rbRelYes = new RadioButton("Yes");
        RadioButton rbRelNo  = new RadioButton("No");
        rbRelYes.setToggleGroup(relativesGroup);
        rbRelNo.setToggleGroup(relativesGroup);

        TextField txtRelativesDetails = new TextField();

        TextField txtSignature = new TextField();

        Button btnSubmit = new Button("Submit");

        // ----------- Layout  -----------
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.TOP_LEFT);

        int row = 0;

        // Personal Information section
        Label lblPersonalInfo = new Label("Personal Information");
        lblPersonalInfo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        grid.add(lblPersonalInfo, 0, row++, 4, 1);

        grid.add(new Label("Full Name:"), 0, row);
        grid.add(txtFullName, 1, row++, 3, 1);

        grid.add(new Label("Current Address:"), 0, row);
        grid.add(txtAddress, 1, row++, 3, 1);

        grid.add(new Label("Contact Number:"), 0, row);
        grid.add(txtContact, 1, row);

        grid.add(new Label("Email Address:"), 2, row);
        grid.add(txtEmail, 3, row++);
        
        grid.add(new Label("Highest Educational Attainment:"), 0, row);
        grid.add(txtEducation, 1, row++, 3, 1);

        grid.add(new Label("Gender:"), 0, row);
        grid.add(rbMale,   1, row);
        grid.add(rbFemale, 2, row);
        grid.add(rbOther,  3, row++);
        
        // Employment Eligibility section
        Label lblEligibility = new Label("Employment Eligibility");
        lblEligibility.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        grid.add(lblEligibility, 0, row++, 4, 1);

        grid.add(new Label("Date Available:"), 0, row);
        grid.add(dpDateAvailable, 1, row);

        grid.add(new Label("Desired Position:"), 2, row);
        grid.add(txtDesiredPosition, 3, row++);
        
        grid.add(new Label("Desired Salary:"), 0, row);
        grid.add(txtDesiredSalary, 1, row++, 3, 1);

        grid.add(new Label("Are you legally authorized to work in the country?"), 0, row);
        grid.add(rbAuthYes, 1, row);
        grid.add(rbAuthNo,  2, row++);
        
        grid.add(new Label("Do you have relatives working for our company?"), 0, row);
        grid.add(rbRelYes, 1, row);
        grid.add(rbRelNo,  2, row++);
        
        grid.add(new Label("If yes, please explain further:"), 0, row);
        grid.add(txtRelativesDetails, 1, row++, 3, 1);

        // Agreement + signature
        Label lblAgreement = new Label(
                "By submitting this application, you agree to adhere to company policies " +
                "and provide accurate information throughout the employment process.");
        lblAgreement.setWrapText(true);
        grid.add(lblAgreement, 0, row, 3, 2);

        grid.add(new Label("Applicant's Signature:"), 3, row);
        grid.add(txtSignature, 3, row + 1);

        row += 2;

        grid.add(btnSubmit, 1, row);

        // ----------- Button action: collect all fields + insert -----------
        btnSubmit.setOnAction(e -> {
            String fullName   = txtFullName.getText();
            String address    = txtAddress.getText();
            String contact    = txtContact.getText();
            String email      = txtEmail.getText();
            String education  = txtEducation.getText();
            String position   = txtDesiredPosition.getText();
            String signature  = txtSignature.getText();

            String gender = null;
            if (genderGroup.getSelectedToggle() != null) {
                gender = ((RadioButton) genderGroup.getSelectedToggle()).getText();
            }

            Date dateAvailable = null;
            if (dpDateAvailable.getValue() != null) {
                dateAvailable = Date.valueOf(dpDateAvailable.getValue());
            }

            Double desiredSalary = null;
            String salaryText = txtDesiredSalary.getText();
            if (!salaryText.isBlank()) {
                try {
                    desiredSalary = Double.parseDouble(salaryText);
                } catch (NumberFormatException ex) {
                    showAlert(Alert.AlertType.ERROR,
                            "Invalid salary",
                            "Please enter a numeric value for salary.");
                    return;
                }
            }

            int authorized = 0;
            if (authorizedGroup.getSelectedToggle() == rbAuthYes) {
                authorized = 1;
            } else if (authorizedGroup.getSelectedToggle() == rbAuthNo) {
                authorized = 0;
            }

            int hasRelatives = 0;
            if (relativesGroup.getSelectedToggle() == rbRelYes) {
                hasRelatives = 1;
            } else if (relativesGroup.getSelectedToggle() == rbRelNo) {
                hasRelatives = 0;
            }

            String relativesDetails = txtRelativesDetails.getText();

            insertApplication(fullName, address, contact, email,
                    education, gender, dateAvailable,
                    position, desiredSalary,
                    authorized, hasRelatives, relativesDetails,
                    signature);
        });

        Scene scene = new Scene(grid, 1000, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ---------- JDBC + PreparedStatement ----------
    private void insertApplication(String fullName, String address, String contact,
                                   String email, String education, String gender,
                                   Date dateAvailable, String position,
                                   Double desiredSalary,
                                   int authorized, int hasRelatives,
                                   String relativesDetails,
                                   String signature) {

        Connection conn = null;
        PreparedStatement pst = null;

        try {
            // load driver
            Class.forName(DRIVER);

            // get connection
            conn = DriverManager.getConnection(DATABASE_URL, USERNAME, PASSWORD);

            // create prepared statement
            String sql = "INSERT INTO employment_applications (" +
                    "full_name, current_address, contact_number, email, " +
                    "education, gender, date_available, desired_position, " +
                    "desired_salary, authorized_to_work, has_relatives, " +
                    "relatives_details, applicant_signature) " +
                    "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";

            pst = conn.prepareStatement(sql);

            //  set parameters
            pst.setString(1, fullName);
            pst.setString(2, address);
            pst.setString(3, contact);
            pst.setString(4, email);
            pst.setString(5, education);
            pst.setString(6, gender);

            if (dateAvailable != null) {
                pst.setDate(7, dateAvailable);
            } else {
                pst.setNull(7, java.sql.Types.DATE);
            }

            pst.setString(8, position);

            if (desiredSalary != null) {
                pst.setDouble(9, desiredSalary);
            } else {
                pst.setNull(9, java.sql.Types.DECIMAL);
            }

            pst.setInt(10, authorized);
            pst.setInt(11, hasRelatives);
            pst.setString(12, relativesDetails);
            pst.setString(13, signature);

            //  execute
            int val = pst.executeUpdate();

            if (val > 0) {
                showAlert(Alert.AlertType.INFORMATION,
                        "Success", "Application saved successfully!");
            } else {
                showAlert(Alert.AlertType.WARNING,
                        "No rows", "No data inserted.");
            }

        } catch (ClassNotFoundException ex) {
            showAlert(Alert.AlertType.ERROR,
                    "Driver Error", "JDBC Driver not found: " + ex.getMessage());
        } catch (SQLException ex) {
            showAlert(Alert.AlertType.ERROR,
                    "SQL Error", "Error inserting data: " + ex.getMessage());
        } finally {
            try {
                if (pst != null) pst.close();
                if (conn != null) conn.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
