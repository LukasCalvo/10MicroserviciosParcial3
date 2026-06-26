package duoc.cl.AuthService.controller;

import duoc.cl.AuthService.dto.LoginDto;
import duoc.cl.AuthService.dto.RegistroDto;
import duoc.cl.AuthService.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Gestión de registro y acceso de usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Operation(summary = "Registrar un nuevo usuario")
    @PostMapping("/register")
    public ResponseEntity<?> registrar(@Valid @RequestBody RegistroDto registroDto) {
        try {
            String respuesta = usuarioService.registrarUsuario(registroDto);
            Map<String, String> exito = new HashMap<>();
            exito.put("mensaje", respuesta);
            return new ResponseEntity<>(EntityModel.of(exito,
                    linkTo(methodOn(UsuarioController.class).login(new LoginDto())).withRel("login")),
                    HttpStatus.CREATED);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @Operation(summary = "Iniciar sesión para obtener token")
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDto loginDto) {
        try {
            String token = usuarioService.login(loginDto);
            Map<String, String> respuestaToken = new HashMap<>();
            respuestaToken.put("token", token);
            return new ResponseEntity<>(EntityModel.of(respuestaToken,
                    linkTo(methodOn(UsuarioController.class).login(loginDto)).withSelfRel()),
                    HttpStatus.OK);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }
    }
}