package duoc.cl.GameCatalog.controller;

import duoc.cl.GameCatalog.dto.JuegoDto;
import duoc.cl.GameCatalog.model.Juego;
import duoc.cl.GameCatalog.service.JuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
@RequestMapping("/api/v1/juegos")
@Tag(name = "Catálogo de Juegos", description = "Operaciones para gestionar los videojuegos de la tienda")
public class JuegoController {

    @Autowired
    private JuegoService juegoService;

    @Operation(summary = "Listar todos los juegos")
    @ApiResponse(responseCode = "200", description = "Lista de juegos obtenida con éxito")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Juego>>> listarJuegos() {
        List<EntityModel<Juego>> juegos = juegoService.getJuegos().stream()
                .map(juego -> EntityModel.of(juego,
                        linkTo(methodOn(JuegoController.class).obtenerPorId(juego.getId())).withSelfRel(),
                        linkTo(methodOn(JuegoController.class).listarJuegos()).withRel("juegos")))
                .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(juegos,
                linkTo(methodOn(JuegoController.class).listarJuegos()).withSelfRel()));
    }

    @Operation(summary = "Crear un nuevo juego")
    @ApiResponse(responseCode = "201", description = "Juego creado con éxito")
    @PostMapping
    public ResponseEntity<EntityModel<Juego>> crearJuego(@Valid @RequestBody JuegoDto juegoDTO) {
        Juego juego = new Juego();
        juego.setNombre(juegoDTO.getNombre());
        juego.setDescripcion(juegoDTO.getDescripcion());
        juego.setGenero(juegoDTO.getGenero());
        juego.setPrecio(juegoDTO.getPrecio());

        Juego juegoCreado = juegoService.saveJuego(juego);

        EntityModel<Juego> resource = EntityModel.of(juegoCreado,
                linkTo(methodOn(JuegoController.class).obtenerPorId(juegoCreado.getId())).withSelfRel(),
                linkTo(methodOn(JuegoController.class).listarJuegos()).withRel("juegos"));

        return ResponseEntity.status(HttpStatus.CREATED).body(resource);
    }

    @Operation(summary = "Obtener un juego por su ID")
    @ApiResponse(responseCode = "200", description = "Juego encontrado")
    @ApiResponse(responseCode = "404", description = "Juego no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Juego>> obtenerPorId(@PathVariable Long id) {
        Juego juego = juegoService.getJuegoById(id);
        if (juego != null) {
            EntityModel<Juego> resource = EntityModel.of(juego,
                    linkTo(methodOn(JuegoController.class).obtenerPorId(id)).withSelfRel(),
                    linkTo(methodOn(JuegoController.class).listarJuegos()).withRel("juegos"));
            return ResponseEntity.ok(resource);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Verificar si un juego existe")
    @GetMapping("/validate/{id}")
    public boolean verificarSiJuegoExiste(@PathVariable Long id) {
        return juegoService.getJuegoById(id) != null;
    }

    @Operation(summary = "Obtener el precio de un juego")
    @ApiResponse(responseCode = "200", description = "Precio obtenido")
    @ApiResponse(responseCode = "404", description = "Juego no encontrado")
    @GetMapping("/{id}/price")
    public ResponseEntity<Double> obtenerPrecio(@PathVariable Long id) {
        Juego juego = juegoService.getJuegoById(id);
        if (juego != null) {
            return ResponseEntity.ok(juego.getPrecio());
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Actualizar un juego")
    @ApiResponse(responseCode = "200", description = "Juego actualizado")
    @ApiResponse(responseCode = "404", description = "Juego no encontrado")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Juego>> actualizarJuego(@PathVariable Long id, @Valid @RequestBody JuegoDto juegoDTO) {
        Juego juegoParaActualizar = new Juego();
        juegoParaActualizar.setNombre(juegoDTO.getNombre());
        juegoParaActualizar.setDescripcion(juegoDTO.getDescripcion());
        juegoParaActualizar.setGenero(juegoDTO.getGenero());
        juegoParaActualizar.setPrecio(juegoDTO.getPrecio());

        Juego juegoActualizado = juegoService.updateJuego(id, juegoParaActualizar);

        if (juegoActualizado != null) {
            EntityModel<Juego> resource = EntityModel.of(juegoActualizado,
                    linkTo(methodOn(JuegoController.class).obtenerPorId(juegoActualizado.getId())).withSelfRel(),
                    linkTo(methodOn(JuegoController.class).listarJuegos()).withRel("juegos"));
            return ResponseEntity.ok(resource);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar un juego")
    @ApiResponse(responseCode = "204", description = "Juego eliminado")
    @ApiResponse(responseCode = "404", description = "Juego no encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarJuego(@PathVariable Long id) {
        boolean eliminado = juegoService.deleteJuego(id);
        if (eliminado) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}