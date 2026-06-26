package duoc.cl.WalletService;

import duoc.cl.WalletService.model.Billetera;
import duoc.cl.WalletService.repository.BilleteraRepository;
import duoc.cl.WalletService.service.BilleteraService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private BilleteraRepository billeteraRepository;

    @InjectMocks
    private BilleteraService billeteraService;

    @Test
    void testObtenerBilletera_Exito() {
        Billetera mockBilletera = new Billetera();
        mockBilletera.setId(1);
        mockBilletera.setUsuarioEmail("cliente@test.cl");
        mockBilletera.setSaldo(25000.0);

        when(billeteraRepository.findByUsuarioEmail("cliente@test.cl")).thenReturn(Optional.of(mockBilletera));

        Billetera resultado = billeteraService.obtenerBilletera("cliente@test.cl");

        assertNotNull(resultado, "La billetera no debería ser nula");
        assertEquals("cliente@test.cl", resultado.getUsuarioEmail());
        assertEquals(25000.0, resultado.getSaldo(), "El saldo debe coincidir con el mock");

        verify(billeteraRepository, times(1)).findByUsuarioEmail("cliente@test.cl");
    }
}