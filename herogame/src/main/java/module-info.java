module com.herogame.herogame {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.herogame.herogame to javafx.fxml;
    opens com.herogame.herogame.controller to javafx.fxml;
    opens com.herogame.herogame.entity to javafx.base;
    exports com.herogame.herogame;
}
