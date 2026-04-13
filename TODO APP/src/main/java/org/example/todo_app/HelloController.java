package org.example.todo_app;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class HelloController implements Initializable {
    @FXML
    private Pane contentPane;
    @FXML
    private Button addToListButton;

    @FXML
    private Button viewListButton;

    boolean isActive = true;
    @FXML
    void viewListBtn(ActionEvent event) {
        isActive = true;
        currentlyActiveBtn(isActive);
    }

    @FXML
    void addToListBtn(ActionEvent event) {
        isActive = false;
        currentlyActiveBtn(isActive);
    }

    void currentlyActiveBtn(boolean Active){
        if(Active) {
            //Set background color AND LOAD data from database
            viewListButton.setStyle("-fx-background-color: gray;-fx-background-radius: 50px;");
            addToListButton.setStyle("-fx-background-color: transparent;-fx-background-radius: 50px;");
            contentPane.getChildren().clear();
            //Retrieve data from database and Display them
            FXMLLoader listView = new FXMLLoader(getClass().getResource("ToDoList.fxml"));
            try {
                AnchorPane listContainer = listView.load();
                contentPane.getChildren().add(listContainer);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        } else {
            addToListButton.setStyle("-fx-background-color: gray;-fx-background-radius: 50px;");
            viewListButton.setStyle("-fx-background-color: transparent;-fx-background-radius: 50px;");
            contentPane.getChildren().clear();
            //Display the add Task from
            FXMLLoader addTasks = new FXMLLoader(getClass().getResource("AddTask.fxml"));
            try {
                AnchorPane taskContainer = addTasks.load();
                contentPane.getChildren().add(taskContainer);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        //String initPath = "file:/";
        //Check if its fast time working
        // Step one check operating system
        initSetup();
        currentlyActiveBtn(isActive);
    }

    void initSetup(){
        if(System.getProperty("os.name").equals("Linux") || !System.getProperty("os.name").equals("Linux") ){
            //Now choose database storage location based on the linux file system
            String userHome = System.getProperty("user.home");
            File location = new File(userHome);
            if(location.isDirectory()){
                File storageFolder = new File(userHome + "/.Omega");
                System.out.println(storageFolder.getPath());
                File database = new File(storageFolder.getPath() + "/TODOAPP.db");
                //Check if the folder already exists or not
                if(!storageFolder.exists()){
                    // If folder does not exist
                    if(storageFolder.mkdir()){
                        try {
                            if(database.createNewFile()){
                                System.out.println("Directory and Database created");
                            } else {
                                System.out.println("look at console for error Logs");
                            }
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    } else {
                        System.out.println("Error creating Storage folder");
                    }
                } else{
                    //Check if file exists and create one if it does
                    if(!database.exists()){
                        try {
                            if(database.createNewFile()){
                                System.out.println("File Has been Created");
                            } else{
                                System.out.println("look at console for error Logs");
                            }
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    } else {
                        System.out.println("All files already Exist");
                    }
                }
            }
        }
    }
}