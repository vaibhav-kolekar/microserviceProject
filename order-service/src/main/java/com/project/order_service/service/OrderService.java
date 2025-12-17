package com.project.order_service.service;

import com.project.order_service.dto.InventoryResponse;
import com.project.order_service.dto.OrderLineItemsDto;
import com.project.order_service.dto.OrderRequest;
import com.project.order_service.model.Order;
import com.project.order_service.model.OrderLinedItems;
import com.project.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final WebClient webClient;

    public void placeOrder(OrderRequest orderRequest){
        if (orderRequest == null || orderRequest.getOrderLineItemsDto() == null || orderRequest.getOrderLineItemsDto().isEmpty()) {
            throw new IllegalArgumentException("Order request must contain at least one order line item");
        }
        
        Order order = new Order();
        order.setOrderNumber(UUID.randomUUID().toString());
        List<OrderLinedItems> orderLinedItemsList =
        orderRequest.getOrderLineItemsDto()
                .stream()
                .map(this::mapDtoToEntity)
                .toList();

        order.setOrderLinedItemsList(orderLinedItemsList);

        List<String> skuCodes= order.getOrderLinedItemsList().stream()
                .map(OrderLinedItems::getSkuCode)
                .toList();

        InventoryResponse[] inventoryResponses = webClient.get()
                .uri("http://localhost:8082/api/inventory",
                        uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build())
                .retrieve()
                .bodyToMono(InventoryResponse[].class)
                .block();

        if (inventoryResponses == null || inventoryResponses.length == 0) {
            throw new IllegalArgumentException("No inventory information available for the requested products");
        }
        
        boolean allProductsInStocks = Arrays.stream(inventoryResponses)
                .allMatch(response -> Boolean.TRUE.equals(response.getIsInStock()));

        if (allProductsInStocks){
            orderRepository.save((order));
        }else {
            throw new IllegalArgumentException("Product is not in stock. Please try again later!");
        }
    }

    private OrderLinedItems mapDtoToEntity(OrderLineItemsDto orderLineItemsDto) {
        OrderLinedItems orderLineItems = new OrderLinedItems();

        orderLineItems.setQuantity((orderLineItemsDto.getQuantity()));
        orderLineItems.setPrice(orderLineItemsDto.getPrice());
        orderLineItems.setSkuCode(orderLineItemsDto.getSkuCode());

        return orderLineItems;
    }
}
