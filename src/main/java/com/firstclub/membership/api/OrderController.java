package com.firstclub.membership.api;

import com.firstclub.membership.order.OrderEventHandler;
import com.firstclub.membership.order.OrderRecord;
import com.firstclub.membership.order.OrderRecordRepository;
import com.firstclub.membership.order.OrderResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderEventHandler orderEventHandler;
    private final OrderRecordRepository orderRecordRepository;

    @PostMapping("/events")
    public ResponseEntity<OrderResult> recordOrder(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        BigDecimal orderValue = new BigDecimal(body.get("orderValue").toString());
        String cohortId = body.containsKey("cohortId") ? body.get("cohortId").toString() : null;

        OrderResult result = orderEventHandler.handleOrder(userId, orderValue, cohortId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/history/{userId}")
    public ResponseEntity<Map<String, Object>> getOrderHistory(@PathVariable Long userId) {
        List<OrderRecord> orders = orderRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);
        BigDecimal totalSaved = orderRecordRepository.sumDiscountAmountByUserId(userId);
        return ResponseEntity.ok(Map.of(
            "orders", orders,
            "totalSaved", totalSaved
        ));
    }
}
