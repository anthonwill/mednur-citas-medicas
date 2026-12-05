package com.mednur;

import com.mednur.dao.ConsultaReporteDAO;
import com.mednur.model.Usuario;
import com.mednur.service.AutenticacionService;
import com.mednur.service.DashboardService;
import com.mednur.ui.LoginFrame;
import com.mednur.util.ConexionBD;

import javax.swing.*;
import java.time.Year;

/**
 * Main — Punto de entrada del Sistema de Gestión de Citas Médicas MEDNUR Equipetrol.
 * Soporta ejecución gráfica normal (Swing) y modo "--smoke-test" para verificación en consola.
 */
public class Main {

    public static void main(String[] args) {
        if (args != null && args.length > 0 && "--smoke-test".equalsIgnoreCase(args[0])) {
            ejecutarSmokeTest();
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }

    /**
     * Prueba integral sin GUI: verifica Singleton JDBC, autenticación SHA-256+salt,
     * las 10 consultas operativas, los 7 reportes obligatorios y los 5 datasets de JFreeChart.
     */
    private static void ejecutarSmokeTest() {
        System.out.println("============================================================");
        System.out.println("  MEDNUR EQUIPETROL — VERIFICACION INTEGRAL (SMOKE TEST)");
        System.out.println("============================================================");
        try {
            // 1. Conexión Singleton
            ConexionBD bd = ConexionBD.getInstancia();
            System.out.println("[OK] ConexionBD Singleton conectada: " + !bd.getConexion().isClosed());

            // 2. Autenticación SHA-256 + salt para los 3 roles
            AutenticacionService auth = new AutenticacionService();
            Usuario uAdmin = auth.autenticar("admin", "Admin123!");
            Usuario uRecep = auth.autenticar("recepcion1", "Recep456@");
            Usuario uMed   = auth.autenticar("dr.mendez", "Medico789#");
            if (uAdmin == null || uRecep == null || uMed == null) {
                throw new RuntimeException("Fallo en autenticación de usuarios de prueba.");
            }
            System.out.println("[OK] Login verificado: admin (" + uAdmin.getRol() + "), recepcion1 ("
                    + uRecep.getRol() + "), dr.mendez (" + uMed.getRol() + ")");

            // 3. 10 Consultas Operativas
            ConsultaReporteDAO crDao = new ConsultaReporteDAO();
            for (int i = 1; i <= 10; i++) {
                ConsultaReporteDAO.ResultadoTabla r = crDao.ejecutarConsultaOperativa(i, "1", "2026-01-01", "2026-12-31");
                System.out.println("[OK] Consulta " + i + ": " + r.filas.size() + " filas (" + r.tiempoMs + " ms)");
            }

            // 4. 7 Reportes Obligatorios
            for (int i = 1; i <= 7; i++) {
                ConsultaReporteDAO.ResultadoTabla r = crDao.ejecutarReporte(i, "2026-01-01", "2026-12-31", "");
                System.out.println("[OK] Reporte  " + i + ": " + r.filas.size() + " filas (" + r.tiempoMs + " ms)");
            }

            // 5. 5 Gráficos del DashboardService
            DashboardService dash = new DashboardService();
            System.out.println("[OK] Grafico 1 (Sexo):          " + dash.obtenerDistribucionPorSexo());
            System.out.println("[OK] Grafico 2 (Especialidad):  " + dash.obtenerCitasPorEspecialidad());
            System.out.println("[OK] Grafico 3 (Rangos Edad):   " + dash.obtenerDistribucionRangosEdad());
            System.out.println("[OK] Grafico 4 (Top Medicos):   " + dash.obtenerMedicosMasConsultados(6));
            System.out.println("[OK] Grafico 5 (Citas por Mes): " + dash.obtenerAtencionesPorMes(Year.now().getValue()));
            System.out.println("[OK] KPIs Dashboard:            " + dash.obtenerKPIs());

            // 6. Verificación de Comprobante y Libro Mayor
            com.mednur.dao.ContabilidadDAO contDao = new com.mednur.dao.ContabilidadDAO();
            var comp = contDao.obtenerDetalleComprobante(1);
            var mayor = contDao.listarLibroMayor("1101 - Cuentas por Cobrar Pacientes");
            System.out.println("[OK] Comprobante Pago #1:       " + (comp != null ? comp.numeroComprobante + " (" + comp.pacienteNombre + ")" : "N/A"));
            System.out.println("[OK] Libro Mayor (1101):        " + mayor.size() + " movimientos");

            auth.cerrarSesion();
            bd.desconectar();
            System.out.println("============================================================");
            System.out.println("  TODAS LAS VERIFICACIONES COMPLETADAS EXITOSAMENTE");
            System.out.println("============================================================");
        } catch (Exception ex) {
            System.err.println("[ERROR] Fallo en smoke-test: " + ex.getMessage());
            ex.printStackTrace();
            System.exit(1);
        }
    }
}
