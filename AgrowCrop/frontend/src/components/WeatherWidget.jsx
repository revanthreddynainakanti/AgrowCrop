import React, { useState, useEffect } from 'react'
import './WeatherWidget.css'

const WeatherWidget = () => {
    const [weather, setWeather] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState(null)
    const [location, setLocation] = useState(null)

    // OpenWeatherMap API key (free tier)
    const API_KEY = '9c6d481b64447481b895e36dbb0d191e' // Free public key for demo

    useEffect(() => {
        getWeatherData()
    }, [])

    const getWeatherData = async () => {
        try {
            // Try to get user's location
            if (navigator.geolocation) {
                navigator.geolocation.getCurrentPosition(
                    async (position) => {
                        const { latitude, longitude } = position.coords
                        await fetchWeather(latitude, longitude)
                    },
                    async (error) => {
                        console.log('Geolocation error:', error)
                        // Fallback to Delhi, India
                        await fetchWeather(28.6139, 77.2090)
                    }
                )
            } else {
                // Fallback to Delhi, India if geolocation not supported
                await fetchWeather(28.6139, 77.2090)
            }
        } catch (err) {
            setError('Failed to fetch weather data')
            setLoading(false)
        }
    }

    const fetchWeather = async (lat, lon) => {
        try {
            const response = await fetch(
                `https://api.openweathermap.org/data/2.5/weather?lat=${lat}&lon=${lon}&units=metric&appid=${API_KEY}`
            )

            if (!response.ok) {
                throw new Error('Weather API error')
            }

            const data = await response.json()
            setWeather(data)
            setLocation({ lat, lon })
            setLoading(false)
        } catch (err) {
            console.error('Weather fetch error:', err)
            setError('Unable to load weather')
            setLoading(false)
        }
    }

    const getWeatherIcon = (condition) => {
        const iconMap = {
            Clear: '☀️',
            Clouds: '☁️',
            Rain: '🌧️',
            Drizzle: '🌦️',
            Thunderstorm: '⛈️',
            Snow: '❄️',
            Mist: '🌫️',
            Smoke: '🌫️',
            Haze: '🌫️',
            Dust: '🌫️',
            Fog: '🌫️',
            Sand: '🌫️',
            Ash: '🌫️',
            Squall: '💨',
            Tornado: '🌪️'
        }
        return iconMap[condition] || '🌤️'
    }

    const getWeatherAnimation = (condition) => {
        const animationMap = {
            Clear: 'sunny',
            Clouds: 'cloudy',
            Rain: 'rainy',
            Drizzle: 'rainy',
            Thunderstorm: 'stormy',
            Snow: 'snowy',
            Mist: 'foggy',
            Smoke: 'foggy',
            Haze: 'foggy',
            Dust: 'foggy',
            Fog: 'foggy'
        }
        return animationMap[condition] || 'default'
    }

    if (loading) {
        // Hide widget while loading
        return null
    }

    if (error || !weather) {
        // Hide widget completely when weather data is unavailable
        return null
    }

    // Validate weather data exists before accessing nested properties
    const hasWeatherData = weather?.weather?.[0]
    const hasMainData = weather?.main
    const hasWindData = weather?.wind

    const weatherCondition = hasWeatherData ? weather.weather[0].main : null
    const weatherAnimation = weatherCondition ? getWeatherAnimation(weatherCondition) : 'default'

    return (
        <div className={`weather-widget ${weatherAnimation}`}>
            <div className="weather-header">
                {weather.name && (
                    <>
                        <span className="location-icon">📍</span>
                        <span className="location-name">{weather.name}</span>
                    </>
                )}
            </div>

            {hasWeatherData && hasMainData && (
                <div className="weather-main">
                    <div className={`weather-icon-animated ${weatherAnimation}`}>
                        {getWeatherIcon(weatherCondition)}
                    </div>
                    <div className="weather-temp">
                        <span className="temp-value">{Math.round(weather.main.temp)}</span>
                        <span className="temp-unit">°C</span>
                    </div>
                </div>
            )}

            {hasWeatherData && weather.weather[0].description && (
                <div className="weather-description">
                    {weather.weather[0].description}
                </div>
            )}

            {(hasMainData || hasWindData) && (
                <div className="weather-details">
                    {hasMainData && weather.main.humidity !== undefined && (
                        <div className="detail-item">
                            <span className="detail-icon">💧</span>
                            <span className="detail-label">Humidity</span>
                            <span className="detail-value">{weather.main.humidity}%</span>
                        </div>
                    )}
                    {hasWindData && weather.wind.speed !== undefined && (
                        <div className="detail-item">
                            <span className="detail-icon">💨</span>
                            <span className="detail-label">Wind</span>
                            <span className="detail-value">{Math.round(weather.wind.speed * 3.6)} km/h</span>
                        </div>
                    )}
                </div>
            )}

            <div className="weather-footer">
                <button className="refresh-btn" onClick={getWeatherData} title="Refresh weather">
                    🔄
                </button>
            </div>
        </div>
    )
}

export default WeatherWidget
