package org.example.todo_app;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

public class ToDoList implements Initializable {
    @FXML
    private AnchorPane mainPane;
    @FXML
    private ListView<AnchorPane> toDoList;

    //Database Connection
    String pathToDB = System.getProperty("user.home") + "/.Omega/TODOAPP.db";
    String dbURL = "jdbc:sqlite:" + pathToDB;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        //connection To Database and data Retrival
        try {
            Connection conn = DriverManager.getConnection(dbURL);
            //Get All data
            String query = "SELECT * FROM todoList";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                do{
                    String title = rs.getString("title");
                    String priority = rs.getString("priority");
                    String description = rs.getString("description");
                    String status = rs.getString("status");
                    String deadline = rs.getString("deadline");
                    //System.out.println("List of titles include: " + title);

                    FXMLLoader listCont = new FXMLLoader(getClass().getResource("ListContainer.fxml"));
                    AnchorPane listContainer = listCont.load();
                    toDoList.getItems().add(listContainer);
                    ListContainer lc2 = listCont.getController();
                    lc2.title.setText(title);
                    lc2.title.setUserData(description);
                    lc2.status.setUserData(deadline);
                    lc2.priority.setText(priority);
                    lc2.status.setText(status);
                    //Check if status is Done and disable button
                    if(status.equals("Done")){
                        lc2.markTaskAsDone.setDisable(true);
                    }
                    //Delete Task button
                    lc2.delete.setOnAction(actionEvent -> {
                        try {
                            Connection conn1 = DriverManager.getConnection(dbURL);
                            String query1 = "DELETE  FROM  todoList WHERE title = ? AND description =?";
                            PreparedStatement ps1 = conn1.prepareStatement(query1);
                            ps1.setString(1, lc2.title.getText());
                            ps1.setString(2, (String) lc2.title.getUserData());
                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                            alert.setTitle("Task Delete");
                            alert.setHeaderText("Confirm Delete");
                            alert.setContentText("Confirm Task Delete");
                            Optional<ButtonType> result = alert.showAndWait();
                            if(result.isPresent() && result.get() == ButtonType.OK){
                                if(ps1.executeUpdate() >= 1){
                                    System.out.println("Task Deleted");
                                    //remove from display
                                    toDoList.getItems().remove(listContainer);
                                } else{
                                    System.out.println("Failed to delete Record");
                                }
                            } else{
                                System.out.println("Delete Canceled");
                            }
                            ps1.close();
                            conn1.close();
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }
                    });
                    // Mark task as done
                    lc2.markTaskAsDone.setOnAction(actionEvent -> {
                        try {
                            Connection conn1 = DriverManager.getConnection(dbURL);
                            String query1 = "UPDATE todoList SET status ='Done' WHERE title = ? AND description =?";
                            PreparedStatement ps1 = conn1.prepareStatement(query1);
                            ps1.setString(1, lc2.title.getText());
                            ps1.setString(2, (String) lc2.title.getUserData());
                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                            alert.setTitle("Task Update");
                            alert.setHeaderText("Confirm Update");
                            alert.setContentText("Confirm Task Update");
                            Optional<ButtonType> result = alert.showAndWait();
                            if(result.isPresent() && result.get() == ButtonType.OK){
                                if(ps1.executeUpdate() >= 1){
                                    System.out.println("Task Marked as Done");
                                    //Update Status text && disable button
                                    lc2.markTaskAsDone.setDisable(true);
                                    lc2.status.setText("Done");
                                } else{
                                    System.out.println("Failed to Mark Task As Done");
                                }
                            } else{
                                System.out.println("Update Canceled");
                            }
                            ps1.close();
                            conn1.close();
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }

                    });

                }  while (rs.next());
            } else{
                //Remove Everything and add lable to its empty
                mainPane.getChildren().clear();
                Label info = new Label("No Tasks Found");
                info.setLayoutX(150);
                info.setLayoutY(30);
                info.setTextFill(Color.RED);
                info.setFont(new Font("cursive", 24));
                mainPane.getChildren().add(info);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
