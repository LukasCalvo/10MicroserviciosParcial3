package duoc.cl.OrderService.Controller;

import duoc.cl.OrderService.dto.OrderRequestDTO;
import duoc.cl.OrderService.Model.Order;
import duoc.cl.OrderService.Service.OrderService;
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
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Gestión de pedidos de compra")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Crear un nuevo pedido")
    @PostMapping
    public ResponseEntity<EntityModel<Order>> createOrder(@Valid @RequestBody OrderRequestDTO orderRequestDTO) {
        Order processingOrder = orderService.createOrder(orderRequestDTO);
        EntityModel<Order> resource = EntityModel.of(processingOrder,
                linkTo(methodOn(OrderController.class).createOrder(orderRequestDTO)).withSelfRel());
        return new ResponseEntity<>(resource, HttpStatus.CREATED);
    }
}