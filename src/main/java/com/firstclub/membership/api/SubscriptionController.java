package com.firstclub.membership.api;

import com.firstclub.membership.subscription.Subscription;
import com.firstclub.membership.subscription.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    public ResponseEntity<Subscription> subscribe(@RequestBody Map<String, Long> body) {
        Subscription sub = subscriptionService.subscribe(
            body.get("userId"), body.get("planId"), body.get("tierId"));
        return ResponseEntity.status(HttpStatus.CREATED).body(sub);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Subscription> getSubscription(@PathVariable Long userId) {
        return ResponseEntity.ok(subscriptionService.getActiveSubscription(userId));
    }

    @PutMapping("/{id}/upgrade")
    public ResponseEntity<Subscription> upgrade(@PathVariable Long id,
                                                  @RequestBody Map<String, Long> body) {
        return ResponseEntity.ok(subscriptionService.upgradeTier(id, body.get("newTierId")));
    }

    @PutMapping("/{id}/downgrade")
    public ResponseEntity<Subscription> downgrade(@PathVariable Long id,
                                                    @RequestBody Map<String, Long> body) {
        return ResponseEntity.ok(subscriptionService.downgradeTier(id, body.get("newTierId")));
    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<Subscription> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionService.cancel(id));
    }
}
