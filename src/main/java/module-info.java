module com.example.diplom {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires com.h2database;
    requires com.github.librepdf.openpdf;

    opens com.example.diplom to javafx.fxml;
    opens com.example.diplom.controller to javafx.fxml;

    exports com.example.diplom;
    exports com.example.diplom.controller;
    exports com.example.diplom.model;
    exports com.example.diplom.service;
    exports com.example.diplom.dao;
    exports com.example.diplom.util;
    exports com.example.diplom.config;
}
