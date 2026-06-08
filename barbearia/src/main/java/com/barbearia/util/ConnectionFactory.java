package com.barbearia.util;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Fábrica de conexões SQLite.
 * O arquivo barbearia.db é criado automaticamente na pasta do usuário.
 */
public final class ConnectionFactory {

    private static final String DB_PATH =
            System.getProperty("user.home") + "/barbearia.db";

    private static final String URL =
            "jdbc:sqlite:" + DB_PATH;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                    "Driver SQLite não encontrado. Verifique a dependência sqlite-jdbc.",
                    e
            );
        }
    }

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);

        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }

        return conn;
    }

    /**
     * Inicializa o banco executando o script SQL embutido no projeto.
     */
    public static void inicializarBanco() {

        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {

            InputStream is = ConnectionFactory.class
                    .getResourceAsStream("/com/barbearia/banco.sql");

            if (is == null) {
                throw new IllegalStateException(
                        "Arquivo banco.sql não encontrado no classpath."
                );
            }

            String sql = new String(
                    is.readAllBytes(),
                    StandardCharsets.UTF_8
            );

            // Remove comentários de linha iniciados por --
            sql = sql.replaceAll("(?m)^\\s*--.*$", "");

            String[] comandos = sql.split(";");

            for (String comando : comandos) {

                comando = comando.trim();

                if (!comando.isEmpty()) {
                    st.execute(comando);
                }
            }

            System.out.println("[DB] Banco inicializado com sucesso.");
            System.out.println("[DB] Arquivo: " + DB_PATH);

        } catch (SQLException e) {

            System.err.println("[DB] Erro SQL:");
            System.err.println("Mensagem: " + e.getMessage());
            e.printStackTrace();

        } catch (Exception e) {

            System.err.println("[DB] Erro ao inicializar banco:");
            System.err.println("Mensagem: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
