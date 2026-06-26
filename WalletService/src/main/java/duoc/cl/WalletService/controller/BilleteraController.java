package duoc.cl.WalletService.controller;

import duoc.cl.WalletService.dto.TransaccionDto;
import duoc.cl.WalletService.model.Billetera;
import duoc.cl.WalletService.service.BilleteraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/wallet")
@Tag(name = "Billetera Digital", description = "Operaciones para gestionar saldos y transacciones de los usuarios")
public class BilleteraController {

    @Autowired
    private BilleteraService billeteraService;

    @Operation(summary = "Ver el saldo de una billetera por email")
    @ApiResponse(responseCode = "200", description = "Saldo obtenido con éxito")
    @GetMapping("/{email}")
    public ResponseEntity<EntityModel<Billetera>> verSaldo(@PathVariable String email) {
        Billetera billetera = billeteraService.obtenerBilletera(email);

        EntityModel<Billetera> resource = EntityModel.of(billetera,
                linkTo(methodOn(BilleteraController.class).verSaldo(email)).withSelfRel());

        return ResponseEntity.ok(resource);
    }

    @Operation(summary = "Verificar fondos disponibles")
    @GetMapping("/validate-balance")
    public boolean verifyFunds(@RequestParam String customerId, @RequestParam Double amount) {
        Billetera billetera = billeteraService.obtenerBilletera(customerId);
        return billetera.getSaldo() >= amount;
    }

    @Operation(summary = "Procesar una transacción (recarga o cobro)")
    @ApiResponse(responseCode = "200", description = "Transacción procesada correctamente")
    @ApiResponse(responseCode = "400", description = "Error en la transacción (ej. saldo insuficiente)")
    @PostMapping("/transaccion")
    public ResponseEntity<?> procesarTransaccion(@Valid @RequestBody TransaccionDto transaccion) {
        try {
            Billetera actualizada = billeteraService.procesarTransaccion(transaccion);

            EntityModel<Billetera> resource = EntityModel.of(actualizada);

            return ResponseEntity.ok(resource);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}