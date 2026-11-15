package lab1.service;

import lab1.domain.Order;
import lab1.domain.OrderItem;
import lab1.domain.Product;
import lab1.exception.OrderNotFoundException;
import lab1.exception.ProductNotFoundException;
import lab1.repository.OrderRepository;
import lab1.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    /** All items are saved together with the order, or nothing is saved. */
    @Transactional
    public Order createOrder(Order order) {
        order.setId(null);
        for (OrderItem item : order.getItems()) {
            Long productId = item.getProduct().getId();
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException(productId));
            item.setProduct(product);
            item.setOrder(order);
        }
        order.setNaturalOrderId(UUID.randomUUID().toString());
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public Order getOrderByNaturalId(String naturalOrderId) {
        return orderRepository.findByNaturalOrderId(naturalOrderId)
                .orElseThrow(() -> new OrderNotFoundException(naturalOrderId));
    }

    /** Idempotent: deleting an order that does not exist leaves the state unchanged. */
    @Transactional
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
}
