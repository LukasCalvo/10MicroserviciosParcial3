package duoc.cl.PaymentService;

import duoc.cl.PaymentService.DTO.PaymentRequestDTO;
import duoc.cl.PaymentService.Entity.PaymentTransaction;
import duoc.cl.PaymentService.Kafka.PaymentProducer;
import duoc.cl.PaymentService.Repository.PaymentRepository;
import duoc.cl.PaymentService.Service.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentProducer paymentProducer;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void testProcessPayment_Aprobado() {
        PaymentRequestDTO dto = new PaymentRequestDTO("ORD-1", "CUST-1", new BigDecimal("1000.0"), "CREDIT_CARD", 1L);
        PaymentTransaction saved = PaymentTransaction.builder().id(1L).status("APPROVED").build();

        when(paymentRepository.save(any(PaymentTransaction.class))).thenReturn(saved);

        PaymentTransaction result = paymentService.processPayment(dto);

        assertEquals("APPROVED", result.getStatus());
        verify(paymentProducer, times(1)).sendPaymentEvent(any());
        verify(paymentRepository, times(1)).save(any(PaymentTransaction.class));
    }

    @Test
    void testProcessPayment_Rechazado() {
        PaymentRequestDTO dto = new PaymentRequestDTO("ORD-2", "CUST-1", new BigDecimal("10.0"), "CREDIT_CARD", 1L);
        PaymentTransaction saved = PaymentTransaction.builder().id(2L).status("REJECTED").build();

        when(paymentRepository.save(any(PaymentTransaction.class))).thenReturn(saved);

        PaymentTransaction result = paymentService.processPayment(dto);

        assertEquals("REJECTED", result.getStatus());
        verify(paymentProducer, times(1)).sendPaymentEvent(any());
    }
}