package com.project.order_service.service;

import com.project.order_service.dto.OrderLineItemsDto;
import com.project.order_service.dto.OrderRequest;
import com.project.order_service.model.Order;
import com.project.order_service.model.OrderLinedItems;
import com.project.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;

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

        orderRepository.save(order);
    }

    private OrderLinedItems mapDtoToEntity(OrderLineItemsDto orderLineItemsDto) {
        OrderLinedItems orderLineItems = new OrderLinedItems();

        orderLineItems.setQuantity((orderLineItemsDto.getQuantity()));
        orderLineItems.setPrice(orderLineItemsDto.getPrice());
        orderLineItems.setSkuCode(orderLineItemsDto.getSkuCode());

        return orderLineItems;
    }
}
