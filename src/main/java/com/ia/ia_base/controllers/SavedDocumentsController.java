package com.ia.ia_base.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class SavedDocumentsController extends BaseController {

    @FXML
    private Button backBtn;

    @FXML
    private Button importFileBtn;

    @FXML
    private TextField keyTextField;

    @FXML
    private Button addFile;

    @FXML
    private CheckBox isEncryptedFile;

    @FXML
    private TableView fileTable;

    @FXML
    private Button exportFileBtn;




    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        setupMenuActions();

    }

    public void setupMenuActions(){
        backBtn.setOnAction(e -> backToPreviousWindow());

    }

    public void backToPreviousWindow(){
        changeScene("views/MainView.fxml");
        if(stage != null){
            stage.setTitle("Saved Documents");
        }
    }

}
