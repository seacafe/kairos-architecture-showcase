# KAIROS — Architecture Showcase

> A public architecture showcase for KAIROS, an AI-assisted stock trading program I build and operate in mock-trading mode.
>
> **This repo contains no private source code, no brokerage credentials, no API keys, and no live-trading code.** It is a sanitized overview + a small, from-scratch demo of one guardrail from the system.

## What KAIROS is

KAIROS is a personal project for automating parts of stock research and trading workflow:

- collect market / disclosure data from public sources,
- let an LLM agent reason about a plan, with explicit guardrails,
- execute only in mock-trading mode, with hard limits on order frequency and size.

The goal is not a black-box auto-trader. It is a system where every automated step is observable, rate-limited, and reversible.

## Architecture (overview)

```mermaid
flowchart LR
    Data[Public market / disclosure data] --> Ingest[Ingestion]
    Ingest --> Agent[LLM Agent\nLangChain4j + Gemini]
    Agent --> Guard[ApiGatekeeper\nmax 4 broker calls / sec]
    Guard --> Broker[Kiwoom REST + WebSocket]
    Broker --> Mock[Mock trading]
    Agent --> Log[Decision log]
```

- **Ingestion:** public market data and disclosures, collected on a schedule. No scraped data is fed to an LLM in violation of a source's terms — sources are checked before they are wired in.
- **Agent:** LangChain4j + Gemini. Different agents can use different models depending on the task; the provider is a configuration choice, not hard-coded into the core.
- **Broker access:** Kiwoom Securities REST API + WebSocket (ReactorNetty). No OCX.
- **Guardrail:** `ApiGatekeeper` — a self-imposed limit of 4 broker calls per second, on top of the broker's own limits. See `src/main/java/demo/ApiGatekeeperDemo.java` for a from-scratch illustration of the idea (not production code).
- **Runtime:** Java 25 Virtual Threads, Spring Boot 3.5.7.

## Stack

| Layer | Choice |
|---|---|
| Language / runtime | Java 25, Virtual Threads |
| Framework | Spring Boot 3.5.7 |
| LLM | LangChain4j + Gemini |
| Broker | Kiwoom REST API + WebSocket (ReactorNetty) |
| Mode | Mock trading only |

## What I would build with Grok

- Use Grok Build as the coding agent across editor / terminal for KAIROS iterations.
- Use the Grok API to compare model behaviour on research / planning tasks, with the same guardrails and decision log.
- Use Grok Bot for routine, well-scoped work (triage, summaries, checks) — not for placing orders.

## Files in this repo

- `README.md` — this overview
- `src/main/java/demo/ApiGatekeeperDemo.java` — a small, self-contained demo of a 4-requests-per-second guardrail, written from scratch for this showcase

## About me

- Bryan Shin (@seacafe) — backend / team lead, Java / Spring Boot / MSA, Kafka / MongoDB / Redis, AWS EKS. Building global dealer services by day, KAIROS by night.
- GitHub: https://github.com/seacafe
- X: https://x.com/seacafe

## Disclaimer

This is an architecture showcase, not investment advice and not a trading system you can run. Nothing here connects to a brokerage account.
