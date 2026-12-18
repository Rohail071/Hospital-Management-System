
package hospital.view;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.geometry.Insets;

import model.Hospital;
import model.Patient;
import model.EmergencyPatient;

public class DashboardView {

    private Hospital hospital;

    private BorderPane root = new BorderPane();
    private VBox sidebar = new VBox();
    private HBox header = new HBox();
    private StackPane contentArea = new StackPane();

    private Button dashBtn = new Button("Dashboard");
    private Button patientBtn = new Button("Patients");
    private Button docBtn = new Button("Doctors");
    private Button wardBtn = new Button("Wards");
    private Button searchBtn = new Button("Search & Reports");

    private Label title = new Label("Hospital Management System");
    private Label subtitle = new Label("Admin Dashboard");

    private Label patientCountLabel = new Label("0");
    private Label doctorCountLabel = new Label("0");
    private Label wardCountLabel = new Label("0");
    private Label emergencyCountLabel = new Label("0");

    public DashboardView(Hospital hospital) {

        this.hospital = hospital;

        root.setLeft(sidebar);
        root.setTop(header);
        root.setCenter(contentArea);

        String css = getClass()
                .getResource("/resources/DashboardView.css")
                .toExternalForm();

        root.getStylesheets().add(css);

        sidebar.getStyleClass().add("sidebar");
        header.getStyleClass().add("header");
        contentArea.getStyleClass().add("contentArea");
        title.getStyleClass().add("appTitle");
        subtitle.getStyleClass().add("appSubtitle");

        sidebar.getChildren().addAll(
                dashBtn,
                patientBtn,
                docBtn,
                wardBtn,
                searchBtn
        );

        dashBtn.getStyleClass().add("navBtn");
        patientBtn.getStyleClass().add("navBtn");
        docBtn.getStyleClass().add("navBtn");
        wardBtn.getStyleClass().add("navBtn");
        searchBtn.getStyleClass().add("navBtn");

        header.getChildren().addAll(title, subtitle);

        sidebar.setSpacing(10);
        sidebar.setPadding(new Insets(20));

        header.setSpacing(15);
        header.setPadding(new Insets(20));

        VBox dashboardContent = new VBox(20);

        Label welcome = new Label(
                "Welcome to Hospital Management System"
        );

        Label overview = new Label("Hospital Overview");

        HBox stats = new HBox(15);

        VBox patientCard = new VBox(10);
        patientCard.getStyleClass().add("dashboard-card");
        patientCard.getChildren().addAll(
                new Label("Total Patients"),
                patientCountLabel
        );

        VBox doctorCard = new VBox(10);
        doctorCard.getStyleClass().add("dashboard-card");
        doctorCard.getChildren().addAll(
                new Label("Total Doctors"),
                doctorCountLabel
        );

        VBox wardCard = new VBox(10);
        wardCard.getStyleClass().add("dashboard-card");
        wardCard.getChildren().addAll(
                new Label("Total Wards"),
                wardCountLabel
        );

        VBox emergencyCard = new VBox(10);
        emergencyCard.getStyleClass().add("dashboard-card");
        emergencyCard.getChildren().addAll(
                new Label("Emergency Patients"),
                emergencyCountLabel
        );

        stats.getChildren().addAll(
                patientCard,
                doctorCard,
                wardCard,
                emergencyCard
        );

        Label quickHeading = new Label("Quick Actions");

        HBox quickActions = new HBox(15);

        Button addPatient = new Button("Register Patient");
        Button addDoctor = new Button("Register Doctor");

        addPatient.setOnAction(e -> patientBtn.fire());
        addDoctor.setOnAction(e -> docBtn.fire());

        quickActions.getChildren().addAll(
                addPatient,
                addDoctor
        );

        Label activityHeading = new Label("Recent Activity");
        Label activity = new Label("No recent activity yet.");

        dashboardContent.getChildren().addAll(
                welcome,
                overview,
                stats,
                quickHeading,
                quickActions,
                activityHeading,
                activity
        );

        updateDashboardStats();
        showContent(dashboardContent);

        patientBtn.setOnAction(e -> {
            PatientView patientView = new PatientView(hospital);
            showContent(patientView.getRoot());
        });

        docBtn.setOnAction(e -> {
            DoctorView doctorView = new DoctorView(hospital);
            showContent(doctorView.getRoot());
        });

        wardBtn.setOnAction(e -> {
            WardView wardView = new WardView(hospital);
            showContent(wardView.getRoot());
        });

        searchBtn.setOnAction(e -> {
            SearchView searchView = new SearchView(hospital);
            showContent(searchView.getRoot());
        });

        dashBtn.setOnAction(e -> {
            updateDashboardStats();
            showContent(dashboardContent);
        });
    }

    private void updateDashboardStats() {

        patientCountLabel.setText(
                String.valueOf(hospital.getPatients().size())
        );

        doctorCountLabel.setText(
                String.valueOf(hospital.getDoctors().size())
        );

        wardCountLabel.setText(
                String.valueOf(hospital.getWards().size())
        );

        int emergencyCount = 0;

        for (Patient patient : hospital.getPatients()) {
            if (patient instanceof EmergencyPatient) {
                emergencyCount++;
            }
        }

        emergencyCountLabel.setText(
                String.valueOf(emergencyCount)
        );
    }

    private void showContent(VBox content) {
        contentArea.getChildren().setAll(content);
    }

    public BorderPane getRoot() {
        return root;
    }
}
