import { useState, useEffect } from 'react';
import {
  Box,
  TextField,
  Button,
  Card,
  CardContent,
  Typography,
  Chip,
  Stack,
  Alert,
  Snackbar,
  CircularProgress,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  MenuItem,
  Divider,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
} from '@mui/material';
import {
  getSubscription,
  upgradeSubscription,
  downgradeSubscription,
  cancelSubscription,
} from '../api/subscriptions';
import { getTiers } from '../api/plans';
import { getOrderHistory } from '../api/orders';

export default function MySubscriptionTab() {
  const [userId, setUserId] = useState('');
  const [subscription, setSubscription] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  const [tiers, setTiers] = useState([]);
  const [upgradeOpen, setUpgradeOpen] = useState(false);
  const [downgradeOpen, setDowngradeOpen] = useState(false);
  const [cancelOpen, setCancelOpen] = useState(false);
  const [newTierId, setNewTierId] = useState('');
  const [orderHistory, setOrderHistory] = useState(null);

  useEffect(() => {
    getTiers().then(setTiers).catch(() => {});
  }, []);

  const lookup = async () => {
    setError(null);
    setSubscription(null);
    setLoading(true);
    try {
      const [data, history] = await Promise.all([
        getSubscription(Number(userId)),
        getOrderHistory(Number(userId)),
      ]);
      setSubscription(data);
      setOrderHistory(history);
    } catch (err) {
      setError(err.response?.data?.detail || err.response?.data?.message || err.message || 'Not found');
    } finally {
      setLoading(false);
    }
  };

  const refresh = async () => {
    try {
      const [data, history] = await Promise.all([
        getSubscription(Number(userId)),
        getOrderHistory(Number(userId)),
      ]);
      setSubscription(data);
      setOrderHistory(history);
    } catch {}
  };

  const handleUpgrade = async () => {
    try {
      await upgradeSubscription(subscription.id, Number(newTierId));
      setSuccess('Subscription upgraded');
      setUpgradeOpen(false);
      setNewTierId('');
      await refresh();
    } catch (err) {
      setError(err.response?.data?.detail || err.response?.data?.message || err.message);
    }
  };

  const handleDowngrade = async () => {
    try {
      await downgradeSubscription(subscription.id, Number(newTierId));
      setSuccess('Subscription downgraded');
      setDowngradeOpen(false);
      setNewTierId('');
      await refresh();
    } catch (err) {
      setError(err.response?.data?.detail || err.response?.data?.message || err.message);
    }
  };

  const handleCancel = async () => {
    try {
      await cancelSubscription(subscription.id);
      setSuccess('Subscription cancelled');
      setCancelOpen(false);
      await refresh();
    } catch (err) {
      setError(err.response?.data?.detail || err.response?.data?.message || err.message);
    }
  };

  const formatDate = (dt) => dt ? new Date(dt).toLocaleDateString() : '-';

  return (
    <Box>
      <Typography variant="h5" sx={{ mb: 2 }}>My Subscription</Typography>
      <Stack direction="row" spacing={2} sx={{ mb: 2 }}>
        <TextField
          label="User ID"
          type="number"
          value={userId}
          onChange={(e) => setUserId(e.target.value)}
        />
        <Button variant="contained" onClick={lookup} disabled={!userId || loading}>
          {loading ? <CircularProgress size={20} /> : 'Look Up'}
        </Button>
      </Stack>

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      {subscription && (
        <Card>
          <CardContent>
            <Stack direction="row" spacing={2} alignItems="center" sx={{ mb: 2 }}>
              <Typography variant="h6">
                {subscription.plan?.name} — {subscription.tier?.name}
              </Typography>
              <Chip
                label={subscription.status}
                color={subscription.status === 'ACTIVE' ? 'success' : 'default'}
              />
            </Stack>
            <Typography variant="body2">Subscription ID: {subscription.id}</Typography>
            <Typography variant="body2">User ID: {subscription.userId}</Typography>
            <Typography variant="body2">Plan: {subscription.plan?.name} ({subscription.plan?.durationDays} days)</Typography>
            <Typography variant="body2">Tier: {subscription.tier?.name} (Level {subscription.tier?.level})</Typography>
            <Typography variant="body2">
              Subscribed Price: ₹{subscription.lockedPrice != null ? Number(subscription.lockedPrice).toFixed(2) : '—'}
              <Typography component="span" variant="caption" color="text.secondary" sx={{ ml: 1 }}>
                (locked at time of subscription)
              </Typography>
            </Typography>
            <Typography variant="body2">Start: {formatDate(subscription.startDate)}</Typography>
            <Typography variant="body2">End: {formatDate(subscription.endDate)}</Typography>

            <Divider sx={{ my: 2 }} />
            <Stack direction="row" spacing={2}>
              <Button variant="outlined" onClick={() => setUpgradeOpen(true)} disabled={subscription.status !== 'ACTIVE'}>
                Upgrade
              </Button>
              <Button variant="outlined" onClick={() => setDowngradeOpen(true)} disabled={subscription.status !== 'ACTIVE'}>
                Downgrade
              </Button>
              <Button variant="outlined" color="error" onClick={() => setCancelOpen(true)} disabled={subscription.status !== 'ACTIVE'}>
                Cancel
              </Button>
            </Stack>
          </CardContent>
        </Card>
      )}

      {orderHistory && (
        <Box sx={{ mt: 3 }}>
          <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 2 }}>
            <Typography variant="h6">Order History</Typography>
            <Chip
              label={`Total Saved: ₹${Number(orderHistory.totalSaved).toFixed(2)}`}
              color="success"
              variant="filled"
            />
          </Stack>
          {(orderHistory.orders || []).length === 0 ? (
            <Alert severity="info">No orders recorded yet.</Alert>
          ) : (
            <TableContainer component={Paper} variant="outlined">
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell><strong>Date</strong></TableCell>
                    <TableCell align="right"><strong>Original (₹)</strong></TableCell>
                    <TableCell align="right"><strong>Discount</strong></TableCell>
                    <TableCell align="right"><strong>You Paid (₹)</strong></TableCell>
                    <TableCell align="right"><strong>Saved (₹)</strong></TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {orderHistory.orders.map((o) => (
                    <TableRow key={o.id}>
                      <TableCell>{new Date(o.createdAt).toLocaleDateString()}</TableCell>
                      <TableCell align="right">₹{Number(o.originalAmount).toFixed(2)}</TableCell>
                      <TableCell align="right">
                        {Number(o.discountPct) > 0 ? `${o.discountPct}%` : '—'}
                      </TableCell>
                      <TableCell align="right">₹{Number(o.finalAmount).toFixed(2)}</TableCell>
                      <TableCell align="right" sx={{ color: 'success.main' }}>
                        {Number(o.discountAmount) > 0 ? `₹${Number(o.discountAmount).toFixed(2)}` : '—'}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}
        </Box>
      )}

      <Dialog open={upgradeOpen} onClose={() => setUpgradeOpen(false)} fullWidth maxWidth="xs">
        <DialogTitle>Upgrade Subscription</DialogTitle>
        <DialogContent>
          <TextField
            select
            label="New Tier"
            value={newTierId}
            onChange={(e) => setNewTierId(e.target.value)}
            fullWidth
            sx={{ mt: 1 }}
          >
            {tiers.map((t) => (
              <MenuItem key={t.id} value={t.id}>{t.name} (Level {t.level})</MenuItem>
            ))}
          </TextField>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setUpgradeOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleUpgrade} disabled={!newTierId}>Upgrade</Button>
        </DialogActions>
      </Dialog>

      <Dialog open={downgradeOpen} onClose={() => setDowngradeOpen(false)} fullWidth maxWidth="xs">
        <DialogTitle>Downgrade Subscription</DialogTitle>
        <DialogContent>
          <TextField
            select
            label="New Tier"
            value={newTierId}
            onChange={(e) => setNewTierId(e.target.value)}
            fullWidth
            sx={{ mt: 1 }}
          >
            {tiers.map((t) => (
              <MenuItem key={t.id} value={t.id}>{t.name} (Level {t.level})</MenuItem>
            ))}
          </TextField>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDowngradeOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleDowngrade} disabled={!newTierId}>Downgrade</Button>
        </DialogActions>
      </Dialog>

      <Dialog open={cancelOpen} onClose={() => setCancelOpen(false)}>
        <DialogTitle>Cancel Subscription?</DialogTitle>
        <DialogContent>
          <Typography>Are you sure you want to cancel this subscription?</Typography>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCancelOpen(false)}>No</Button>
          <Button color="error" variant="contained" onClick={handleCancel}>Yes, Cancel</Button>
        </DialogActions>
      </Dialog>

      <Snackbar
        open={!!success}
        autoHideDuration={4000}
        onClose={() => setSuccess(null)}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
      >
        <Alert severity="success" onClose={() => setSuccess(null)}>{success}</Alert>
      </Snackbar>
    </Box>
  );
}
