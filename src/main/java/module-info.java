module com.unah {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    opens com.unah to javafx.fxml;
    exports com.unah;
}
