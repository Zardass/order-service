package az.company.order_service.mapper;

import az.company.order_service.dao.entity.OrderEntity;
import az.company.order_service.model.request.CreateOrderRequest;
import az.company.order_service.model.response.OrderResponse;
import org.mapstruct.Mapper;
import org.springframework.web.bind.annotation.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderEntity toEntity(CreateOrderRequest createOrderRequest);

    OrderResponse toResponse(OrderEntity orderEntity);
}
