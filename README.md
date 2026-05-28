# FirstClub Membership Program

A tiered membership backend with a React frontend. Users subscribe to billing plans (Monthly / Quarterly / Yearly) and membership tiers (Silver / Gold / Platinum). Tier auto-promotion and demotion happens based on order history. Discounts apply automatically on orders based on the user's active tier.

---

## Project Structure

```
membership-program/
  ├── src/              Backend — Spring Boot (Java 17)
  ├── pom.xml           Maven build file
  ├── frontend/         Frontend — React + Vite + MUI
  └── docs/             Design spec and implementation plan
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17 or higher |
| Maven | 3.8+ |
| Node.js | 18+ |
| npm | 9+ |

---

## Running the Backend

```bash
# From the project root
mvn spring-boot:run
```

The backend starts on **http://localhost:8080**

- Uses **H2 in-memory database** by default (no setup required)
- Flyway migrations run automatically on startup
- Seed data loads automatically (3 plans, 3 tiers, pricing matrix, criteria, benefits)

To verify it is running:
```bash
curl http://localhost:8080/api/v1/plans
```

---

## Running the Frontend

Open a second terminal:

```bash
cd frontend
npm install       # first time only
npm run dev
```

The frontend starts on **http://localhost:5173**

Make sure the backend is running before opening the frontend.

---

## How to Test Locally

### Step 1 — Browse Plans & Pricing
- Open http://localhost:5173
- **Tab 1: Plans & Pricing** loads automatically
- Shows Monthly / Quarterly / Yearly plans with Silver / Gold / Platinum pricing
- Shows tier benefits (FREE_DELIVERY, EXTRA_DISCOUNT %, PRIORITY_SUPPORT)

### Step 2 — Create a Subscription
- Go to **Tab 2: Subscribe**
- Enter User ID: `42`
- Select Plan: `Monthly`
- Select Tier: `Gold` (₹199)
- Click **Subscribe**
- Green success message appears

### Step 3 — View Your Subscription
- Go to **Tab 3: My Subscription**
- Enter User ID: `42` → click **Look Up**
- See plan, tier, locked price, start/end dates
- Order history table appears below (empty initially)

### Step 4 — Record an Order
- Go to **Tab 4: Record Order**
- Enter User ID: `42`, Order Value: `1000`
- Click **Record Order**
- See discount breakdown:
  - Original: ₹1000
  - Gold discount (10%): -₹100
  - You Pay: ₹900
  - Saved: ₹100

### Step 5 — Check Savings in Subscription
- Go back to **Tab 3: My Subscription**
- Look Up user `42` again
- Order History table shows the order with discount applied
- **Total Saved** chip shows cumulative savings

### Step 6 — Test Tier Auto-Promotion
- Record multiple orders to cross the Gold → Platinum threshold
  - Platinum criteria: order count > 20 AND total value > ₹10,000
- After enough orders the tier updates automatically (async, may take a second)
- Look up the subscription again to see the updated tier

### Step 7 — Admin Operations
- Go to **Tab 5: Admin Panel**
- **Create Plan** — add a new billing plan
- **Create Tier** — add a new tier level
- **Set Pricing** — set price for any plan + tier combination
- **Add Tier Criteria** — configure auto-promotion rules
- **Add Tier Benefit** — configure benefits per tier

---

## Accessing the H2 Database

While the backend is running, open:

**http://localhost:8080/h2-console**

Use these connection details:

| Field | Value |
|-------|-------|
| JDBC URL | `jdbc:h2:mem:membershipdb` |
| User Name | `sa` |
| Password | *(leave empty)* |

Click **Connect**.

### Useful SQL Queries

```sql
-- View all plans
SELECT * FROM MEMBERSHIP_PLAN;

-- View all tiers
SELECT * FROM MEMBERSHIP_TIER;

-- View pricing matrix
SELECT p.name AS plan, t.name AS tier, ptp.price
FROM PLAN_TIER_PRICING ptp
JOIN MEMBERSHIP_PLAN p ON ptp.plan_id = p.id
JOIN MEMBERSHIP_TIER t ON ptp.tier_id = t.id
WHERE ptp.active = TRUE;

-- View all subscriptions
SELECT s.id, s.user_id, p.name AS plan, t.name AS tier,
       s.locked_price, s.status, s.start_date, s.end_date
FROM SUBSCRIPTION s
JOIN MEMBERSHIP_PLAN p ON s.plan_id = p.id
JOIN MEMBERSHIP_TIER t ON s.tier_id = t.id;

-- View order history with savings
SELECT user_id, original_amount, discount_pct,
       discount_amount, final_amount, created_at
FROM ORDER_RECORD
ORDER BY created_at DESC;

-- View total savings per user
SELECT user_id, SUM(discount_amount) AS total_saved
FROM ORDER_RECORD
GROUP BY user_id;

-- View tier criteria config
SELECT t.name AS tier, tc.criteria_type, tc.operator,
       tc.threshold_value, tc.window_days
FROM TIER_CRITERIA_CONFIG tc
JOIN MEMBERSHIP_TIER t ON tc.tier_id = t.id;
```

---

## API Endpoints

### Plans & Tiers
| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/v1/plans/overview` | All plans, tiers, pricing, benefits in one call |
| GET | `/api/v1/plans` | List active plans |
| GET | `/api/v1/plans/{planId}/tiers` | Pricing rows for a plan |
| GET | `/api/v1/tiers` | List active tiers |
| GET | `/api/v1/tiers/{tierId}/benefits` | Benefits for a tier |

### Subscriptions
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/v1/subscriptions` | Subscribe `{ userId, planId, tierId }` |
| GET | `/api/v1/subscriptions/{userId}` | Get active subscription |
| PUT | `/api/v1/subscriptions/{id}/upgrade` | Upgrade tier `{ newTierId }` |
| PUT | `/api/v1/subscriptions/{id}/downgrade` | Downgrade tier `{ newTierId }` |
| DELETE | `/api/v1/subscriptions/{id}/cancel` | Cancel subscription |

### Orders
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/v1/orders/events` | Record order `{ userId, orderValue, cohortId? }` |
| GET | `/api/v1/orders/history/{userId}` | Order history + total savings |

### Admin
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/v1/admin/plans` | Create plan |
| POST | `/api/v1/admin/tiers` | Create tier |
| PUT | `/api/v1/admin/pricing/{planId}/{tierId}` | Set price |
| POST | `/api/v1/admin/tiers/{tierId}/criteria` | Add tier criteria |
| POST | `/api/v1/admin/tiers/{tierId}/benefits` | Add tier benefit |

---

## Default Seed Data

| Plan | Silver | Gold | Platinum |
|------|--------|------|----------|
| Monthly (30d) | ₹99 | ₹199 | ₹399 |
| Quarterly (90d) | ₹249 | ₹499 | ₹999 |
| Yearly (365d) | ₹799 | ₹1599 | ₹2999 |

**Tier Benefits:**
- Silver: FREE_DELIVERY
- Gold: FREE_DELIVERY + 10% EXTRA_DISCOUNT
- Platinum: FREE_DELIVERY + 15% EXTRA_DISCOUNT + PRIORITY_SUPPORT

**Auto-promotion Criteria:**
- Gold: order count > 5 OR total order value > ₹2,000 (30-day window)
- Platinum: order count > 20 AND total order value > ₹10,000 (30-day window)
