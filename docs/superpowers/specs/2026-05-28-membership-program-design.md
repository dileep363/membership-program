# FirstClub Membership Program — Backend Design Spec

**Date:** 2026-05-28  
**Status:** Approved  
**Stack:** Java 17, Spring Boot 3.x, Spring Data JPA, H2 (local), MySQL (prod)

---

## 1. Problem Statement

Build a backend system for FirstClub's tiered membership program. Users subscribe to a billing plan and a membership tier. They receive tier-based benefits on their shopping. Their tier auto-promotes or auto-demotes based on configurable order behavior criteria. All pricing, tier criteria, and benefits are DB-driven and configurable without code changes.

---

## 2. Architecture

**Pattern:** Domain-driven modular monolith (Option B)  
Single Spring Boot deployable, internally partitioned into bounded domains with clean package boundaries. No inter-service network calls. All domain communication via Spring `ApplicationEvents`.

**Database profiles:**
- `local` profile → H2 in-memory (zero setup, demo-ready)
- `prod` profile → MySQL (production)
- Switched via `--spring.profiles.active=prod`

---

## 3. Entity Model

### 3.1 MembershipPlan
Represents a billing cycle option.

| Field | Type | Notes |
|---|---|---|
| id | Long | PK |
| name | String | "Monthly", "Quarterly", "Yearly" |
| durationDays | int | 30, 90, 365 |
| active | boolean | soft delete |

### 3.2 MembershipTier
Represents a benefit level.

| Field | Type | Notes |
|---|---|---|
| id | Long | PK |
| name | String | "SILVER", "GOLD", "PLATINUM" |
| level | int | 1, 2, 3 — used for ordering promotions |
| active | boolean | soft delete |

### 3.3 PlanTierPricing
Pricing matrix: one row per Plan × Tier combination.

| Field | Type | Notes |
|---|---|---|
| id | Long | PK |
| plan | MembershipPlan | FK |
| tier | MembershipTier | FK |
| price | BigDecimal | e.g. 199.00 |
| active | boolean | |

Example matrix:

| Plan | Silver | Gold | Platinum |
|---|---|---|---|
| Monthly | ₹99 | ₹199 | ₹399 |
| Quarterly | ₹249 | ₹499 | ₹999 |
| Yearly | ₹799 | ₹1599 | ₹2999 |

### 3.4 TierCriteriaConfig
Configurable rules for auto-promotion/demotion. One tier can have multiple rows (AND/OR logic).

| Field | Type | Notes |
|---|---|---|
| id | Long | PK |
| tier | MembershipTier | FK |
| criteriaType | Enum | ORDER_COUNT, ORDER_VALUE, COHORT |
| operator | Enum | AND, OR — how to combine multiple criteria for this tier |
| thresholdValue | BigDecimal | e.g. 10 orders or ₹5000 value |
| windowDays | int | rolling evaluation window in days |
| cohortId | String | nullable, used for COHORT type only |

**AND/OR semantics:** All criteria rows for a tier are evaluated. If the combining operator is AND, all must pass. If OR, at least one must pass.

### 3.5 TierBenefitConfig
Benefits unlocked at each tier. Fully configurable.

| Field | Type | Notes |
|---|---|---|
| id | Long | PK |
| tier | MembershipTier | FK |
| benefitType | Enum | FREE_DELIVERY, EXTRA_DISCOUNT, EXCLUSIVE_DEALS, PRIORITY_SUPPORT |
| value | BigDecimal | nullable — discount % for EXTRA_DISCOUNT, null for boolean benefits |
| active | boolean | |

### 3.6 Subscription
A user's active membership record.

| Field | Type | Notes |
|---|---|---|
| id | Long | PK |
| userId | Long | external user reference |
| plan | MembershipPlan | FK |
| tier | MembershipTier | FK |
| status | Enum | ACTIVE, CANCELLED, EXPIRED |
| startDate | LocalDateTime | |
| endDate | LocalDateTime | startDate + plan.durationDays |
| version | Long | @Version — optimistic locking |
| createdAt | LocalDateTime | |
| updatedAt | LocalDateTime | |

### 3.7 UserOrderSummary
Denormalized running totals per user, updated incrementally on each order. Used by TierEvaluationEngine instead of scanning raw order history.

| Field | Type | Notes |
|---|---|---|
| id | Long | PK |
| userId | Long | unique |
| orderCount | int | rolling count within windowDays |
| totalOrderValue | BigDecimal | rolling value within windowDays |
| windowStartDate | LocalDate | start of the current evaluation window |
| cohortId | String | nullable |
| updatedAt | LocalDateTime | |

---

## 4. API Design

### 4.1 Plan & Tier Discovery (public, read-only)

```
GET  /api/v1/plans                            List all active plans with tiers + pricing matrix
GET  /api/v1/plans/{planId}/tiers             List tiers + prices for a specific plan
GET  /api/v1/tiers                            List all active tiers with benefits
GET  /api/v1/tiers/{tierId}/benefits          List benefits for a specific tier
```

### 4.2 Subscription Lifecycle

```
POST   /api/v1/subscriptions                  Subscribe (body: userId, planId, tierId)
GET    /api/v1/subscriptions/{userId}         Get current subscription + expiry + benefits
PUT    /api/v1/subscriptions/{id}/upgrade     Upgrade tier (body: newTierId)
PUT    /api/v1/subscriptions/{id}/downgrade   Downgrade tier (body: newTierId)
DELETE /api/v1/subscriptions/{id}/cancel      Cancel subscription
```

### 4.3 Order Event

```
POST  /api/v1/orders/events                   Record order (body: userId, orderValue, cohortId?)
                                               Triggers async tier re-evaluation
```

### 4.4 Admin / Config

```
POST  /api/v1/admin/plans                     Create plan
POST  /api/v1/admin/tiers                     Create tier
PUT   /api/v1/admin/pricing/{planId}/{tierId} Set price for plan+tier combination
POST  /api/v1/admin/tiers/{tierId}/criteria   Add/update tier criteria config
POST  /api/v1/admin/tiers/{tierId}/benefits   Add/update tier benefit config
```

### 4.5 Key Response Shapes

**GET /api/v1/subscriptions/{userId}**
```json
{
  "subscriptionId": 1,
  "userId": 42,
  "plan": { "name": "Monthly", "durationDays": 30 },
  "tier": { "name": "GOLD", "level": 2 },
  "price": 199.00,
  "status": "ACTIVE",
  "startDate": "2026-05-01T00:00:00",
  "endDate": "2026-05-31T00:00:00",
  "benefits": [
    { "type": "FREE_DELIVERY", "value": null },
    { "type": "EXTRA_DISCOUNT", "value": 10.0 }
  ]
}
```

**GET /api/v1/plans**
```json
[
  {
    "planId": 1,
    "name": "Monthly",
    "durationDays": 30,
    "tiers": [
      { "tierId": 1, "name": "SILVER", "level": 1, "price": 99.00 },
      { "tierId": 2, "name": "GOLD",   "level": 2, "price": 199.00 },
      { "tierId": 3, "name": "PLATINUM","level": 3, "price": 399.00 }
    ]
  }
]
```

---

## 5. Component Design

### 5.1 Package Structure

```
com.firstclub.membership
  ├── plan/
  │     ├── MembershipPlan.java
  │     ├── MembershipTier.java
  │     ├── PlanTierPricing.java
  │     ├── PlanRepository.java
  │     ├── TierRepository.java
  │     ├── PlanTierPricingRepository.java
  │     └── PlanService.java
  ├── subscription/
  │     ├── Subscription.java
  │     ├── SubscriptionRepository.java
  │     └── SubscriptionService.java
  ├── tier/
  │     ├── TierCriteria.java              (interface)
  │     ├── OrderCountCriteria.java
  │     ├── OrderValueCriteria.java
  │     ├── CohortCriteria.java
  │     ├── TierCriteriaFactory.java
  │     ├── TierCriteriaConfig.java
  │     ├── TierCriteriaConfigRepository.java
  │     ├── TierEvaluationEngine.java
  │     └── TierReconciliationJob.java
  ├── benefit/
  │     ├── TierBenefitConfig.java
  │     ├── TierBenefitConfigRepository.java
  │     └── BenefitService.java
  ├── order/
  │     ├── UserOrderSummary.java
  │     ├── UserOrderSummaryRepository.java
  │     ├── OrderEventHandler.java
  │     ├── OrderProcessedEvent.java
  │     └── TierEvaluationListener.java
  └── api/
        ├── PlanController.java
        ├── SubscriptionController.java
        ├── OrderController.java
        └── AdminController.java
```

### 5.2 Tier Evaluation Engine (Strategy Pattern)

```
TierCriteria (interface)
  └── boolean evaluate(UserOrderSummary summary, TierCriteriaConfig config)

Implementations:
  OrderCountCriteria   → summary.orderCount >= config.thresholdValue
  OrderValueCriteria   → summary.totalOrderValue >= config.thresholdValue
  CohortCriteria       → summary.cohortId.equals(config.cohortId)

TierCriteriaFactory
  └── TierCriteria getStrategy(CriteriaType type)
      Returns from a Map<CriteriaType, TierCriteria> (Spring-injected)

TierEvaluationEngine.evaluate(Long userId)
  1. Load UserOrderSummary for userId
  2. Load all active tiers ordered by level DESC (Platinum → Silver)
  3. For each tier, load its TierCriteriaConfig rows
  4. Apply AND/OR operator combining logic across criteria
  5. Return the highest tier the user qualifies for
  6. If no criteria match → return lowest tier (Silver, level=1)
```

Adding a new criterion type = implement `TierCriteria`, register in factory. No existing code changes.

### 5.3 Order Event Flow

```
POST /api/v1/orders/events
  └── OrderEventHandler.handleOrder(OrderRequest)           @Transactional
        1. Load or create UserOrderSummary (SELECT FOR UPDATE)
        2. Increment orderCount, add orderValue
        3. Publish OrderProcessedEvent via ApplicationEventPublisher

@Async @TransactionalEventListener(phase = AFTER_COMMIT)
TierEvaluationListener.onOrderProcessed(OrderProcessedEvent)
  1. Call TierEvaluationEngine.evaluate(userId)
  2. Compare to Subscription.tier
  3. If changed → SubscriptionService.updateTier(subscriptionId, newTier)
```

`@TransactionalEventListener(phase = AFTER_COMMIT)` guarantees tier evaluation only runs after the order summary is durably committed — no dirty reads.

### 5.4 Scheduled Reconciliation Job

```java
@Scheduled(cron = "0 0 2 * * *")  // 2am daily
TierReconciliationJob.run()
  1. Page through all ACTIVE subscriptions (PageRequest, avoid full table load)
  2. For each: TierEvaluationEngine.evaluate(userId)
  3. If tier differs → SubscriptionService.updateTier()
  4. Log all tier changes for audit trail
```

Runs in a dedicated `tierReconciliationExecutor` thread pool, isolated from the web thread pool.

---

## 6. Concurrency Design

### Scenario 1 — Concurrent order events for the same user
Two orders arrive simultaneously, both try to update `UserOrderSummary`.

**Solution:** `UserOrderSummary` row is loaded with `SELECT FOR UPDATE` (pessimistic lock) inside the `@Transactional` `handleOrder` method. Only one update proceeds at a time. Tier evaluation after commit is idempotent — the second evaluation sees the already-correct tier and makes no change.

### Scenario 2 — Scheduled job + live order event collide on tier update
Both try to call `updateTier()` on the same `Subscription` row simultaneously.

**Solution:** `Subscription.version` is annotated `@Version`. JPA optimistic locking ensures one write wins. The loser gets `OptimisticLockException`, retries once with a fresh read — by then the tier is already correct and no update is needed.

---

## 7. Data Seeding (local profile)

On startup (H2 local profile), `DataInitializer` seeds:
- 3 plans: Monthly (30d), Quarterly (90d), Yearly (365d)
- 3 tiers: Silver (level=1), Gold (level=2), Platinum (level=3)
- 9 pricing rows: full Plan × Tier matrix
- Default tier criteria: Gold requires orderCount > 5 OR orderValue > 2000 in 30 days; Platinum requires orderCount > 20 AND orderValue > 10000 in 30 days
- Default benefits: Silver=FREE_DELIVERY; Gold=FREE_DELIVERY+10% discount; Platinum=FREE_DELIVERY+15% discount+PRIORITY_SUPPORT

---

## 8. Tech Stack

| Concern | Choice |
|---|---|
| Framework | Spring Boot 3.x |
| Language | Java 17 |
| ORM | Spring Data JPA (Hibernate) |
| DB (local) | H2 in-memory |
| DB (prod) | MySQL 8.x |
| Migrations | Flyway |
| Build | Maven |
| Async | Spring `@Async` + `ApplicationEventPublisher` |
| Scheduling | Spring `@Scheduled` |
| Locking | Optimistic (`@Version`) + Pessimistic (`SELECT FOR UPDATE`) |
| Testing | JUnit 5 + Spring Boot Test |

---

## 9. Error Handling

- `SubscriptionAlreadyActiveException` — user tries to subscribe when already active
- `PlanTierPricingNotFoundException` — requested plan+tier combination has no price configured
- `SubscriptionNotFoundException` — subscription ID not found
- `InvalidTierTransitionException` — upgrade/downgrade to same or invalid tier
- All errors return RFC 7807 Problem JSON via `@ControllerAdvice`
