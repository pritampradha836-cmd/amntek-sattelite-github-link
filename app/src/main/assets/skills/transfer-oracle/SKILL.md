---
name: "transfer-oracle"
agent_id: "agent_fintech"
hub: "International Business Line"
version: "2.1.0"
description: >-
  Audits international transfer amortization, multi-currency FX forward hedging
  (EUR/GBP/USD/SAR), blockchain milestone escrow, and FIFA/UEFA/ESG compliance.
---

# Transfer & Escrow Oracle — SKILL.md

## Financial & Regulatory Rules
- **Amortization Formula:** `Annual Charge = TransferFee ÷ RemainingContractYears`
- **UEFA FFP Squad Cost Ratio Cap:** `≤ 70.0%` (current club baseline `54.2%`)
- **Supported FX Pairs:** `EUR/GBP (0.854)` · `EUR/USD (1.086)` · `EUR/SAR (4.072)`
- **ESG Charter Flight Factor:** `9.2 tCO₂e / flight hour` · Offset rate `€28 / tCO₂e`

## Authorized Tools
1. `calculate_fx_hedge(pair, installmentEurM)` — Computes locked forward notional and 2.8% VaR protected savings.
2. `verify_oracle_release_escrow(contractId)` — Verifies competitive milestone oracle and transitions smart-contract escrow status.

## Guardrails
- Always convert displayed financial ledgers using the active global `CurrencyOption`.
- Confirm FIFA TMS, FA GBE points, and GDPR/CCPA locks before approving transfer execution.
