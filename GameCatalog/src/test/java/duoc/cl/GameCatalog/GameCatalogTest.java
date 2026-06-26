package duoc.cl.GameCatalog;

import duoc.cl.GameCatalog.model.Juego;
import duoc.cl.GameCatalog.repository.JuegoRepository;
import duoc.cl.GameCatalog.service.JuegoService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameCatalogTest {

    @Mock
    private JuegoRepository juegoRepository;

    @InjectMocks
    private JuegoService juegoService;

    @Test
    void testGetJuegoById_Exito() {
        Juego mockJuego = new Juego();
        mockJuego.setId(1L);
        mockJuego.setNombre("Tomodachi Life");
        mockJuego.setPrecio(35000.0);

        when(juegoRepository.findById(1L)).thenReturn(Optional.of(mockJuego));

        Juego resultado = juegoService.getJuegoById(1L);

        assertNotNull(resultado);
        assertEquals("Tomodachi Life", resultado.getNombre());
        assertEquals(35000.0, resultado.getPrecio());

        verify(juegoRepository, times(1)).findById(1L);
    }

    @Test
    void testGetJuegoById_RetornaNullCuandoNoExiste() {
        when(juegoRepository.findById(99L)).thenReturn(Optional.empty());

        Juego resultado = juegoService.getJuegoById(99L);

        assertNull(resultado, "El servicio debe devolver null cuando el juego no existe");

        verify(juegoRepository, times(1)).findById(99L);
    }
}