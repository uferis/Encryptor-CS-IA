package com.ia.ia_base.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;


public class DecryptionController extends BaseController {

    @FXML
    private Button encryptBtn;

    @FXML
    private Button importFileBtn;



    @FXML
    private Button backBtn;

    @FXML
    private Button saveFileBtn;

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
            stage.setTitle("Main");
        }
    }

}
