package az.company.order_service.client;

import az.company.order_service.model.response.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "inventory-service", url = "http://localhost:8082/api/v1/inventory")
public interface InventoryClient {

    @GetMapping("/id/{id}")
    ProductResponse getById(@PathVariable Long id);

    @PutMapping("/{id}/reduce")
    void reduceQuantity(@PathVariable Long id, @RequestParam int quantity);
}

