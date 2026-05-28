import { useState } from 'react';
import {
  AppBar,
  Toolbar,
  Typography,
  Tabs,
  Tab,
  Box,
  Container,
  CssBaseline,
} from '@mui/material';
import PlansTab from './components/PlansTab';
import SubscribeTab from './components/SubscribeTab';
import MySubscriptionTab from './components/MySubscriptionTab';
import RecordOrderTab from './components/RecordOrderTab';
import AdminTab from './components/AdminTab';

function TabPanel({ value, index, children }) {
  return (
    <div hidden={value !== index} role="tabpanel">
      {value === index && <Box sx={{ pt: 3 }}>{children}</Box>}
    </div>
  );
}

export default function App() {
  const [tab, setTab] = useState(0);

  return (
    <>
      <CssBaseline />
      <AppBar position="static">
        <Toolbar>
          <Typography variant="h6">FirstClub Membership</Typography>
        </Toolbar>
        <Tabs
          value={tab}
          onChange={(_, v) => setTab(v)}
          textColor="inherit"
          indicatorColor="secondary"
          variant="scrollable"
          scrollButtons="auto"
        >
          <Tab label="Plans & Pricing" />
          <Tab label="Subscribe" />
          <Tab label="My Subscription" />
          <Tab label="Record Order" />
          <Tab label="Admin" />
        </Tabs>
      </AppBar>
      <Container maxWidth="md" sx={{ py: 3 }}>
        <TabPanel value={tab} index={0}><PlansTab /></TabPanel>
        <TabPanel value={tab} index={1}><SubscribeTab /></TabPanel>
        <TabPanel value={tab} index={2}><MySubscriptionTab /></TabPanel>
        <TabPanel value={tab} index={3}><RecordOrderTab /></TabPanel>
        <TabPanel value={tab} index={4}><AdminTab /></TabPanel>
      </Container>
    </>
  );
}
