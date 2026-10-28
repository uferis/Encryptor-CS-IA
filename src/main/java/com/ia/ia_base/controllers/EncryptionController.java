package com.ia.ia_base.controllers;

import com.ia.ia_base.util.AlertManager;
import com.ia.ia_base.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;


public class EncryptionController extends BaseController {

    @FXML
    private Button encryptBtn;

    @FXML
    private Button importFileBtn;

    @FXML
    private Button generateKeyBtn;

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
