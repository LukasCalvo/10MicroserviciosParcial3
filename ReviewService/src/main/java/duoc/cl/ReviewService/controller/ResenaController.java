package duoc.cl.ReviewService.controller;

import duoc.cl.ReviewService.dto.ResenaDto;
import duoc.cl.ReviewService.model.Resena;
import duoc.cl.ReviewService.service.ResenaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/reviews")
@Tag(name = "Reseñas", description = "Gestión de reseñas de juegos")
public class ResenaController {

    @Autowired
    private ResenaService resenaService;

    @Operation(summary = "Agregar una nueva reseña")
    @PostMapping
    public ResponseEntity<EntityModel<Resena>> agregarResena(@Valid @RequestBody ResenaDto dto) {
        Resena nueva = resenaService.crearResena(dto);
        EntityModel<Resena> resource = EntityModel.of(nueva,
                linkTo(methodOn(ResenaController.class).verResenasDeJuego(nueva.getJuegoId())).withRel("juego-resenas"));
        return new ResponseEntity<>(resource, HttpStatus.CREATED);
    }

    @Operation(summary = "Ver reseñas de un juego")
    @GetMapping("/juego/{juegoId}")
    public ResponseEntity<CollectionModel<EntityModel<Resena>>> verResenasDeJuego(@PathVariable int juegoId) {
        List<EntityModel<Resena>> resenas = resenaService.obtenerResenasPorJuego(juegoId).stream()
                .map(r -> EntityModel.of(r, linkTo(methodOn(ResenaController.class).verResenasDeJuego(juegoId)).withSelfRel()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(resenas,
                linkTo(methodOn(ResenaController.class).verResenasDeJuego(juegoId)).withSelfRel()));
    }

    @Operation(summary = "Ver promedio de puntaje de un juego")
    @GetMapping("/juego/{juegoId}/promedio")
    public ResponseEntity<Double> verPromedioDeJuego(@PathVariable int juegoId) {
        return ResponseEntity.ok(resenaService.obtenerPromedioJuego(juegoId));
    }
}