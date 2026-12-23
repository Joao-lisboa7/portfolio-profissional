# estatisticas verification

verified_sha: 85b36113ced87dd2bf9c370cbc2268bae13d2a61
**Verdict**: PASS
**Proofs**: `proofs.md` at 85b36113ced87dd2bf9c370cbc2268bae13d2a61
**Verifier**: independent sub-agent (author != verifier)

## Findings

None - diff read against the spec, the answers and Must never; one throwaway probe outside the repo ran the real `StatisticsAggregator` at HEAD with 9 allowed projects and 1 private one (result in the first note).

## Notes

- With more than 7 allowed projects in a range plus private time, the allowed ones past the cap are dropped, not summed anywhere. Probe: P1..P9 allowed + 1 private, total 9455 s, listed 7472 s, percents add to 79% (P8 and P9 are gone). No criterion asks for the remainder (DASH-10 covers the non-allowed, DASH-25 says "up to 8", the design caps at 8 items), but the Goal says the time blocks close. It needs 8 or more allowed projects with time.
- The focus project KPI is the top allowed project, even when private time is larger.
- A snapshot taken while WakaTime was still syncing is cached for the full 3 h or 12 h, so the syncing notice can outlast the processing.
- The DASH-24 scroll to the card was read in the code, not walked in a browser.
- C1 (360px walk) was not judged here; it belongs to `screens.md`.
