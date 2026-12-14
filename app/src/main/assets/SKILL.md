---
name: "nexus-sports-os"
version: "2.1.0"
company: "AMNTEK"
developer: "PC Variety and Mobile Games"
platform: "Android (Kotlin / Jetpack Compose / Material 3 / Room / Gemini REST)"
description: >-
  Master Agentic AI & Operations Skill for Nexus Sports OS (AMNTEK · PC Variety
  and Mobile Games). Defines the 6-agent autonomous orchestrator, tool-calling
  JSON schemas, telemetry thresholds, Room SQLite persistence contracts,
  security guardrails, and Android deployment workflows.
---

# Nexus Sports OS — Master SKILL.md

**Company:** AMNTEK  
**Developer:** PC Variety and Mobile Games  
**Package ID:** `com.aistudio.nexussports.vxkptq`  
**Architecture:** MVVM + Room SQLite + Kotlin Coroutines/StateFlow + Multi-Agent Orchestrator + Gemini 3.5 Flash REST Engine

---

## 1. When to Activate This Skill

Invoke this skill whenever operating, extending, or automating workflows across Nexus Sports OS:
- Auditing wearable athlete biometrics (`ACWR`, `HRV RMSSD`, soft-tissue injury risk) and triggering Cryotherapy interventions.
- Executing Python 3.12 / R 4.4 sports science notebooks, Feature Engineering calculations (`xG`, `ACWR`, `Field Tilt %`, `Packing Rate`), or 10,000-iteration Monte Carlo Voronoi tactical simulations.
- Analyzing Sentinel-2 20-quadrant multispectral turf `NDVI`, WBGT Doppler weather telemetry, Galileo E5b / GPS L5 sprint heatmaps, or cold-chain cargo logistics.
- Managing multi-currency international player transfer amortization (`EUR / GBP / USD / SAR`), FX forward-contract hedging, Smart-Contract Milestone Escrow verification, and FIFA/UEFA/ESG compliance.
- Running 4K Computer Vision Sponsorship Media Value (`SMV`) detection, AI Fan LTV clustering, and event-driven Goal Flash programmatic ad campaigns.
- Translating tactical/medical briefings across 7 languages, publishing E2EE scouting dossiers, and drafting official PR crisis mitigation statements.
- Monitoring Stadium Edge AI nodes (`<8ms`), testing Dual-WAN Starlink LEO vs. 10Gbps Optical Fiber failover, tracking Apache Kafka/Iceberg ingestion (`1.42M ev/s`), and auditing AES-256 biometric vault access.

---

## 2. Modular Agent Skill Registry

Each autonomous agent loads its dedicated `SKILL.md` specification bundled under `app/src/main/assets/skills/`:

| Agent ID | Agent Name | Operational Hub | Skill File | Primary Tool |
| :--- | :--- | :--- | :--- | :--- |
| `agent_biometrics` | **Biometrics Injury Sentinel** | AI & ML Lab | `skills/biometrics-sentinel/SKILL.md` | `trigger_cryotherapy_protocol` |
| `agent_tactics` | **Monte Carlo Strategist** | AI & ML Lab | `skills/tactical-strategist/SKILL.md` | `run_monte_carlo_sweep` |
| `agent_agronomy` | **Sentinel-2 Turf Agronomist** | Satellite & EO | `skills/satellite-agronomist/SKILL.md` | `trigger_subsurface_irrigation` |
| `agent_fintech` | **Transfer & Escrow Oracle** | Business Line | `skills/transfer-oracle/SKILL.md` | `verify_oracle_release_escrow` |
| `agent_marketing` | **Broadcast SMV & Ad Bot** | Marketing & SMV | `skills/broadcast-smv-bot/SKILL.md` | `fire_goal_flash_campaign` |
| `agent_comms` | **Multilingual PR Guardian** | Comms & PR | `skills/pr-crisis-guardian/SKILL.md` | `draft_press_mitigation` |

---

## 3. ReAct Orchestration Protocol

Every autonomous agent dispatch MUST emit an observable 3-stage trace to `SportsOSViewModel.agentLogs`:

1. **`[THOUGHT]`** — Inspect live Room `StateFlow` entities and in-memory telemetry buffers against domain safety thresholds.
2. **`[TOOL_CALL]`** — Execute a strongly typed repository mutation, parameter update, or Gemini 3.5 Flash REST inference call grounded in the routed agent's `SKILL.md`.
3. **`[OBSERVATION]`** — Persist changes to Room/UI state, log confidence (`%`) and latency (`ms`), and surface a non-blocking telemetry toast banner.

---

## 4. Standardized Tool-Calling Schemas

```json
{
  "tools": [
    {
      "name": "trigger_cryotherapy_protocol",
      "agent": "agent_biometrics",
      "description": "Applies -110°C whole-body cryotherapy to reduce acute workload strain and injury risk.",
      "parameters": {
        "type": "object",
        "properties": {
          "athleteId": { "type": "integer" },
          "acwrThreshold": { "type": "number", "default": 1.48 }
        },
        "required": ["athleteId"]
      }
    },
    {
      "name": "run_monte_carlo_sweep",
      "agent": "agent_tactics",
      "description": "Runs 10,000 Monte Carlo match iterations and recomputes Voronoi spatial dominance.",
      "parameters": {
        "type": "object",
        "properties": {
          "ppda": { "type": "number", "minimum": 4.5, "maximum": 14.0 },
          "defensiveLineMeters": { "type": "number", "minimum": 25, "maximum": 58 },
          "possessionTilt": { "type": "number", "minimum": 35, "maximum": 78 }
        },
        "required": ["ppda", "defensiveLineMeters", "possessionTilt"]
      }
    },
    {
      "name": "trigger_subsurface_irrigation",
      "agent": "agent_agronomy",
      "description": "Activates precision root-zone irrigation on a stressed Sentinel-2 pitch quadrant (Q1-Q20).",
      "parameters": {
        "type": "object",
        "properties": {
          "quadrantId": { "type": "integer", "minimum": 1, "maximum": 20 }
        },
        "required": ["quadrantId"]
      }
    },
    {
      "name": "verify_oracle_release_escrow",
      "agent": "agent_fintech",
      "description": "Verifies performance milestone oracle and toggles smart-contract escrow disbursement.",
      "parameters": {
        "type": "object",
        "properties": {
          "contractId": { "type": "integer" }
        },
        "required": ["contractId"]
      }
    },
    {
      "name": "fire_goal_flash_campaign",
      "agent": "agent_marketing",
      "description": "Triggers event-driven programmatic merch ads on live matchday events.",
      "parameters": {
        "type": "object",
        "properties": {
          "eventTitle": { "type": "string" },
          "impressionsBoost": { "type": "integer" },
          "roasBoost": { "type": "number" }
        },
        "required": ["eventTitle"]
      }
    },
    {
      "name": "draft_press_mitigation",
      "agent": "agent_comms",
      "description": "Generates an official data-backed press mitigation statement and updates PR sentiment.",
      "parameters": {
        "type": "object",
        "properties": {
          "topic": { "type": "string" }
        },
        "required": ["topic"]
      }
    }
  ]
}
```

---

## 5. Telemetry & Data Persistence Contracts

### Room SQLite Database (`nexus_sports_os.db`, v1)
- `athletes` (`AthleteEntity`): ACWR, HRV RMSSD, sleep hours, injury risk %, sprint speed, valuation.
- `simulations` (`SimulationEntity`): 10,000-run Monte Carlo win/draw/loss probabilities, xG, PPDA.
- `satellite_venues` (`SatelliteVenueEntity`): Coordinates, Sentinel-2 NDVI mean, moisture, GNSS lock count.
- `contracts` (`ContractEntity`): Transfer fee (`€M`), FX hedge rate, FIFA/FA/UEFA compliance, escrow status, ESG offset.
- `marketing_campaigns` (`MarketingCampaignEntity`): Programmatic spend, ROAS, conversion %, broadcast SMV.
- `community_posts` (`CommunityPostEntity`): E2EE dossiers, original language, AI sports-bridged translation, sentiment.

### Visual Design Tokens
- **Surfaces:** Obsidian `#090D16` · Slate `#111827` · Elevated `#162033` · 1px Border `#1F2937`
- **Accents:** Electric Cyan `#06B6D4` · Emerald `#10B981` · Amber `#F59E0B` · Crimson `#EF4444` · Agent Purple `#A855F7`
- **Bundled Fonts:** `Inter` (`res/font/inter.ttf`) for UI headers/copy + `JetBrains Mono` (`res/font/jetbrains_mono.ttf`) for telemetry readouts, notebooks, equations, and financial ledgers.

---

## 6. Security, AI Backend & Deployment Guardrails

1. **Zero Hardcoded Secrets:** `GEMINI_API_KEY` is injected exclusively through `BuildConfig.GEMINI_API_KEY` via AI Studio Secrets / `.env` (`.env.example` provides the template). When unset, `GeminiSportsService` falls back gracefully to deterministic domain telemetry synthesis.
2. **Least-Privilege Permissions:** `AndroidManifest.xml` declares only `INTERNET` and `ACCESS_NETWORK_STATE`.
3. **Adaptive + Raster Launcher Icons:** `mipmap-anydpi-v26` adaptive vectors paired with RGBA PNG fallbacks (`ic_launcher.png` & `ic_launcher_round.png`) across `mdpi` through `xxxhdpi`.
4. **Build Verification:** Keep unused dependencies commented out in `app/build.gradle.kts`, preserve signing configs, and verify every release with `compile_applet`.
