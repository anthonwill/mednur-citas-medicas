package com.mednur.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * ConexionBD — Patrón Singleton según diagrama UML MEDNUR.
 * Gestiona la conexión única JDBC hacia MySQL 8.0 local.
 * Atributos UML: instancia, host, user, password, database, conexion.
 */
public class ConexionBD {

    // ── Singleton ──────────────────────────────────────────────────
    private static volatile ConexionBD instancia;

    // ── Parámetros de conexión (diagrama UML: host, user, password, database)
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "db_mednur_equipetrol";
    private static final String USER     = "root";
    private static final String PASSWORD = "847223NUR2026$";

    private static final String URL =
        "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
        + "?useSSL=false&serverTimezone=America/La_Paz"
        + "&useUnicode=true&characterEncoding=UTF-8"
        + "&allowPublicKeyRetrieval=true";

    private Connection conexion;

    /** Constructor privado (Singleton) */
    private ConexionBD() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            this.conexion.setAutoCommit(true);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "Driver MySQL no encontrado. Asegúrese de que mysql-connector-j está en lib/", e);
        } catch (SQLException e) {
            throw new RuntimeException(
                "Error al conectar con MySQL en " + HOST + ":" + PORT + "/" + DATABASE, e);
        }
    }

    /**
     * Método UML: getInstancia() — retorna la instancia única.
     */
    public static ConexionBD getInstancia() {
        if (instancia == null) {
            synchronized (ConexionBD.class) {
                if (instancia == null) {
                    instancia = new ConexionBD();
                }
            }
        }
        try {
            if (instancia.conexion == null || instancia.conexion.isClosed()) {
                instancia = new ConexionBD();
            }
        } catch (SQLException e) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /**
     * Método UML: conectar() — retorna la Connection activa.
     */
    public Connection conectar() {
        return conexion;
    }

    /**
     * Método UML: desconectar() — cierra la conexión.
     */
    public void desconectar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión: " + e.getMessage());
        }
    }

    /**
     * Método UML: ejecutarConsulta(sql, params) — ejecuta un SELECT.
     */
    public ResultSet ejecutarConsulta(String sql, List<Object> params) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement(sql);
        if (params != null) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        }
        return ps.executeQuery();
    }

    /**
     * Método UML: ejecutarActualizacion(sql, params) — ejecuta INSERT/UPDATE/DELETE.
     */
    public int ejecutarActualizacion(String sql, List<Object> params) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement(sql);
        if (params != null) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        }
        return ps.executeUpdate();
    }

    /** Inicio de transacción manual */
    public void iniciarTransaccion() throws SQLException {
        conexion.setAutoCommit(false);
    }

    /** Confirmar transacción */
    public void commit() throws SQLException {
        conexion.commit();
        conexion.setAutoCommit(true);
    }

    /** Revertir transacción */
    public void rollback() {
        try {
            conexion.rollback();
            conexion.setAutoCommit(true);
        } catch (SQLException e) {
            System.err.println("Error en rollback: " + e.getMessage());
        }
    }

    /** Acceso directo a la Connection para los DAOs */
    public Connection getConexion() {
        return conexion;
    }
}
