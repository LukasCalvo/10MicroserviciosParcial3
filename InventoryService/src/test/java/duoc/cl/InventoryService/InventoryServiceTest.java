package duoc.cl.InventoryService;

import duoc.cl.InventoryService.dto.GameKeyDTO;
import duoc.cl.InventoryService.Model.GameKey;
import duoc.cl.InventoryService.Repository.GameKeyRepository;
import duoc.cl.InventoryService.Service.InventoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private GameKeyRepository repository;

    @InjectMocks
    private InventoryService service;

    @Test
    void testConsultarStock_Exito() {
        when(repository.countByJuegoIdAndVendidaFalse(1L)).thenReturn(10L);

        long stock = service.obtenerStockDisponible(1L);

        assertEquals(10L, stock);
        verify(repository, times(1)).countByJuegoIdAndVendidaFalse(1L);
    }

    @Test
    void testRegistrarKey_Exito() {
        GameKeyDTO dto = new GameKeyDTO();
        dto.setKeyCode("ABC1234567890");
        dto.setJuegoId(1);

        GameKey mockKey = GameKey.builder().id(1).keyCode("ABC1234567890").juegoId(1).vendida(false).build();
        when(repository.save(any(GameKey.class))).thenReturn(mockKey);

        GameKey resultado = service.registrarKey(dto);

        assertNotNull(resultado);
        assertEquals("ABC1234567890", resultado.getKeyCode());
        verify(repository, times(1)).save(any(GameKey.class));
    }
}