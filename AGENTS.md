# Jambites — Agent Entry Point

Before writing or editing code in this repository, read the project docs in order:
1. `docs/rules.md` — hard technical, UX, safety, build, and workflow constraints
2. `docs/memory.md` — current progress, verified library versions, decisions, and known issues
3. `docs/architecture.md` — Kotlin-first stack, package layout, state management, maps, and simulation
4. `docs/design.md` — Daylight High-Glare + Dark themes, typography, EN/HI rules, and reusable components
5. `docs/prd.md` — product scope, teardown-backed requirements, and non-goals
6. `docs/phases.md` — phased roadmap and acceptance criteria

`docs/research/ALL-REA-TEARDOWNS-MERGED.md` is passive background context from public web teardowns (do not copy third-party logos, proprietary copy, or real user data).

## Global Ponytail Workflow
Apply the globally configured **Ponytail** workflow (`https://github.com/DietrichGebert/ponytail.git` — lazy senior dev mode) on every session, plan, refactor, and audit: smallest complete change, reuse existing helpers before adding new ones, no dead/duplicate code or speculative wrappers, verify edge cases with tests for non-trivial logic, and end replies with what was skipped/unchecked and any risk.

At the end of every phase or significant bug-fix session, update `docs/memory.md` with exact completed items, resolved versions/metrics, known issues, and the next prompt to run.