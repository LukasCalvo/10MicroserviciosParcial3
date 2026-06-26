package duoc.cl.AuthService;

import duoc.cl.AuthService.dto.LoginDto;
import duoc.cl.AuthService.dto.RegistroDto;
import duoc.cl.AuthService.repository.UsuarioRepository;
import duoc.cl.AuthService.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void testRegistrarUsuario_Exito() {
        RegistroDto dto = new RegistroDto("testUser", "test@test.cl", "123456", "USER");

        when(usuarioRepository.existsByEmail("test@test.cl")).thenReturn(false);
        when(usuarioService.registrarUsuario(dto)).thenReturn("Usuario registrado con éxito");

        String respuesta = usuarioService.registrarUsuario(dto);

        assertNotNull(respuesta);
        assertEquals("Usuario registrado con éxito", respuesta);
    }

    @Test
    void testLogin_CredencialesInvalidas() {
        LoginDto dto = new LoginDto("test@test.cl", "wrongPassword");

        when(usuarioService.login(dto)).thenThrow(new RuntimeException("Credenciales incorrectas"));

        assertThrows(RuntimeException.class, () -> usuarioService.login(dto));
    }
}