module com.escapecasaembrujada {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    exports com.escapecasaembrujada.structures;
    exports com.escapecasaembrujada.model;
    exports com.escapecasaembrujada.controller;
    exports com.escapecasaembrujada.view;
    exports com.escapecasaembrujada.ui;


    opens com.escapecasaembrujada to javafx.fxml;
    opens com.escapecasaembrujada.view to javafx.fxml;
    opens com.escapecasaembrujada.controller to javafx.fxml;
    opens com.escapecasaembrujada.model to javafx.base;
    opens com.escapecasaembrujada.ui to javafx.fxml;


    opens com.escapecasaembrujada.structures;
}