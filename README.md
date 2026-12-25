# Ampbreaker

Spring Boot backend for [Help Me Survive This](https://github.com/recklessradiance/help-me-survive-this). It turns a disaster scenario, a location and an inventory into a sarcastic five-step survival guide, written by Claude. If Claude can't answer, it returns a built-in offline guide, so the endpoint always responds.

## API

`POST /api/survival/generate`

Body: `{"scenario": "...", "location": "...", "inventory": ["..."]}`

Headers (all optional): `X-Language` (`English`, `Tenglish` or `Hinglish`), `X-Provider` (ignored), `X-API-Key` (a caller's own Anthropic API key), `X-Model` (ignored).

Returns `scenarioName`, `threatLevel`, `steps` (title, description, survivalRateMultiplier), `recommendedGear` and `humorousQuote`. Invalid input gets 400, and more than the allowed requests per minute from one caller gets 429.

## Configuration

| Variable | Default | Purpose |
|---|---|---|
| `ANTHROPIC_API_KEY` | none | Anthropic API key. Without it every request gets the offline guide. |
| `ANTHROPIC_MODEL` | `claude-opus-5-6` | Claude model to use. |
| `RATE_LIMIT_PER_MINUTE` | `10` | Requests allowed per caller per minute. |
| `PORT` | `8080` | Port to listen on (Render sets this). |

## Run locally

```
export ANTHROPIC_API_KEY=...   # never commit it
./gradlew bootRun
```

Tests: `./gradlew test` (no key needed).
