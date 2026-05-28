import { useState } from 'react';
import {
  Box,
  TextField,
  Button,
  Card,
  CardContent,
  Typography,
  Stack,
  Alert,
  CircularProgress,
  Divider,
  Chip,
} from '@mui/material';
import { recordOrderEvent } from '../api/orders';

export default function RecordOrderTab() {
  const [userId, setUserId] = useState('');
  const [orderValue, setOrderValue] = useState('');
  const [cohortId, setCohortId] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [result, setResult] = useState(null);

  const submit = async (e) => {
    e.preventDefault();
    setError(null);
    setResult(null);
    setLoading(true);
    try {
      const payload = { userId: Number(userId), orderValue: Number(orderValue) };
      if (cohortId) payload.cohortId = cohortId;
      const data = await recordOrderEvent(payload);
      setResult(data);
      setOrderValue('');
      setCohortId('');
    } catch (err) {
      setError(err.response?.data?.detail || err.response?.data?.message || err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box>
      <Typography variant="h5" sx={{ mb: 2 }}>Record Order</Typography>
      <Card>
        <CardContent>
          <form onSubmit={submit}>
            <Stack spacing={2}>
              <TextField
                label="User ID"
                type="number"
                value={userId}
                onChange={(e) => setUserId(e.target.value)}
                required
                fullWidth
              />
              <TextField
                label="Order Value (₹)"
                type="number"
                value={orderValue}
                onChange={(e) => setOrderValue(e.target.value)}
                required
                fullWidth
              />
              <TextField
                label="Cohort ID (optional)"
                value={cohortId}
                onChange={(e) => setCohortId(e.target.value)}
                fullWidth
              />
              {error && <Alert severity="error">{error}</Alert>}
              <Button type="submit" variant="contained" disabled={loading || !userId || !orderValue}>
                {loading ? <CircularProgress size={24} /> : 'Record Order'}
              </Button>
            </Stack>
          </form>
        </CardContent>
      </Card>

      {result && (
        <Card sx={{ mt: 3 }} variant="outlined">
          <CardContent>
            <Stack direction="row" alignItems="center" spacing={1} sx={{ mb: 2 }}>
              <Typography variant="h6">Order Processed</Typography>
              <Chip label={`Tier: ${result.appliedTier}`} color="primary" size="small" />
            </Stack>
            <Divider sx={{ mb: 2 }} />
            <Stack spacing={1}>
              <Stack direction="row" justifyContent="space-between">
                <Typography variant="body1">Original Amount</Typography>
                <Typography variant="body1">₹{Number(result.originalAmount).toFixed(2)}</Typography>
              </Stack>
              {Number(result.discountPct) > 0 && (
                <Stack direction="row" justifyContent="space-between">
                  <Typography variant="body1" color="success.main">
                    Discount ({result.discountPct}%)
                  </Typography>
                  <Typography variant="body1" color="success.main">
                    - ₹{Number(result.discountAmount).toFixed(2)}
                  </Typography>
                </Stack>
              )}
              <Divider />
              <Stack direction="row" justifyContent="space-between">
                <Typography variant="h6">You Pay</Typography>
                <Typography variant="h6" color="primary">
                  ₹{Number(result.finalAmount).toFixed(2)}
                </Typography>
              </Stack>
              {Number(result.discountAmount) > 0 && (
                <Alert severity="success" sx={{ mt: 1 }}>
                  You saved ₹{Number(result.discountAmount).toFixed(2)} with your {result.appliedTier} membership!
                </Alert>
              )}
              {Number(result.discountAmount) === 0 && (
                <Alert severity="info" sx={{ mt: 1 }}>
                  No discount applied. Upgrade to Gold or Platinum to get extra discounts!
                </Alert>
              )}
            </Stack>
          </CardContent>
        </Card>
      )}
    </Box>
  );
}
