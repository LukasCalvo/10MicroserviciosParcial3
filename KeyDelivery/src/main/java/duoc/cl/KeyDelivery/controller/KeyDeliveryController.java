package duoc.cl.KeyDelivery.controller;

import duoc.cl.KeyDelivery.dto.KeyDeliveryResponseDTO;
import duoc.cl.KeyDelivery.service.KeyDeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/deliveries")
@RequiredArgsConstructor
@Tag(name = "Key Delivery", description = "Gestión de entrega de claves")
public class KeyDeliveryController {

    private final KeyDeliveryService keyDeliveryService;

    @Operation(summary = "Obtener clave entregada por ID de orden")
    @GetMapping("/order/{orderId}")
    public ResponseEntity<EntityModel<KeyDeliveryResponseDTO>> getDeliveryKeyByOrder(@PathVariable Long orderId) {
        KeyDeliveryResponseDTO response = keyDeliveryService.getDeliveryByOrder(orderId);
        EntityModel<KeyDeliveryResponseDTO> resource = EntityModel.of(response,
                linkTo(methodOn(KeyDeliveryController.class).getDeliveryKeyByOrder(orderId)).withSelfRel());
        return ResponseEntity.ok(resource);
    }
}