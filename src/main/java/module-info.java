module com.karavaliretreat {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.desktop;

    // Opens allow JavaFX to access these packages via reflection (essential for FXML)
    opens com.karavaliretreat to javafx.fxml;
    opens com.karavaliretreat.controller to javafx.fxml;
    opens com.karavaliretreat.model to javafx.base;

    // Exports make these packages available to other modules
    exports com.karavaliretreat;
    exports com.karavaliretreat.controller;
    exports com.karavaliretreat.model;
    exports com.karavaliretreat.service;
    exports com.karavaliretreat.util;
}