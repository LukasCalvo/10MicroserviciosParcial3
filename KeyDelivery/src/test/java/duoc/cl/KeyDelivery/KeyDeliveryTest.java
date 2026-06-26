package duoc.cl.KeyDelivery;

import duoc.cl.KeyDelivery.domain.DeliveredKey;
import duoc.cl.KeyDelivery.dto.KeyDeliveryResponseDTO;
import duoc.cl.KeyDelivery.repository.DeliveredKeyRepository;
import duoc.cl.KeyDelivery.service.KeyDeliveryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KeyDeliveryServiceTest {

    @Mock
    private DeliveredKeyRepository repository;

    @InjectMocks
    private KeyDeliveryService service;

    @Test
    void testGetDeliveryByOrder_Exito() {
        DeliveredKey mockKey = DeliveredKey.builder()
                .id(1L)
                .orderId(100L)
                .gameId(5L)
                .clientEmail("test@test.cl")
                .digitalKey("ABCD-1234")
                .deliveryDate(LocalDateTime.now())
                .build();

        when(repository.findByOrderId(100L)).thenReturn(Optional.of(mockKey));

        KeyDeliveryResponseDTO resultado = service.getDeliveryByOrder(100L);

        assertNotNull(resultado);
        assertEquals(100L, resultado.getOrderId());
        assertEquals("ABCD-1234", resultado.getDigitalKey());
        verify(repository, times(1)).findByOrderId(100L);
    }
}