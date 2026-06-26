package duoc.cl.SellerService.Controller;

import duoc.cl.SellerService.DTO.*;
import duoc.cl.SellerService.Entity.*;
import duoc.cl.SellerService.Service.SellerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/v1/sellers")
@RequiredArgsConstructor
@Tag(name = "Vendedores", description = "Gestión de vendedores y sus ofertas")
public class SellerController {

    private final SellerService sellerService;

    @Operation(summary = "Registrar un nuevo vendedor")
    @PostMapping
    public ResponseEntity<EntityModel<Seller>> registerSeller(@Valid @RequestBody SellerRequestDTO dto) {
        Seller newSeller = sellerService.createSeller(dto);
        EntityModel<Seller> resource = EntityModel.of(newSeller,
                linkTo(methodOn(SellerController.class).getSellerOffers(newSeller.getId())).withRel("offers"));
        return new ResponseEntity<>(resource, HttpStatus.CREATED);
    }

    @Operation(summary = "Crear una nueva oferta para un vendedor")
    @PostMapping("/{id}/offers")
    public ResponseEntity<EntityModel<SellerOffer>> createOffer(
            @PathVariable("id") Long sellerId,
            @Valid @RequestBody OfferRequestDTO dto) {
        SellerOffer newOffer = sellerService.createOffer(sellerId, dto);
        EntityModel<SellerOffer> resource = EntityModel.of(newOffer,
                linkTo(methodOn(SellerController.class).getSellerOffers(sellerId)).withRel("seller-offers"));
        return new ResponseEntity<>(resource, HttpStatus.CREATED);
    }

    @Operation(summary = "Obtener ofertas activas de un vendedor")
    @GetMapping("/{id}/offers")
    public ResponseEntity<CollectionModel<EntityModel<SellerOffer>>> getSellerOffers(@PathVariable("id") Long sellerId) {
        List<EntityModel<SellerOffer>> offers = sellerService.getActiveOffersBySeller(sellerId).stream()
                .map(o -> EntityModel.of(o, linkTo(methodOn(SellerController.class).getSellerOffers(sellerId)).withSelfRel()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(offers,
                linkTo(methodOn(SellerController.class).getSellerOffers(sellerId)).withSelfRel()));
    }
}