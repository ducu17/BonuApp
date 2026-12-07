package com.bonuapp.controller;

import com.bonuapp.dao.UsuarioDAO;
import com.bonuapp.model.Usuario;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet controlador encargado de gestionar el registro de nuevos usuarios en BonuApp.
 * Ruta unificada: POST /api/usuarios/registro
 */
@WebServlet(name = "RegistroServlet", urlPatterns = {"/api/usuarios/registro"})
public class RegistroServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Configuración de cabecera de respuesta en formato JSON UTF-8
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            // Leer y parsear el cuerpo JSON recibido usando Gson
            JsonObject jsonObj = JsonParser.parseReader(request.getReader()).getAsJsonObject();

            String nombre = jsonObj.has("nombre") ? jsonObj.get("nombre").getAsString().trim() : "";
            String email = jsonObj.has("email") ? jsonObj.get("email").getAsString().trim() : "";
            String usuario = jsonObj.has("usuario") ? jsonObj.get("usuario").getAsString().trim() : "";
            String password = jsonObj.has("password") ? jsonObj.get("password").getAsString().trim() : "";

            // Validación de campos obligatorios
            if (nombre.isEmpty() || email.isEmpty() || usuario.isEmpty() || password.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400
                out.print("{\"status\": \"error\", \"mensaje\": \"Todos los campos (nombre, email, usuario, password) son obligatorios\"}");
                return;
            }

            // Creación del objeto modelo Usuario
            Usuario nuevoUsuario = new Usuario(nombre, email, password, 0, "cliente");
            nuevoUsuario.setUsuario(usuario);

            // Inserción en base de datos a través del DAO
            boolean registrado = usuarioDAO.insertarUsuario(nuevoUsuario);

            if (registrado) {
                response.setStatus(HttpServletResponse.SC_CREATED); // 201
                out.print("{\"status\": \"exito\", \"mensaje\": \"Usuario registrado correctamente\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR); // 500
                out.print("{\"status\": \"error\", \"mensaje\": \"Error al registrar usuario. Verifique si el correo o usuario ya existen\"}");
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400
            out.print("{\"status\": \"error\", \"mensaje\": \"Formato JSON inválido: " + e.getMessage() + "\"}");
        }
    }
}