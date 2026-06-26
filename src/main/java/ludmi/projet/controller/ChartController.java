package ludmi.projet.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import ludmi.projet.app.Main;
import ludmi.projet.database.DatabaseConnection;

import java.io.IOException;

public class ChartController {



    @FXML PieChart chart;

    public void initialize(){
        chart.getData().addAll(DatabaseConnection.getSelectData());
        chart.setLabelLineLength(50);
        chart.setLegendSide(Side.LEFT);

    }

    public void onBack(){
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/main.fxml"));

        try{
            Scene scene = new Scene(loader.load());
            Main.stage.setScene(scene);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
