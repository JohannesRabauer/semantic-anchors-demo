# 001. Risk Classification — backend

**Date:** 2026-05-07
**Status:** Proposed

## Context

This ADR documents the vibe-coding risk classification for the `backend` module
(`./app/`) of the semantic-anchors-demo project, assessed using the
[Vibe Coding Risk Radar](https://llm-coding.github.io/vibe-coding-risk-radar/).

The backend is a Java + Quarkus application with a Vaadin UI and a PostgreSQL
database, serving as the implementation target for a live coding demo on
Semantic Anchors. A significant portion of this code will be AI-generated
(Claude Code), which is precisely what this risk classification addresses.

### Dimension Scores

| Dimension | Score | Level | Reasoning |
|---|---|---|---|
| Code Type | 3 | API / DB Queries | REST endpoints + Hibernate/Panache ORM are the core of the application |
| Language | 1 | Statically typed | Java — strong compile-time type checking |
| Deployment | 0 | Personal / Prototype | Demo session application, not publicly deployed |
| Data Sensitivity | 0 | Public data | Domain data is train names and station names — no personal data |
| Blast Radius | 2 | Data loss (recoverable) | Wrong or lost schedule data is recoverable from backups; no safety impact |
| LLM Runtime | L0 | No LLM | The app itself contains no LLM. Claude Code controls it externally via REST API (the Semantic Contract). |

### Tier Calculation

```
base     = max(3, 1, 0, 0, 2) = 3
baseTier = 3
floor    = L0 → 1
tier     = max(3, 1) = 3
```

## Decision

We classify `backend` as **Tier 3 — High Risk**, determined by Code Type = 3
(API / DB Queries).

The decisive factor is the REST API surface and ORM layer: AI-generated SQL
queries and REST handlers can introduce injection vulnerabilities, incorrect
query semantics, or broken validation logic that are not caught by compilation
alone.

Tier 3 requires — in addition to all Tier 1 and Tier 2 measures — mandatory
human review of all changes to API endpoints and DB queries, plus penetration
testing before any public exposure.

## Consequences

**Positive:**
- A clear quality baseline is established before AI-generated code is written.
- Reviewers know which parts of the codebase carry the highest risk (API layer).
- The classification provides a structured handoff for future security reviews.

**Negative:**
- Mandatory human review adds overhead to the demo workflow.
- Tier 2 measures (SAST, SonarQube) are not yet configured — they represent
  open technical debt that must be addressed before production use.
- Penetration testing is aspirational for a prototype; it must be scheduled
  if the project graduates from demo to real deployment.
