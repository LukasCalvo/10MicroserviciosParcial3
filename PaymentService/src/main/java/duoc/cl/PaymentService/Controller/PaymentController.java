package duoc.cl.PaymentService.Controller;

import duoc.cl.PaymentService.DTO.PaymentRequestDTO;
import duoc.cl.PaymentService.Entity.PaymentTransaction;
import duoc.cl.PaymentService.Service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Pagos", description = "Gestión de transacciones de pago")
public class PaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "Ejecutar un proceso de pago")
    @PostMapping("/process")
    public ResponseEntity<EntityModel<PaymentTransaction>> executePayment(@Valid @RequestBody PaymentRequestDTO paymentRequest) {
        PaymentTransaction result = paymentService.processPayment(paymentRequest);
        EntityModel<PaymentTransaction> resource = EntityModel.of(result,
                linkTo(methodOn(PaymentController.class).executePayment(paymentRequest)).withSelfRel());

        if ("REJECTED".equals(result.getStatus())) {
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(resource);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(resource);
    }
}