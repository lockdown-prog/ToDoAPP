package org.example.todo_app;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.ResourceBundle;

public class EditMode implements Initializable {
    DataSingleton ds = DataSingleton.getInstance();
    @FXML
    public Button goBack;

    @FXML
    public TextArea description;

    @FXML
    public ComboBox<String> priority;

    @FXML
    public DatePicker deadline;

    @FXML
    public TextField title;

    @FXML
    public ComboBox<String> status;

    @FXML
    void perviousScene(ActionEvent event) throws IOException {
        Stage stage = (Stage) goBack.getScene().getWindow();
        Parent root = FXMLLoader.load(getClass().getResource("Main.fxml"));
        stage.setScene(new Scene(root));
        stage.setTitle("To-Do APP");
        stage.show();
    }

    @FXML
    void saveTask(ActionEvent event) throws SQLException {
        //Connect to database and
        String pathToDB = System.getProperty("user.home") + "/.Omega/TODOAPP.db";
        String dbURL = "jdbc:sqlite:" + pathToDB;
        Connection conn = DriverManager.getConnection(dbURL);
        LocalDate deadlineDate = deadline.getValue();
        String deadlineText = deadlineDate.toString();
        String query = "UPDATE todoList SET title = ?, description = ?, status = ?, priority = ?, deadline = ? WHERE title = ? AND description = ?";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setString(1, title.getText());
        ps.setString(2, description.getText());
        ps.setString(3, status.getValue());
        ps.setString(4, priority.getValue());
        ps.setString(5, deadlineText);
        ps.setString(6, ds.getTitle());
        ps.setString(7, ds.getDescription());
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Task Update");
        alert.setHeaderText("Confirm Update");
        alert.setContentText("Confirm Task Update");
        Optional<ButtonType> result = alert.showAndWait();
        if(result.isPresent() && result.get() == ButtonType.OK){
            if(ps.executeUpdate() >= 1){
                System.out.println("Task Update Done");
            } else{
                System.out.println("Task Update Failed");
            }
        } else{
            System.out.println("Update Canceled");
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        Thread thread = new Thread(()->{
            Platform.runLater(()->{

                priority.getItems().addAll("Low", "Normal", "Very High");
                status.getItems().addAll("Pending", "Active", "Done");
                priority.getSelectionModel().select(ds.getPriority());
                status.getSelectionModel().select(ds.getStatus());
                deadline.setValue(LocalDate.parse(ds.getDeadline()));
                title.setText(ds.getTitle());
                description.setText(ds.getDescription());
                System.out.println("The Title is: " + ds.getTitle());
            });
        });
        thread.start();
    }
}
