module edu.ijse.multi_client_chat_roomsandula {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.desktop;
    requires javafx.base;


    opens edu.ijse.multi_client_chat_roomsandula to javafx.fxml;
    exports edu.ijse.multi_client_chat_roomsandula;

    opens edu.ijse.multi_client_chat_roomsandula.controller to javafx.fxml;
}