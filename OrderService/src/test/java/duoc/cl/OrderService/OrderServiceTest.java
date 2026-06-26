package duoc.cl.OrderService;

import duoc.cl.OrderService.Client.GameCatalogClient;
import duoc.cl.OrderService.Model.Order;
import duoc.cl.OrderService.Repository.OrderRepository;
import duoc.cl.OrderService.Service.OrderService;
import duoc.cl.OrderService.dto.OrderRequestDTO;
import duoc.cl.OrderService.producer.OrderKafkaProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private GameCatalogClient gameCatalogClient;

    @Mock
    private OrderKafkaProducer orderKafkaProducer;

    @InjectMocks
    private OrderService orderService;

    @Test
    void testCreateOrder_Exito() {
        OrderRequestDTO dto = new OrderRequestDTO(1L, 10L, 2);
        when(gameCatalogClient.getGamePrice(10L)).thenReturn(5000.0);

        Order savedOrder = Order.builder().id(1L).userId(1L).totalAmount(10000.0).status("PENDING").build();
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        Order resultado = orderService.createOrder(dto);

        assertNotNull(resultado);
        assertEquals(10000.0, resultado.getTotalAmount());
        verify(orderKafkaProducer, times(1)).sendOrderEvent(any());
        verify(orderRepository, times(1)).save(any(Order.class));
    }
}