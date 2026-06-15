package az.company.order_service.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
public class OrderResponse {
    private Long id;

    private Long productId;
    private int quantity;
    private String status;
    private LocalDateTime createdAt;

}
