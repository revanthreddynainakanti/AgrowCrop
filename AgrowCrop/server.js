const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 5000;

// Middleware
app.use(cors());
app.use(express.json());

// MongoDB Connection
mongoose.connect(process.env.MONGODB_URI || 'mongodb://127.0.0.1:27017/agrowcrop', {
  useNewUrlParser: true,
  useUnifiedTopology: true,
})
  .then(() => console.log('MongoDB connected successfully'))
  .catch(err => console.error('MongoDB connection error:', err));

// Routes
app.use('/api/crops', require('./backend/routes/cropRoutes'));
app.use('/api/regions', require('./backend/routes/regionRoutes'));
app.use('/api/recommendations', require('./backend/routes/recommendationRoutes'));
app.use('/api/calendar', require('./backend/routes/calendarRoutes'));
app.use('/api/faq', require('./backend/routes/faqRoutes'));
app.use('/api/crop-data', require('./backend/routes/cropDataRoutes'));
app.use('/api/market-prices', require('./backend/routes/marketPriceRoutes'));
app.use('/api/auth', require('./backend/routes/authRoutes'));

// Health check
app.get('/api/health', (req, res) => {
  res.json({ status: 'OK', message: 'AgrowCrop API is running' });
});

app.listen(PORT, () => {
  console.log(`Server is running on port ${PORT}`);
});

