package com.example.diplom.config;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;
import java.util.stream.Collectors;

public class DatabaseInitializer {

    public static void initialize() {
        try (Connection c = DatabaseConfig.getConnection()) {
            runScript(c, "db/schema.sql");
            if (isEmpty(c)) {
                runScript(c, "db/data.sql");
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка инициализации БД: " + e.getMessage(), e);
        }
    }

    private static boolean isEmpty(Connection c) throws Exception {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM roles")) {
            rs.next();
            return rs.getInt(1) == 0;
        }
    }

    private static void runScript(Connection c, String resource) throws Exception {
        try (InputStream in = DatabaseInitializer.class
                .getClassLoader()
                .getResourceAsStream(resource)) {
            if (in == null) throw new RuntimeException("Ресурс не найден: " + resource);
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement st = c.createStatement()) {
                for (String stmt : sql.split(";")) {
                    String cleaned = Arrays.stream(stmt.split("\n"))
                            .filter(line -> !line.strip().startsWith("--"))
                            .collect(Collectors.joining("\n"))
                            .strip();
                    if (!cleaned.isEmpty()) {
                        st.execute(cleaned);
                    }
                }
            }
        }
    }
}
