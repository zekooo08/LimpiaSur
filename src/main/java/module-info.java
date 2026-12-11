module cl.duoc.limpiasur {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.limpiasur to javafx.fxml;
    opens cl.duoc.limpiasur.controller to javafx.fxml;
    opens cl.duoc.limpiasur.model to javafx.base, javafx.fxml;

    exports cl.duoc.limpiasur;
    exports cl.duoc.limpiasur.conexion;
    exports cl.duoc.limpiasur.controller;
    exports cl.duoc.limpiasur.dao;
    exports cl.duoc.limpiasur.model;
    exports cl.duoc.limpiasur.repository;
}