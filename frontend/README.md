# FirstClub Membership Frontend

React + Vite + MUI frontend for the FirstClub Membership Program backend.

## Prerequisites

- Node.js 18+
- Backend running at `http://localhost:8080`

## Install & Run

```bash
npm install
npm run dev
```

The dev server runs on `http://localhost:5173`.

## Build

```bash
npm run build
```

## CORS Note

The backend at `http://localhost:8080` must allow CORS from `http://localhost:5173`. The provided backend is already configured to allow this origin.

## Project Layout

```
src/
  api/                  axios client + API modules
    client.js
    plans.js
    subscriptions.js
    orders.js
    admin.js
  components/           per-tab components
    PlansTab.jsx
    SubscribeTab.jsx
    MySubscriptionTab.jsx
    RecordOrderTab.jsx
    AdminTab.jsx
  App.jsx               AppBar + Tabs shell
  main.jsx              Vite entry
```

## Tabs

1. Plans & Pricing - lists all plans, tier pricing matrix, and tier benefits.
2. Subscribe - create a subscription for a user.
3. My Subscription - look up by user ID, upgrade / downgrade / cancel.
4. Record Order - submit a synthetic order event to trigger tier re-evaluation.
5. Admin - create plans, tiers, pricing, criteria, and benefits.
