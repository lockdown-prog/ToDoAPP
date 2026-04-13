package org.example.todo_app;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class AddTask implements Initializable {
    @FXML
    private TextArea description;

    @FXML
    private ComboBox<String> priority;

    @FXML
    private DatePicker deadline;

    @FXML
    private TextField title;

    @FXML
    private ComboBox<String> status;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        priority.getItems().addAll("Low", "Normal", "Very High");
        status.getItems().addAll("Pending", "Active", "Done");
        status.getSelectionModel().selectFirst();
        priority.getSelectionModel().selectFirst();
        deadline.setValue(LocalDate.now());
    }

    @FXML
    void saveTask(ActionEvent event) {
        //Get Input Fields Connect to database And add items to the database
        String priorityText = priority.getSelectionModel().getSelectedItem();
        String statusText = status.getSelectionModel().getSelectedItem();
        LocalDate deadlineDate = deadline.getValue();
        String titleText = title.getText();
        String descriptionText = description.getText();
        String deadlineText = deadlineDate.toString();

        //Database Connection
        String pathToDB = System.getProperty("user.home") + "/.Omega/TODOAPP.db";
        String dbURL = "jdbc:sqlite:" + pathToDB;
        try {
            Connection conn = DriverManager.getConnection(dbURL);
            if(deadlineText == null || titleText.isEmpty() || deadlineText.isEmpty()){
                alertDiag(Alert.AlertType.WARNING, "Empty Fields", "Empty Fields Warning",
                        "Empty Input Fields. All Fields MUST Be Filled");
            } else {
                String query = "INSERT INTO todoList VALUES(?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(query);
                ps.setString(1, titleText);
                ps.setString(2, descriptionText);
                ps.setString(3, deadlineText);
                ps.setString(4, priorityText);
                ps.setString(5, statusText);
                if(ps.executeUpdate() == 1){
                    alertDiag(Alert.AlertType.INFORMATION, "Data Insertion", "Succes",
                            "New Task Added");
                    title.setText("");
                    description.setText("");
                } else{
                    alertDiag(Alert.AlertType.ERROR, "Data Insertion", "Failure",
                            "Failed to Add Task");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


    }
    void alertDiag(Alert.AlertType alertType, String title, String header, String context){
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(context);
        alert.show();
    }
}
