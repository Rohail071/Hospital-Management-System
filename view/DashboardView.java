package hospital.view;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.geometry.Insets;


public class DashboardView {
    BorderPane root = new BorderPane();
    VBox sidebar = new VBox();
    HBox header = new HBox();
    StackPane contentArea = new StackPane();
    Button dashBtn = new Button("Dashboard");
    Button patientBtn = new Button("Patients");
    Button docBtn = new Button("Doctors");
    Button wardBtn = new Button("Wards");
    Button searchBtn = new Button("Search & Reports");

    Label title = new Label("Hospital Management System");
    Label subtitle = new Label("Admin Dashboard");

    public DashboardView() {
        root.setLeft(sidebar);
        root.setTop(header);
        root.setCenter(contentArea);
        String css = getClass().getResource("/hospital/resources/DashboardView.css").toExternalForm();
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
                searchBtn);

        dashBtn.getStyleClass().add("navBtn");
        patientBtn.getStyleClass().add("navBtn");
        docBtn.getStyleClass().add("navBtn");
        wardBtn.getStyleClass().add("navBtn");
        searchBtn.getStyleClass().add("navBtn");

        header.getChildren().addAll(
                title,
                subtitle);

        sidebar.setSpacing(10);
        sidebar.setPadding(new Insets(20));
        header.setSpacing(15);
        header.setPadding(new Insets(20));

        VBox dashboardContent = new VBox(20);

        Label welcome = new Label("Welcome to Hospital Management System");
        Label overview = new Label("Hospital Overview");

        // Statistics cards
        HBox stats = new HBox(15);

        VBox patientCard = new VBox(10);
        patientCard.getStyleClass().add("dashboard-card");
        patientCard.getChildren().addAll(
                new Label("Total Patients"),
                new Label("0"));

        VBox doctorCard = new VBox(10);
        doctorCard.getStyleClass().add("dashboard-card");
        doctorCard.getChildren().addAll(
                new Label("Total Doctors"),
                new Label("0"));

        VBox wardCard = new VBox(10);
        wardCard.getStyleClass().add("dashboard-card");
        wardCard.getChildren().addAll(
                new Label("Total Wards"),
                new Label("0"));

        VBox emergencyCard = new VBox(10);
        emergencyCard.getStyleClass().add("dashboard-card");
        emergencyCard.getChildren().addAll(
                new Label("Emergency Patients"),
                new Label("0"));

        stats.getChildren().addAll(
                patientCard,
                doctorCard,
                wardCard,
                emergencyCard);

        // Quick actions
        Label quickHeading = new Label("Quick Actions");

        HBox quickActions = new HBox(15);

        Button addPatient = new Button("Register Patient");
        Button addDoctor = new Button("Register Doctor");

        addPatient.setOnAction(e -> patientBtn.fire());
        addDoctor.setOnAction(e -> docBtn.fire());

        quickActions.getChildren().addAll(addPatient, addDoctor);

        // Recent activity
        Label activityHeading = new Label("Recent Activity");
        Label activity = new Label("No recent activity yet.");

        dashboardContent.getChildren().addAll(
                welcome,
                overview,
                stats,
                quickHeading,
                quickActions,
                activityHeading,
                activity);

        showContent(dashboardContent);

        patientBtn.setOnAction(e -> {
            PatientView patientView = new PatientView();
            showContent(patientView.getRoot());
        });
        docBtn.setOnAction(e -> {
            DoctorView doctorView = new DoctorView();
            showContent(doctorView.getRoot());
        });
        wardBtn.setOnAction(e -> {
            WardView wardView = new WardView();
            showContent(wardView.getRoot());
        });
        searchBtn.setOnAction(e -> {
            SearchView searchView = new SearchView();
            showContent(searchView.getRoot());
        });
        dashBtn.setOnAction(e -> {
            showContent(dashboardContent);
        });
    }

    private void showContent(VBox content) {
        contentArea.getChildren().setAll(content);
    }

    public BorderPane getRoot() {
        return root;
    }
}