package duoc.cl.ReviewService;

import duoc.cl.ReviewService.client.GameCatalogClient;
import duoc.cl.ReviewService.dto.ResenaDto;
import duoc.cl.ReviewService.model.Resena;
import duoc.cl.ReviewService.repository.ResenaRepository;
import duoc.cl.ReviewService.service.ResenaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ResenaRepository resenaRepository;

    @Mock
    private GameCatalogClient gameCatalogClient;

    @InjectMocks
    private ResenaService resenaService;

    @Test
    void testCrearResena_Exito() {
        ResenaDto dto = new ResenaDto(1, "test@duoc.cl", 5, "Buen juego");
        when(gameCatalogClient.verificarSiJuegoExiste(1)).thenReturn(true);
        when(resenaRepository.save(any(Resena.class))).thenAnswer(i -> i.getArguments()[0]);

        Resena resultado = resenaService.crearResena(dto);

        assertNotNull(resultado);
        assertEquals(5, resultado.getPuntaje());
        verify(resenaRepository, times(1)).save(any(Resena.class));
    }

    @Test
    void testObtenerResenasPorJuego_Exito() {
        Resena r1 = new Resena(1, 1, "a@a.cl", 5, "Genial", LocalDateTime.now());
        when(resenaRepository.findByJuegoId(1)).thenReturn(Arrays.asList(r1));

        List<Resena> resultado = resenaService.obtenerResenasPorJuego(1);

        assertEquals(1, resultado.size());
        verify(resenaRepository, times(1)).findByJuegoId(1);
    }
}