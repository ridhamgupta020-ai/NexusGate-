package com.nexusgate.product.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.nexusgate.product.dto.ProductRequest;
import com.nexusgate.product.model.Product;
import com.nexusgate.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ProductServiceTest {
    private final ProductRepository repository = mock(ProductRepository.class);
    private final ProductService service = new ProductService(repository);

    @Test void createsProductThroughRepository() {
        var request = new ProductRequest("Keyboard", "Mechanical", "Peripherals", new BigDecimal("99.00"));
        when(repository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Product result = service.create(request);
        assertEquals("Keyboard", result.getName());
        assertEquals(new BigDecimal("99.00"), result.getPrice());
        verify(repository).save(any(Product.class));
    }

    @Test void missingProductIsRejected() {
        when(repository.findById(77L)).thenReturn(Optional.empty());
        assertThrows(jakarta.persistence.EntityNotFoundException.class, () -> service.get(77L));
    }
}
