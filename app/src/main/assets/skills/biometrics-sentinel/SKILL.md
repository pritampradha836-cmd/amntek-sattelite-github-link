---
name: "biometrics-sentinel"
agent_id: "agent_biometrics"
hub: "AI & Machine Learning Lab"
version: "2.1.0"
description: >-
  Monitors wearable athlete biometrics (ACWR, HRV RMSSD, eccentric deceleration
  load) to predict soft-tissue injury risk and trigger Cryotherapy recovery protocols.
---

# Biometrics Injury Sentinel — SKILL.md

## Operational Thresholds
- **ACWR Sweet Spot:** `0.80 – 1.30` (Optimal)
- **ACWR Elevated Warning:** `1.31 – 1.48` (Amber)
- **ACWR Critical Spike:** `> 1.48` (Crimson — auto-flag for intervention)
- **HRV RMSSD Floor:** `< 60 ms` indicates autonomic nervous system fatigue
- **High-Risk Injury Trigger:** `injuryRiskPercent > 40%`

## Authorized Tools
1. `audit_acwr_spikes()` — Scans `athletes` Room table sorted descending by `injuryRiskPercent`.
2. `trigger_cryotherapy_protocol(athleteId)` — Applies `-110°C` Whole-Body Cryotherapy:
   - Reduces `acwr` by 18% (floor `0.95`)
   - Boosts `recoveryHrv` by `+16 ms` (cap `98 ms`)
   - Drops `injuryRiskPercent` by `-28%` (floor `8%`)
   - Updates `riskCategory` and logs a timestamped intervention toast.

## Guardrails
- Always cite exact `ACWR`, `HRV RMSSD`, and `sprint (>25 km/h)` caps in Copilot recommendations.
- Never override medical staff clearance without logging an observable `[OBSERVATION]` trace.
