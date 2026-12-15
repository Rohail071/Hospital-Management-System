package hospital.application;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import hospital.view.DashboardView;
public class App extends Application {

    @Override
    public void start(Stage stage) {
        DashboardView dashBoard = new DashboardView();
        Scene scene = new Scene(dashBoard.getRoot(), 900, 600);
        
        stage.setTitle("Hospital Management System");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    
}
