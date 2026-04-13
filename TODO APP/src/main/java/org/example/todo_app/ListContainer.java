package org.example.todo_app;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class ListContainer implements Initializable {
    @FXML
    public Label title;
    @FXML
    public Label priority;
    @FXML
    public Label status;
    @FXML
    public Button delete;
    @FXML
    public Button markTaskAsDone;



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        //title.setText("Help Me! I don't understand");
    }
    @FXML
    void listClicked(MouseEvent event) throws IOException {
        System.out.println(title.getText() + " Has been Clicked");
        //Open a new stage to Edit and Update task
        Stage stage = (Stage) delete.getScene().getWindow();
        Parent root = FXMLLoader.load(getClass().getResource("EditMode.fxml"));
        stage.setScene(new Scene(root));
        stage.setTitle("Edit Mode");
        stage.show();

        //Setting data to singleton for access
        DataSingleton ds = DataSingleton.getInstance();
        ds.setTitle(title.getText());
        ds.setDescription((String) title.getUserData());
        ds.setStatus(status.getText());
        ds.setPriority(priority.getText());
        ds.setDeadline((String) status.getUserData());
    }
}

