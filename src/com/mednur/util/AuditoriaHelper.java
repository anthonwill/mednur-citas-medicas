package com.mednur.util;

import com.mednur.dao.AuditoriaDAO;
import com.mednur.model.LogAuditoria;

/**
 * AuditoriaHelper — Facilita el registro de logs de auditoría desde cualquier capa.
 */
public class AuditoriaHelper {

    private static final AuditoriaDAO dao = new AuditoriaDAO();

    public static void registrar(String tabla, String operacion,
                                  Integer registroId, String datosAnteriores, String datosNuevos) {
        try {
            String usuario = SessionManager.getInstancia().getUsername();
            Integer idUsuario = SessionManager.getInstancia().estaAutenticado()
                ? SessionManager.getInstancia().getIdUsuario() : null;
            if (idUsuario != null && idUsuario < 0) idUsuario = null;

            LogAuditoria log = new LogAuditoria(tabla, operacion, usuario, registroId,
                                                datosAnteriores, datosNuevos);
            log.setIdUsuario(idUsuario);
            dao.insertar(log);
        } catch (Exception e) {
            System.err.println("No se pudo registrar log de auditoría: " + e.getMessage());
        }
    }

    public static void login(String username) {
        try {
            LogAuditoria log = new LogAuditoria("usuario", "LOGIN", username, null, null,
                                                "Inicio de sesión exitoso");
            dao.insertar(log);
        } catch (Exception e) {
            System.err.println("No se pudo registrar log de login: " + e.getMessage());
        }
    }
}
