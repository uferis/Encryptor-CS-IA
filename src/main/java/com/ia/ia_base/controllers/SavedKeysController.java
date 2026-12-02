package com.ia.ia_base.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class SavedKeysController extends BaseController{

    @FXML
    private Button backBtn;

    @FXML
    private Button generateKeyBtn;

    @FXML
    private TextField keyTextField;

    @FXML
    private Button saveKeyBtn;

    @FXML
    private TableView keyTable;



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
