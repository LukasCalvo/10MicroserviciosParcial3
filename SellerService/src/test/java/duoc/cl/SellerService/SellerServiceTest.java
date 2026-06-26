package duoc.cl.SellerService;

import duoc.cl.SellerService.DTO.OfferRequestDTO;
import duoc.cl.SellerService.DTO.SellerRequestDTO;
import duoc.cl.SellerService.Entity.Seller;
import duoc.cl.SellerService.Entity.SellerOffer;
import duoc.cl.SellerService.OpenFeign.GameCatalogClient;
import duoc.cl.SellerService.Repository.OfferRepository;
import duoc.cl.SellerService.Repository.SellerRepository;
import duoc.cl.SellerService.Service.SellerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SellerServiceTest {

    @Mock
    private SellerRepository sellerRepository;

    @Mock
    private OfferRepository offerRepository;

    @Mock
    private GameCatalogClient gameCatalogClient;

    @InjectMocks
    private SellerService sellerService;

    @Test
    void testCreateSeller_Exito() {
        SellerRequestDTO dto = new SellerRequestDTO();
        dto.setStoreName("Tienda Gamer");

        Seller saved = new Seller();
        saved.setId(1L);
        when(sellerRepository.save(any(Seller.class))).thenReturn(saved);

        Seller result = sellerService.createSeller(dto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void testCreateOffer_Exito() {
        Long sellerId = 1L;
        OfferRequestDTO dto = new OfferRequestDTO();
        dto.setGameId(10L);
        dto.setPrice(100.0);
        dto.setStock(5);

        Seller seller = new Seller();
        seller.setId(sellerId);

        when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(seller));
        when(gameCatalogClient.checkGameExists(10L)).thenReturn(true);

        SellerOffer offer = new SellerOffer();
        when(offerRepository.save(any(SellerOffer.class))).thenReturn(offer);

        SellerOffer result = sellerService.createOffer(sellerId, dto);

        assertNotNull(result);
        verify(offerRepository, times(1)).save(any(SellerOffer.class));
    }
}