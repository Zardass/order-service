package az.company.order_service.service;
import az.company.order_service.config.RabbitMQConfig;
import az.company.order_service.client.InventoryClient;
import az.company.order_service.dao.entity.OrderEntity;
import az.company.order_service.dao.repository.OrderRepository;
import az.company.order_service.mapper.OrderMapper;
import az.company.order_service.model.dto.OrderEventDto;
import az.company.order_service.model.request.CreateOrderRequest;
import az.company.order_service.model.response.OrderResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final OrderMapper     orderMapper;
    private final RabbitTemplate  rabbitTemplate;
    private final ObjectMapper objectMapper;

    public OrderResponse createOrder(CreateOrderRequest createOrderRequest) {
        var product = inventoryClient.getById(createOrderRequest.getProductId());

        if (product.getQuantity() < createOrderRequest.getQuantity()) {
            throw new RuntimeException("Product quantity less than order quantity");
        }

        inventoryClient.reduceQuantity(
                createOrderRequest.getProductId(),
                createOrderRequest.getQuantity()
        );

        OrderEntity orderEntity = orderMapper.toEntity(createOrderRequest);
        orderEntity.setStatus("CREATED");
        orderEntity.setCreatedAt(LocalDateTime.now());

        var orderSave = orderRepository.save(orderEntity);

        OrderEventDto orderEventDto = new OrderEventDto(
                orderSave.getId(),
                orderSave.getProductId(),
                orderSave.getQuantity()
        );

        try {
            String json = objectMapper.writeValueAsString(orderEventDto);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ROUTING_KEY,
                    json
            );
        } catch (Exception e) {
            throw new RuntimeException("Mesaj göndərilə bilmədi", e);
        }
        return orderMapper.toResponse(orderSave);
    }

    public OrderResponse getOrderById(Long orderId) {
        var orderEntity = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return orderMapper.toResponse(orderEntity);
    }
}