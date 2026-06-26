package duoc.cl.SupportService;

import duoc.cl.SupportService.dto.TicketDto;
import duoc.cl.SupportService.model.Ticket;
import duoc.cl.SupportService.repository.TicketRepository;
import duoc.cl.SupportService.service.TicketService;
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
class SupportServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private TicketService ticketService;

    @Test
    void testVerTicketsPorUsuario_Exito() {
        Ticket t1 = new Ticket(1, "test@duoc.cl", "Asunto", "Desc", "ABIERTO", LocalDateTime.now(), null);

        when(ticketRepository.findByUsuarioEmail("test@duoc.cl")).thenReturn(Arrays.asList(t1));

        List<Ticket> resultado = ticketService.verTicketsPorUsuario("test@duoc.cl");

        assertEquals(1, resultado.size());
        assertEquals("test@duoc.cl", resultado.get(0).getUsuarioEmail());
        verify(ticketRepository, times(1)).findByUsuarioEmail("test@duoc.cl");
    }

    @Test
    void testCrearTicket_Exito() {
        TicketDto dto = new TicketDto("test@duoc.cl", "Asunto", "Descripcion");
        Ticket ticketCreado = new Ticket(1, "test@duoc.cl", "Asunto", "Descripcion", "ABIERTO", LocalDateTime.now(), null);

        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticketCreado);

        Ticket resultado = ticketService.crearTicket(dto);

        assertNotNull(resultado);
        assertEquals("test@duoc.cl", resultado.getUsuarioEmail());
        verify(ticketRepository, times(1)).save(any(Ticket.class));
    }
}