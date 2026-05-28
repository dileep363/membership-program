import { useEffect, useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  CircularProgress,
  Alert,
  Typography,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Chip,
  Stack,
  Divider,
} from '@mui/material';
import { getPlansOverview } from '../api/plans';

export default function PlansTab() {
  const [overview, setOverview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    getPlansOverview()
      .then(setOverview)
      .catch((e) => setError(e.message || 'Failed to load'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}><CircularProgress /></Box>;
  if (error) return <Alert severity="error">{error}</Alert>;

  const { plans = [], tiers = [], pricingByPlan = {}, benefitsByTier = {} } = overview;

  return (
    <Box>
      <Typography variant="h5" sx={{ mb: 2 }}>Plans & Pricing</Typography>
      <Stack spacing={2}>
        {plans.map((plan) => {
          const pricingRows = pricingByPlan[plan.id] || [];
          return (
            <Card key={plan.id}>
              <CardContent>
                <Typography variant="h6">{plan.name}</Typography>
                <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                  Duration: {plan.durationDays} days
                </Typography>
                <TableContainer component={Paper} variant="outlined">
                  <Table size="small">
                    <TableHead>
                      <TableRow>
                        <TableCell><strong>Tier</strong></TableCell>
                        <TableCell><strong>Level</strong></TableCell>
                        <TableCell align="right"><strong>Price (₹)</strong></TableCell>
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {pricingRows.length === 0 && (
                        <TableRow>
                          <TableCell colSpan={3} align="center">No pricing configured</TableCell>
                        </TableRow>
                      )}
                      {pricingRows.map((row) => (
                        <TableRow key={row.id}>
                          <TableCell>{row.tier?.name}</TableCell>
                          <TableCell>{row.tier?.level}</TableCell>
                          <TableCell align="right">₹{Number(row.price).toFixed(2)}</TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </TableContainer>
              </CardContent>
            </Card>
          );
        })}
      </Stack>

      <Divider sx={{ my: 4 }} />

      <Typography variant="h5" sx={{ mb: 2 }}>Tiers & Benefits</Typography>
      <Stack spacing={2}>
        {tiers.map((t) => (
          <Card key={t.id} variant="outlined">
            <CardContent>
              <Stack direction="row" alignItems="center" spacing={2} sx={{ mb: 1 }}>
                <Typography variant="h6">{t.name}</Typography>
                <Chip label={`Level ${t.level}`} size="small" />
              </Stack>
              <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap>
                {(benefitsByTier[t.id] || []).length === 0 && (
                  <Typography variant="body2" color="text.secondary">No benefits configured</Typography>
                )}
                {(benefitsByTier[t.id] || []).map((b, idx) => (
                  <Chip
                    key={idx}
                    label={b.value != null ? `${b.benefitType}: ${b.value}` : b.benefitType}
                    color="primary"
                    variant="outlined"
                  />
                ))}
              </Stack>
            </CardContent>
          </Card>
        ))}
      </Stack>
    </Box>
  );
}
