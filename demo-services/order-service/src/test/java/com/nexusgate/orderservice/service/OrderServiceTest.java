package com.nexusgate.orderservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.nexusgate.orderservice.model.CustomerOrder;
import com.nexusgate.orderservice.repository.CustomerOrderRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class OrderServiceTest {
    private final CustomerOrderRepository repository = mock(CustomerOrderRepository.class);
    private final OrderService service = new OrderService(repository);

    @Test void movesPlacedOrderToConfirmed() {
        CustomerOrder order = new CustomerOrder(1L, new BigDecimal("12.00"), "demo");
        when(repository.findById(1L)).thenReturn(Optional.of(order));
        assertEquals(CustomerOrder.Status.CONFIRMED, service.changeStatus(1L, CustomerOrder.Status.CONFIRMED).getStatus());
    }

    @Test void rejectsTransitionBackToPlaced() {
        CustomerOrder order = new CustomerOrder(1L, new BigDecimal("12.00"), "demo");
        when(repository.findById(1L)).thenReturn(Optional.of(order));
        assertThrows(IllegalArgumentException.class, () -> service.changeStatus(1L, CustomerOrder.Status.PLACED));
    }
}
