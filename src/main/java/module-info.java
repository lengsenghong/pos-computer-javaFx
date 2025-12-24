module com.num.edu.pos_computer_num {

    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;

    requires java.sql;
    requires java.desktop;
    requires jbcrypt;

    opens com.num.edu.pos_computer_num to javafx.fxml;
    opens com.num.edu.pos_computer_num.controller to javafx.fxml;
    opens com.num.edu.pos_computer_num.model to javafx.base;
    opens com.num.edu.pos_computer_num.dao to javafx.fxml;
    opens com.num.edu.pos_computer_num.service to javafx.fxml;
    opens com.num.edu.pos_computer_num.util to javafx.fxml;

    exports com.num.edu.pos_computer_num;
    exports com.num.edu.pos_computer_num.controller;
    exports com.num.edu.pos_computer_num.model;
}
