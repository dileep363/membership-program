import { useState, useEffect } from 'react';
import {
  Box,
  TextField,
  Button,
  Typography,
  Stack,
  Alert,
  Snackbar,
  Accordion,
  AccordionSummary,
  AccordionDetails,
  MenuItem,
  FormControlLabel,
  Checkbox,
  CircularProgress,
} from '@mui/material';
import ExpandMoreIcon from '@mui/icons-material/ExpandMore';
import {
  createPlan,
  createTier,
  setPricing,
  addTierCriteria,
  addTierBenefit,
} from '../api/admin';
import { getPlans, getTiers } from '../api/plans';

function useNotify() {
  const [success, setSuccess] = useState(null);
  const [error, setError] = useState(null);
  const node = (
    <>
      <Snackbar open={!!success} autoHideDuration={4000} onClose={() => setSuccess(null)} anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}>
        <Alert severity="success" onClose={() => setSuccess(null)}>{success}</Alert>
      </Snackbar>
      <Snackbar open={!!error} autoHideDuration={5000} onClose={() => setError(null)} anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}>
        <Alert severity="error" onClose={() => setError(null)}>{error}</Alert>
      </Snackbar>
    </>
  );
  return { setSuccess, setError, node };
}

function CreatePlanSection({ notify, onPlanCreated }) {
  const [name, setName] = useState('');
  const [durationDays, setDurationDays] = useState('');
  const submit = async (e) => {
    e.preventDefault();
    try {
      await createPlan({ name, durationDays: Number(durationDays) });
      notify.setSuccess('Plan created');
      setName('');
      setDurationDays('');
      onPlanCreated();
    } catch (err) {
      notify.setError(err.response?.data?.detail || err.response?.data?.message || err.message);
    }
  };
  return (
    <form onSubmit={submit}>
      <Stack spacing={2}>
        <TextField label="Plan Name" value={name} onChange={(e) => setName(e.target.value)} required fullWidth />
        <TextField label="Duration (days)" type="number" value={durationDays} onChange={(e) => setDurationDays(e.target.value)} required fullWidth />
        <Button type="submit" variant="contained">Create Plan</Button>
      </Stack>
    </form>
  );
}

function CreateTierSection({ notify, onTierCreated }) {
  const [name, setName] = useState('');
  const [level, setLevel] = useState('');
  const submit = async (e) => {
    e.preventDefault();
    try {
      await createTier({ name, level: Number(level) });
      notify.setSuccess('Tier created');
      setName('');
      setLevel('');
      onTierCreated();
    } catch (err) {
      notify.setError(err.response?.data?.detail || err.response?.data?.message || err.message);
    }
  };
  return (
    <form onSubmit={submit}>
      <Stack spacing={2}>
        <TextField label="Tier Name" value={name} onChange={(e) => setName(e.target.value)} required fullWidth />
        <TextField label="Level" type="number" value={level} onChange={(e) => setLevel(e.target.value)} required fullWidth />
        <Button type="submit" variant="contained">Create Tier</Button>
      </Stack>
    </form>
  );
}

function SetPricingSection({ notify, plans, tiers }) {
  const [planId, setPlanId] = useState('');
  const [tierId, setTierId] = useState('');
  const [price, setPrice] = useState('');
  const submit = async (e) => {
    e.preventDefault();
    try {
      await setPricing(Number(planId), Number(tierId), Number(price));
      notify.setSuccess('Pricing updated');
      setPrice('');
    } catch (err) {
      notify.setError(err.response?.data?.detail || err.response?.data?.message || err.message);
    }
  };
  return (
    <form onSubmit={submit}>
      <Stack spacing={2}>
        <TextField select label="Plan" value={planId} onChange={(e) => setPlanId(e.target.value)} required fullWidth>
          {plans.map((p) => (
            <MenuItem key={p.id} value={p.id}>{p.name} ({p.durationDays} days)</MenuItem>
          ))}
        </TextField>
        <TextField select label="Tier" value={tierId} onChange={(e) => setTierId(e.target.value)} required fullWidth>
          {tiers.map((t) => (
            <MenuItem key={t.id} value={t.id}>{t.name} (Level {t.level})</MenuItem>
          ))}
        </TextField>
        <TextField label="Price (₹)" type="number" value={price} onChange={(e) => setPrice(e.target.value)} required fullWidth />
        <Button type="submit" variant="contained">Set Pricing</Button>
      </Stack>
    </form>
  );
}

function AddCriteriaSection({ notify, tiers }) {
  const [tierId, setTierId] = useState('');
  const [criteriaType, setCriteriaType] = useState('ORDER_COUNT');
  const [operator, setOperator] = useState('AND');
  const [thresholdValue, setThresholdValue] = useState('');
  const [windowDays, setWindowDays] = useState('');
  const [cohortId, setCohortId] = useState('');

  const submit = async (e) => {
    e.preventDefault();
    try {
      const data = { criteriaType, operator, thresholdValue: Number(thresholdValue), windowDays: Number(windowDays) };
      if (cohortId) data.cohortId = cohortId;
      await addTierCriteria(Number(tierId), data);
      notify.setSuccess('Criteria added');
      setThresholdValue('');
      setWindowDays('');
      setCohortId('');
    } catch (err) {
      notify.setError(err.response?.data?.detail || err.response?.data?.message || err.message);
    }
  };
  return (
    <form onSubmit={submit}>
      <Stack spacing={2}>
        <TextField select label="Tier" value={tierId} onChange={(e) => setTierId(e.target.value)} required fullWidth>
          {tiers.map((t) => (
            <MenuItem key={t.id} value={t.id}>{t.name} (Level {t.level})</MenuItem>
          ))}
        </TextField>
        <TextField select label="Criteria Type" value={criteriaType} onChange={(e) => setCriteriaType(e.target.value)} fullWidth>
          <MenuItem value="ORDER_COUNT">ORDER_COUNT</MenuItem>
          <MenuItem value="ORDER_VALUE">ORDER_VALUE</MenuItem>
          <MenuItem value="COHORT">COHORT</MenuItem>
        </TextField>
        <TextField select label="Operator" value={operator} onChange={(e) => setOperator(e.target.value)} fullWidth>
          <MenuItem value="AND">AND</MenuItem>
          <MenuItem value="OR">OR</MenuItem>
        </TextField>
        <TextField label="Threshold Value" type="number" value={thresholdValue} onChange={(e) => setThresholdValue(e.target.value)} required fullWidth />
        <TextField label="Window Days" type="number" value={windowDays} onChange={(e) => setWindowDays(e.target.value)} required fullWidth />
        <TextField label="Cohort ID (optional)" value={cohortId} onChange={(e) => setCohortId(e.target.value)} fullWidth />
        <Button type="submit" variant="contained">Add Criteria</Button>
      </Stack>
    </form>
  );
}

function AddBenefitSection({ notify, tiers }) {
  const [tierId, setTierId] = useState('');
  const [benefitType, setBenefitType] = useState('FREE_DELIVERY');
  const [benefitValue, setBenefitValue] = useState('');
  const [active, setActive] = useState(true);

  const submit = async (e) => {
    e.preventDefault();
    try {
      const data = { benefitType, active };
      if (benefitValue) data.benefitValue = Number(benefitValue);
      await addTierBenefit(Number(tierId), data);
      notify.setSuccess('Benefit added');
      setBenefitValue('');
    } catch (err) {
      notify.setError(err.response?.data?.detail || err.response?.data?.message || err.message);
    }
  };
  return (
    <form onSubmit={submit}>
      <Stack spacing={2}>
        <TextField select label="Tier" value={tierId} onChange={(e) => setTierId(e.target.value)} required fullWidth>
          {tiers.map((t) => (
            <MenuItem key={t.id} value={t.id}>{t.name} (Level {t.level})</MenuItem>
          ))}
        </TextField>
        <TextField select label="Benefit Type" value={benefitType} onChange={(e) => setBenefitType(e.target.value)} fullWidth>
          <MenuItem value="FREE_DELIVERY">FREE_DELIVERY</MenuItem>
          <MenuItem value="EXTRA_DISCOUNT">EXTRA_DISCOUNT</MenuItem>
          <MenuItem value="EXCLUSIVE_DEALS">EXCLUSIVE_DEALS</MenuItem>
          <MenuItem value="PRIORITY_SUPPORT">PRIORITY_SUPPORT</MenuItem>
        </TextField>
        <TextField label="Benefit Value (optional, e.g. discount %)" type="number" value={benefitValue} onChange={(e) => setBenefitValue(e.target.value)} fullWidth />
        <FormControlLabel control={<Checkbox checked={active} onChange={(e) => setActive(e.target.checked)} />} label="Active" />
        <Button type="submit" variant="contained">Add Benefit</Button>
      </Stack>
    </form>
  );
}

export default function AdminTab() {
  const notify = useNotify();
  const [plans, setPlans] = useState([]);
  const [tiers, setTiers] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    try {
      const [p, t] = await Promise.all([getPlans(), getTiers()]);
      setPlans(p || []);
      setTiers(t || []);
    } catch {
      notify.setError('Failed to load plans/tiers');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadData(); }, []);

  if (loading) return <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}><CircularProgress /></Box>;

  const sections = [
    { title: 'Create Plan', Component: () => <CreatePlanSection notify={notify} onPlanCreated={loadData} /> },
    { title: 'Create Tier', Component: () => <CreateTierSection notify={notify} onTierCreated={loadData} /> },
    { title: 'Set Pricing', Component: () => <SetPricingSection notify={notify} plans={plans} tiers={tiers} /> },
    { title: 'Add Tier Criteria', Component: () => <AddCriteriaSection notify={notify} tiers={tiers} /> },
    { title: 'Add Tier Benefit', Component: () => <AddBenefitSection notify={notify} tiers={tiers} /> },
  ];

  return (
    <Box>
      <Typography variant="h5" sx={{ mb: 2 }}>Admin Panel</Typography>
      {sections.map(({ title, Component }) => (
        <Accordion key={title}>
          <AccordionSummary expandIcon={<ExpandMoreIcon />}>
            <Typography>{title}</Typography>
          </AccordionSummary>
          <AccordionDetails>
            <Component />
          </AccordionDetails>
        </Accordion>
      ))}
      {notify.node}
    </Box>
  );
}
