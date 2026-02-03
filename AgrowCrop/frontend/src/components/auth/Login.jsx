import React, { useState } from 'react';
import axios from 'axios';
import './auth.css';

const API_BASE_URL = 'http://localhost:5000/api/auth';

export default function Login({ onLoginSuccess }) {
    const [phone, setPhone] = useState('');
    const [otpSent, setOtpSent] = useState(false);
    const [otp, setOtp] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    const handleSendOtp = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError('');
        setSuccess('');

        // Client-side validation
        if (!phone.trim()) {
            setError('Please enter your mobile number');
            setLoading(false);
            return;
        }

        if (!/^[0-9]{10}$/.test(phone)) {
            setError('Phone number must be exactly 10 digits');
            setLoading(false);
            return;
        }

        try {
            await axios.post(`${API_BASE_URL}/send-otp`, { phone });
            setOtpSent(true);
            setSuccess(`✓ OTP sent to ${phone}. Please check your phone.`);
        } catch (err) {
            const errorMsg = err.response?.data || 'Failed to send OTP. Please try again.';
            setError(errorMsg);
            setOtpSent(false);
        } finally {
            setLoading(false);
        }
    };

    const handleVerifyOtp = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError('');
        setSuccess('');

        // Client-side validation
        if (!otp.trim()) {
            setError('Please enter the OTP');
            setLoading(false);
            return;
        }

        if (!/^[0-9]{6}$/.test(otp)) {
            setError('OTP must be exactly 6 digits');
            setLoading(false);
            return;
        }

        try {
            const response = await axios.post(`${API_BASE_URL}/verify-otp`, { phone, otp });
            const { token, role } = response.data;

            // Store token and user info
            localStorage.setItem('agro_token', token);
            localStorage.setItem('agro_user', JSON.stringify({ phone, role }));

            setSuccess('✓ Login successful! Redirecting...');
            if (onLoginSuccess) onLoginSuccess({ token, role });
            setTimeout(() => {
                window.location.href = '/'; // Redirect to home
            }, 500);
        } catch (err) {
            const errorMsg = err.response?.data || 'Invalid OTP. Please try again.';
            setError(errorMsg);
        } finally {
            setLoading(false);
        }
    };

    const handleResendOtp = () => {
        setOtpSent(false);
        setOtp('');
        setSuccess('');
        setPhone(phone); // Keep the phone number
    };

    return (
        <div className="auth-container">
            <div className="auth-header">
                <h1>AgrowCrop</h1>
                <p>Expert farming tools for every farmer</p>
            </div>

            {error && <div className="auth-error">{error}</div>}
            {success && <div className="auth-success">{success}</div>}

            {!otpSent ? (
                <form className="auth-form" onSubmit={handleSendOtp}>
                    <div className="input-group">
                        <label htmlFor="phone">Mobile Number</label>
                        <input
                            id="phone"
                            type="tel"
                            className="auth-input"
                            placeholder="Enter 10-digit number"
                            value={phone}
                            onChange={(e) => setPhone(e.target.value.replace(/[^0-9]/g, ''))}
                            maxLength="10"
                            required
                        />
                        <small className="input-hint">
                            {phone.length}/10 digits
                        </small>
                    </div>
                    <button type="submit" className="auth-button" disabled={loading || phone.length !== 10}>
                        {loading ? 'Sending...' : 'Send OTP'}
                    </button>
                </form>
            ) : (
                <form className="auth-form" onSubmit={handleVerifyOtp}>
                    <div className="input-group">
                        <label htmlFor="otp">Verify OTP</label>
                        <input
                            id="otp"
                            type="text"
                            className="auth-input"
                            placeholder="Enter 6-digit OTP"
                            value={otp}
                            onChange={(e) => setOtp(e.target.value.replace(/[^0-9]/g, ''))}
                            maxLength="6"
                            required
                        />
                        <small className="input-hint">
                            {otp.length}/6 digits
                        </small>
                    </div>
                    <button type="submit" className="auth-button" disabled={loading || otp.length !== 6}>
                        {loading ? 'Verifying...' : 'Login'}
                    </button>
                    <button
                        type="button"
                        className="resend-link"
                        onClick={handleResendOtp}
                        disabled={loading}
                    >
                        Didn't receive code? Resend
                    </button>
                </form>
            )}

            {error && <div className="error-message">{error}</div>}
        </div>
    );
}
