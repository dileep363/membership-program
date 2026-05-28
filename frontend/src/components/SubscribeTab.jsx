import { useEffect, useState } from 'react';
import {
  Box,
  TextField,
  Button,
  MenuItem,
  Alert,
  Snackbar,
  Stack,
  Typography,
  Card,
  CardContent,
  CircularProgress,
} from '@mui/material';
import { getPlans, getTiers, getPlanTiers } from '../api/plans';
import { createSubscription } from '../api/subscriptions';

export default function SubscribeTab() {
  const [plans, setPlans] = useState([]);
  const [allTiers, setAllTiers] = useState([]);
  const [pricingRows, setPricingRows] = useState([]);
  const [userId, setUserId] = useState('');
  const [planId, setPlanId] = useState('');
  const [tierId, setTierId] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);

  useEffect(() => {
    Promise.all([getPlans(), getTiers()])
      .then(([p, t]) => {
        setPlans(p || []);
        setAllTiers(t || []);
      })
      .catch((e) => setError(e.message));
  }, []);

  const handlePlanChange = async (id) => {
    setPlanId(id);
    setTierId('');
    setPricingRows([]);
    if (!id) return;
    try {
      const rows = await getPlanTiers(id);
      setPricingRows(rows || []);
    } catch {
      setPricingRows([]);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      await createSubscription({
        userId: Number(userId),
        planId: Number(planId),
        tierId: Number(tierId),
      });
      setSuccess(true);
      setUserId('');
      setPlanId('');
      setTierId('');
      setPricingRows([]);
    } catch (err) {
      setError(err.response?.data?.detail || err.response?.data?.message || err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box>
      <Typography variant="h5" sx={{ mb: 2 }}>Subscribe</Typography>
      <Card>
        <CardContent>
          <form onSubmit={handleSubmit}>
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
                select
                label="Plan"
                value={planId}
                onChange={(e) => handlePlanChange(Number(e.target.value))}
                required
                fullWidth
              >
                {plans.map((p) => (
                  <MenuItem key={p.id} value={p.id}>
                    {p.name} ({p.durationDays} days)
                  </MenuItem>
                ))}
              </TextField>
              <TextField
                select
                label="Tier"
                value={tierId}
                onChange={(e) => setTierId(Number(e.target.value))}
                required
                fullWidth
                disabled={!planId || pricingRows.length === 0}
              >
                {pricingRows.map((row) => (
                  <MenuItem key={row.tier?.id} value={row.tier?.id}>
                    {row.tier?.name} (Level {row.tier?.level}) — ₹{Number(row.price).toFixed(2)}
                  </MenuItem>
                ))}
              </TextField>
              {error && <Alert severity="error">{error}</Alert>}
              <Button
                type="submit"
                variant="contained"
                disabled={loading || !userId || !planId || !tierId}
              >
                {loading ? <CircularProgress size={24} /> : 'Subscribe'}
              </Button>
            </Stack>
          </form>
        </CardContent>
      </Card>
      <Snackbar
        open={success}
        autoHideDuration={4000}
        onClose={() => setSuccess(false)}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
      >
        <Alert severity="success" onClose={() => setSuccess(false)}>
          Subscription created successfully!
        </Alert>
      </Snackbar>
    </Box>
  );
}
