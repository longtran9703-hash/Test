module com.example.enemy {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.enemy to javafx.fxml;
    exports com.example.enemy;
}