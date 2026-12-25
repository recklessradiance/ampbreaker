# Ampbreaker

Spring Boot backend for [Help Me Survive This](https://github.com/recklessradiance/help-me-survive-this). It turns a disaster scenario, a location and an inventory into a sarcastic five-step survival guide, written by Google Gemini on its free tier. If Gemini can't answer, it returns a built-in offline guide, so the endpoint always responds.

## API

`POST /api/survival/generate`

Body: `{"scenario": "...", "location": "...", "inventory": ["..."]}`

Headers (all optional): `X-Language` (`English`, `Tenglish` or `Hinglish`), `X-Provider` (ignored), `X-API-Key` (a caller's own Gemini API key), `X-Model` (ignored).

Returns `scenarioName`, `threatLevel`, `steps` (title, description, survivalRateMultiplier), `recommendedGear` and `humorousQuote`. Invalid input gets 400, and more than the allowed requests per minute from one caller gets 429.

Free-tier limits are set per model and shown in Google AI Studio. Daily limits reset at midnight Pacific time. On the free tier, Google may use prompts and replies to improve its products.

## Configuration

| Variable | Default | Purpose |
|---|---|---|
| `GEMINI_API_KEY` | none | Gemini API key from Google AI Studio (free tier). Without it every request gets the offline guide. |
| `GEMINI_MODELS` | `gemini-3.5-flash-lite,gemini-2.5-flash-lite` | Models to try in order. Each has its own free quota, so when one runs out the next is tried. |
| `RATE_LIMIT_PER_MINUTE` | `10` | Requests allowed per caller per minute. |
| `PORT` | `8080` | Port to listen on (Render sets this). |

## Run locally

```
export GEMINI_API_KEY=...   # never commit it
./gradlew bootRun
```

Tests: `./gradlew test` (no key needed).
