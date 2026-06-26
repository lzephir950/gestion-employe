package ludmi.projet.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import ludmi.projet.app.Main;
import ludmi.projet.database.DatabaseConnection;
import ludmi.projet.model.Absence;
import ludmi.projet.model.Employe;


import java.io.IOException;
import java.time.LocalDate;

public class AddAbsenceController {

    @FXML DatePicker AddDateD;
    @FXML DatePicker AddDateF;
    @FXML TextField MotifField;

    private MainController mainController;

    public void setMainController(MainController mainController){
        this.mainController = mainController;
    }

    private Employe employe;

    public void setEmploye(Employe employe) {
        this.employe = employe;
    }

    @FXML
    public void saveAbsence(){

        LocalDate dateD = AddDateD.getValue();
        LocalDate dateF = AddDateF.getValue();
        String motif = MotifField.getText();

        Absence absence = new Absence(0, employe, dateD, dateF, motif);

        DatabaseConnection.addAbsence(absence);

        retournerMain();


    }




    private void retournerMain(){
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/absence.fxml"));

        try{
            Scene scene = new Scene(loader.load());
            Main.stage.setScene(scene);

            AbsenceController controller = loader.getController();
            controller.setEmploye(employe);
        }catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
