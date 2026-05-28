package com.firstclub.membership.api;

import com.firstclub.membership.order.OrderEventHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderEventHandler orderEventHandler;

    @PostMapping("/events")
    public ResponseEntity<Map<String, String>> recordOrder(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        BigDecimal orderValue = new BigDecimal(body.get("orderValue").toString());
        String cohortId = body.containsKey("cohortId") ? body.get("cohortId").toString() : null;

        orderEventHandler.handleOrder(userId, orderValue, cohortId);
        return ResponseEntity.ok(Map.of("status", "processed"));
    }
}
