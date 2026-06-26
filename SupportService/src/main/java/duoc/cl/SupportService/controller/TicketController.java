package duoc.cl.SupportService.controller;

import duoc.cl.SupportService.dto.TicketDto;
import duoc.cl.SupportService.model.Ticket;
import duoc.cl.SupportService.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/support")
@Tag(name = "Soporte", description = "Gestión de tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @Operation(summary = "Abrir un nuevo ticket")
    @PostMapping
    public ResponseEntity<EntityModel<Ticket>> abrirTicket(@Valid @RequestBody TicketDto dto) {
        Ticket ticket = ticketService.crearTicket(dto);
        EntityModel<Ticket> resource = EntityModel.of(ticket,
                linkTo(methodOn(TicketController.class).verMisTickets(ticket.getUsuarioEmail())).withRel("usuario-tickets"));
        return new ResponseEntity<>(resource, HttpStatus.CREATED);
    }

    @Operation(summary = "Ver tickets por email de usuario")
    @GetMapping("/usuario/{email}")
    public ResponseEntity<CollectionModel<EntityModel<Ticket>>> verMisTickets(@PathVariable String email) {
        List<EntityModel<Ticket>> tickets = ticketService.verTicketsPorUsuario(email).stream()
                .map(t -> EntityModel.of(t, linkTo(methodOn(TicketController.class).verMisTickets(email)).withSelfRel()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(tickets,
                linkTo(methodOn(TicketController.class).verMisTickets(email)).withSelfRel()));
    }

    @Operation(summary = "Actualizar estado de un ticket")
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable int id, @RequestParam String nuevoEstado) {
        try {
            Ticket actualizado = ticketService.actualizarEstado(id, nuevoEstado);
            EntityModel<Ticket> resource = EntityModel.of(actualizado);
            return ResponseEntity.ok(resource);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}