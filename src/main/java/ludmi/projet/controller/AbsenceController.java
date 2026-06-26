package ludmi.projet.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import ludmi.projet.app.Main;
import ludmi.projet.database.DatabaseConnection;
import ludmi.projet.model.Absence;
import ludmi.projet.model.Employe;

import java.io.IOException;


public class AbsenceController {

    @FXML
    TableView <Absence> tableAbsence;
    @FXML TableColumn<Absence, String>colName;
    @FXML TableColumn <Absence, String>colPrenom;
    @FXML TableColumn <Absence, String>colDebut;
    @FXML TableColumn <Absence, String>colFin;

    private MainController mainController;
    private Employe employe;


    public void setMainController(MainController maincontroller){
        this.mainController = maincontroller;
    }

    private ObservableList<Absence> absences = FXCollections.observableArrayList();

    public void setEmploye(Employe employe){
        this.employe = employe;
        absences.setAll(DatabaseConnection.getAllSelectAbsence(employe.getId()));
        tableAbsence.setItems(absences);

    }


    public void initialize(){
        colName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmploye().getNom()));
        colPrenom.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmploye().getPrenom()));
        colDebut.setCellValueFactory(new PropertyValueFactory<>("dateDebut"));
        colFin.setCellValueFactory(new PropertyValueFactory<>("dateFin"));
        tableAbsence.setItems(absences);

    }

    public void btnAddAbsence() {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/addAbsence.fxml"));

        try {
            Scene scene = new Scene(loader.load());

            AddAbsenceController controller = loader.getController();
            controller.setEmploye(employe);

            Main.stage.setScene(scene);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void btnBackAbsence(){
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/ficheEmploye.fxml"));

        try{
            Scene scene = new Scene(loader.load());

            FicheEmployeController controllerFiche = loader.getController();
            controllerFiche.setEmploye(employe);

            Main.stage.setScene(scene);


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
