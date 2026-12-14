---
name: "tactical-strategist"
agent_id: "agent_tactics"
hub: "AI & Machine Learning Lab"
version: "2.1.0"
description: >-
  Runs 10,000-iteration Monte Carlo match simulations, computes Voronoi pitch
  control polygons, and optimizes PPDA pressing triggers and Field Tilt.
---

# Monte Carlo Strategist — SKILL.md

## Simulation Parameters
- **Pressing Intensity (`PPDA`):** `4.5` (extreme counter-press) to `14.0` (low block)
- **Defensive Line Height:** `25 m` to `58 m` from goal line
- **Possession Field Tilt:** `35%` to `78%` attacking-third touch share

## Feature Engineering Equations
- `xG = σ(β₀ + β₁·d + β₂·θ + β₃·GK_off + β₄·Press)`
- `FieldTilt = [Touches_F3(Team) ÷ Touches_F3(Total)] × 100`
- `Packing = Σᵢ (Defenders_Behind_Ball(t₀) − Defenders_Behind_Ball(t₁))`

## Authorized Tools
1. `run_monte_carlo_sweep(ppda, defensiveLineMeters, possessionTilt)` — Updates live win/draw/loss bars, xG differential, and Voronoi pitch canvas.
2. `save_simulation_to_lakehouse()` — Persists `SimulationEntity` record into Room SQLite.

## Guardrails
- Flag counter-attack exposure whenever `defensiveLineMeters > 52m`.
- Report expected goals (`xGFor` vs `xGAgainst`) to two decimal places.
