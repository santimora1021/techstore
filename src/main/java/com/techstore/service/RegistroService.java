package com.techstore.service;

import com.techstore.domain.Usuario;
import jakarta.mail.MessagingException;
import java.io.IOException;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

@Service
public class RegistroService {

    private final CorreoService correoService;
    private final UsuarioService usuarioService;
    private final com.techstore.repository.UsuarioRepository usuarioRepository;
    private final com.techstore.repository.RolRepository rolRepository;
    private final FirebaseStorageService firebaseStorageService;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    @Value("${servidor.http:http://localhost}")
    private String servidorHttp;

    public RegistroService(CorreoService correoService,
            UsuarioService usuarioService,
            com.techstore.repository.UsuarioRepository usuarioRepository,
            com.techstore.repository.RolRepository rolRepository,
            FirebaseStorageService firebaseStorageService,
            org.springframework.security.crypto.password.PasswordEncoder passwordEncoder,
            MessageSource messageSource) {
        this.correoService = correoService;
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.firebaseStorageService = firebaseStorageService;
        this.passwordEncoder = passwordEncoder;
        this.messageSource = messageSource;
    }

    public Model activar(Model model, String username, String clave) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByUsername(username);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            model.addAttribute("usuario", usuario);
        } else {
            model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, Locale.getDefault()));
            model.addAttribute("mensaje", messageSource.getMessage("registro.mensaje.usuario.no.existe", null, Locale.getDefault()));
        }
        return model;
    }

    @org.springframework.transaction.annotation.Transactional
    public void activar(Usuario usuarioForm, MultipartFile imagenFile) {
        // Buscar el usuario existente por username o por idUsuario
        Usuario usuario = null;
        if (usuarioForm.getIdUsuario() != null) {
            usuario = usuarioRepository.findById(usuarioForm.getIdUsuario()).orElse(null);
        }
        if (usuario == null && usuarioForm.getUsername() != null) {
            usuario = usuarioRepository.findByUsername(usuarioForm.getUsername()).orElse(null);
        }
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario a activar no existe.");
        }

        // Actualizar datos del usuario
        if (usuarioForm.getNombre() != null && !usuarioForm.getNombre().isBlank()) {
            usuario.setNombre(usuarioForm.getNombre());
        }
        if (usuarioForm.getApellidos() != null && !usuarioForm.getApellidos().isBlank()) {
            usuario.setApellidos(usuarioForm.getApellidos());
        }
        if (usuarioForm.getTelefono() != null) {
            usuario.setTelefono(usuarioForm.getTelefono());
        }
        if (usuarioForm.getCorreo() != null && !usuarioForm.getCorreo().isBlank()) {
            usuario.setCorreo(usuarioForm.getCorreo());
        }

        // Encriptar y establecer la nueva contraseña
        if (usuarioForm.getPassword() != null && !usuarioForm.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(usuarioForm.getPassword()));
        }

        // Activar la cuenta
        usuario.setActivo(true);

        // Asegurar que tenga el rol USER
        if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
            rolRepository.findByRol("USER").ifPresent(usuario.getRoles()::add);
        }

        // Subir imagen a Firebase si se proporcionó
        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                String rutaImagen = firebaseStorageService.uploadImage(
                        imagenFile, "usuario", usuario.getIdUsuario());
                usuario.setRutaImagen(rutaImagen);
            } catch (IOException e) {
            }
        }

        usuarioRepository.save(usuario);
    }

    public Model crearUsuario(Model model, Usuario usuario) throws MessagingException {
        String mensaje;
        if (!usuarioService.existeUsuarioPorUsernameOCorreo(usuario.getUsername(), usuario.getCorreo())) {
            String clave = UUID.randomUUID().toString();
            usuario.setPassword(clave);
            usuario.setActivo(false);
            usuarioService.save(usuario, null, true);
            enviarCorreoActivacion(usuario, clave);
            mensaje = String.format(
                    messageSource.getMessage("registro.mensaje.activo.check", null, Locale.getDefault()),
                    usuario.getCorreo());
        } else {
            mensaje = String.format(
                    messageSource.getMessage("registro.mensaje.usuario.o.correo.creados", null, Locale.getDefault()),
                    usuario.getUsername(), usuario.getCorreo());
        }
        model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, Locale.getDefault()));
        model.addAttribute("mensaje", mensaje);
        return model;
    }

    public Model recordarUsuario(Model model, Usuario usuario) throws MessagingException {
        String mensaje;
        Optional<Usuario> usuarioOpt = usuarioService.getUsuarioPorUsernameOCorreo(usuario.getUsername(), usuario.getCorreo());
        if (usuarioOpt.isPresent()) {
            Usuario usuarioExistente = usuarioOpt.get();
            String clave = UUID.randomUUID().toString();
            usuarioExistente.setPassword(clave);
            usuarioExistente.setActivo(false);
            usuarioService.save(usuarioExistente, null, true);
            enviarCorreoRecordar(usuarioExistente, clave);
            mensaje = String.format(
                    messageSource.getMessage("registro.mensaje.recordar.check", null, Locale.getDefault()),
                    usuarioExistente.getCorreo());
        } else {
            mensaje = messageSource.getMessage("registro.mensaje.usuario.no.existe", null, Locale.getDefault());
        }
        model.addAttribute("titulo", messageSource.getMessage("registro.recordar.us", null, Locale.getDefault()));
        model.addAttribute("mensaje", mensaje);
        return model;
    }

    private void enviarCorreoActivacion(Usuario usuario, String clave) throws MessagingException {
        String mensaje = String.format(
                messageSource.getMessage("registro.correo.activar", null, Locale.getDefault()),
                usuario.getNombre(), usuario.getApellidos(),
                servidorHttp, usuario.getUsername(), clave);
        String asunto = messageSource.getMessage("registro.mensaje.registro.activacion", null, Locale.getDefault());
        correoService.enviarCorreoHtml(usuario.getCorreo(), asunto, mensaje);
    }

    private void enviarCorreoRecordar(Usuario usuario, String clave) throws MessagingException {
        String mensaje = String.format(
                messageSource.getMessage("registro.correo.recordar", null, Locale.getDefault()),
                usuario.getNombre(), usuario.getApellidos(),
                servidorHttp, usuario.getUsername(), clave);
        String asunto = messageSource.getMessage("registro.mensaje.recordar.us", null, Locale.getDefault());
        correoService.enviarCorreoHtml(usuario.getCorreo(), asunto, mensaje);
    }
}