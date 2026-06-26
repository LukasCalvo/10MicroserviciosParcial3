package duoc.cl.InventoryService.Controller;

import duoc.cl.InventoryService.dto.GameKeyDTO;
import duoc.cl.InventoryService.Model.GameKey;
import duoc.cl.InventoryService.Service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/inventory")
@Tag(name = "Inventario", description = "Gestión de claves de juegos")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @Operation(summary = "Registrar nueva clave en inventario")
    @PostMapping
    public ResponseEntity<EntityModel<GameKey>> agregarKeyAlInventario(@Valid @RequestBody GameKeyDTO dto) {
        GameKey creada = service.registrarKey(dto);
        EntityModel<GameKey> resource = EntityModel.of(creada,
                linkTo(methodOn(InventoryController.class).consultarStock(creada.getJuegoId())).withRel("stock"));
        return new ResponseEntity<>(resource, HttpStatus.CREATED);
    }

    @Operation(summary = "Consultar stock disponible por ID de juego")
    @GetMapping("/stock/game/{juegoId}")
    public ResponseEntity<Long> consultarStock(@PathVariable long juegoId) {
        long stock = service.obtenerStockDisponible(juegoId);
        return ResponseEntity.ok(stock);
    }

    @Operation(summary = "Despachar una clave de juego")
    @PostMapping("/dispatch/game/{juegoId}")
    public ResponseEntity<EntityModel<GameKey>> despacharKeyJuego(@PathVariable long juegoId) {
        GameKey keyDespachada = service.despacharKey(juegoId);
        EntityModel<GameKey> resource = EntityModel.of(keyDespachada,
                linkTo(methodOn(InventoryController.class).consultarStock(juegoId)).withRel("stock"));
        return ResponseEntity.ok(resource);
    }
}