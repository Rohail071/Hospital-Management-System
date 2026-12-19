package application;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import view.DashboardView;
import model.Hospital;
import persistence.HospitalPersistence;

public class App extends Application {

    @Override
    public void start(Stage stage) {

        HospitalPersistence persistence = new HospitalPersistence();

        Hospital loadedHospital = persistence.loadHospital();

        final Hospital hospital = (loadedHospital == null)
                ? new Hospital("City Hospital")
                : loadedHospital;

        DashboardView dashBoard = new DashboardView(hospital);

        Scene scene = new Scene(dashBoard.getRoot(), 1200, 760);

        stage.setTitle("Hospital Management System");
        stage.setScene(scene);

        stage.setOnCloseRequest(e ->
                persistence.saveHospital(hospital));

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
