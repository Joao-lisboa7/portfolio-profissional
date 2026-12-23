# Estatísticas screens

**Verifier**: independent sub-agent (author != verifier)
**Round**: 1

| Screen | Compared with | Verdict | Finding |
| --- | --- | --- | --- |
| `captures/statistics-mobile.running.png` | spec.md (DASH-33 and content criteria; no binding prototype) | diverges | 1 row differs; user: "Aceitar e anotar (Recomendado)" |

Picture taken by the verifier: `/statistics`, 30 days, window 360x780 at 1x (layout width 345px, 15px scrollbar), full page, `GET /api/wakatime` and `/api/projects` intercepted with simulated data (long public project name, private item, 10 frameworks, editors and operating systems).

Horizontal scroll of the page: none (document `scrollWidth` 345 = `clientWidth` 345; `scrollX` stays 0). The heatmap with 30 days fits and needs no scroll. The navbar content is 427px wide in a 345px layout and is clipped, not scrollable.

### `captures/statistics-mobile.running.png`

| Element | Result | Picture draws |
| --- | --- | --- |
| DASH-33 navbar fits in the 360px window (shared site header above the dashboard) | differs | only back, `STATISTICS`, `ENG`, `POR` are visible; the two icon buttons (mail, user) are off-window, right edges at 379px and 427px of 345px, unreachable since the page does not scroll; `STATISTICS` touches `ENG` |
| DASH-33 blocks stacked in one column | same | |
| DASH-33 no horizontal page scroll; only the heatmap may scroll | same | |
| page title and intro text | same | |
| DASH-26 period selector 30 days / last year / all time, 30 days checked | same | `ALL TIME` wraps to a second line |
| DASH-19 KPI total time with active days | same | |
| DASH-19 KPI daily average per active day | same | |
| DASH-19 KPI AI share of added lines | same | |
| DASH-19 / DASH-24 KPI focus project, long name linked | same | name wraps to four lines, nothing cut |
| DASH-17 heatmap with active over total days, current and longest streak | same | |
| DASH-18 stacked timeline by day: coding, AI coding, other | same | |
| DASH-20 donut AI and human with legend | same | |
| DASH-20 days with AI use and human-review note | same | |
| DASH-22 AI tools with percent | same | |
| DASH-25 top 7 languages plus Other, with time | same | |
| DASH-25 / DASH-10 projects, private item translated | same | |
| DASH-24 public project matching the portfolio rendered as link | same | |
| DASH-25 / DASH-23 frameworks with days of use | same | |
| DASH-25 compact card of editors and operating systems | same | |
| DASH-32 "View data" text access under each chart | same | |
| DASH-30 footer with `updatedAt` date; no stale/syncing notice for fresh data | same | |
