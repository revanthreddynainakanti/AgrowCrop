const express = require('express');
const router = express.Router();
const User = require('../models/User');
const Otp = require('../models/Otp');
const jwt = require('jsonwebtoken');

const JWT_SECRET = process.env.JWT_SECRET || 'agrowcrop_secret_key_123';

// Generate 6-digit OTP
const generateOTP = () => {
    return Math.floor(100000 + Math.random() * 900000).toString();
};

// Send OTP
router.post('/send-otp', async (req, res) => {
    try {
        const { phone } = req.body;
        if (!phone) return res.status(400).send("Phone number is required");

        const otp = generateOTP();
        const expiresAt = new Date(Date.now() + 5 * 60 * 1000); // 5 minutes

        // Save OTP
        await Otp.deleteMany({ phone }); // Clear old OTPs
        await Otp.create({ phone, otp, expiresAt });

        // Mock SMS Sending
        console.log(`\n================================================`);
        console.log(`🔐 OTP for ${phone} is: ${otp}`);
        console.log(`================================================\n`);

        res.json({ message: "OTP sent successfully" });
    } catch (err) {
        console.error("Send OTP Error:", err);
        res.status(500).send("Failed to send OTP");
    }
});

// Verify OTP
router.post('/verify-otp', async (req, res) => {
    try {
        const { phone, otp } = req.body;
        if (!phone || !otp) return res.status(400).send("Phone and OTP are required");

        const record = await Otp.findOne({ phone, otp });
        if (!record) return res.status(400).send("Invalid or expired OTP");

        if (new Date() > record.expiresAt) {
            return res.status(400).send("OTP expired");
        }

        // OTP Valid - Clean up
        await Otp.deleteMany({ phone });

        // Find or Create User
        let user = await User.findOne({ phone });
        if (!user) {
            user = await User.create({ phone, verified: true });
        }

        // Generate Token
        const token = jwt.sign({ id: user._id, phone: user.phone, role: user.role }, JWT_SECRET, { expiresIn: '7d' });

        res.json({ token, role: user.role });
    } catch (err) {
        console.error("Verify OTP Error:", err);
        res.status(500).send("Verification failed");
    }
});

module.exports = router;
