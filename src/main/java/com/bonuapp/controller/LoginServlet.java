package com.bonuapp.controller;

import com.bonuapp.dao.UsuarioDAO;
import com.bonuapp.model.Usuario;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet controlador para gestionar la autenticación (inicio de sesión) de usuarios en BonuApp.
 * Ruta del servicio: POST /api/usuarios/login
 */
@WebServlet("/api/usuarios/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private UsuarioDAO usuarioDAO;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        this.usuarioDAO = new UsuarioDAO();
        this.gson = new Gson();
    }

    /**
     * Procesa la petición POST con credenciales JSON y responde 200 OK o 401 Unauthorized.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Configuración del tipo de respuesta en formato JSON UTF-8
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            // Lee y convierte el JSON de entrada al objeto CredencialesLogin
            BufferedReader reader = request.getReader();
            CredencialesLogin credenciales = gson.fromJson(reader, CredencialesLogin.class);

            // Verifica que el cuerpo JSON y sus campos no vengan vacíos o nulos
            if (credenciales == null || credenciales.getEmail() == null || credenciales.getPassword() == null ||
                    credenciales.getEmail().trim().isEmpty() || credenciales.getPassword().trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400 Bad Request
                out.print("{\"status\": \"error\", \"mensaje\": \"Debe ingresar correo electrónico y contraseña\"}");
                out.flush();
                return;
            }

            // Consulta en MySQL a través del DAO si existe coincidencia de correo y contraseña
            Usuario usuario = usuarioDAO.obtenerPorCorreoYContrasena(
                    credenciales.getEmail().trim(),
                    credenciales.getPassword().trim()
            );

            // Responde según el resultado de la validación
            if (usuario != null) {
                response.setStatus(HttpServletResponse.SC_OK); // 200 OK
                out.print("{\"status\": \"exito\", \"mensaje\": \"Autenticación satisfactoria\", \"usuario\": \"" + usuario.getNombre() + "\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized
                out.print("{\"status\": \"error\", \"mensaje\": \"Error en la autenticación. Credenciales inválidas\"}");
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400 Bad Request
            out.print("{\"status\": \"error\", \"mensaje\": \"Error al procesar la solicitud JSON\"}");
        }

        out.flush();
    }

    /**
     * Clase auxiliar interna para mapear el JSON recibido en la petición de login.
     */
    private static class CredencialesLogin {
        private String email;
        private String password;

        public String getEmail() { return email; }
        public String getPassword() { return password; }

        public void setEmail(String email) { this.email = email; }
        public void setPassword(String password) { this.password = password; }
    }
}