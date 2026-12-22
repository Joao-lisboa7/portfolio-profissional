# Projetos verification

verified_sha: 4ec03407d82ab7e80da2291366b881fcd9ae1d54
fix_pass_sha: 8fb51da0a6f84ab424934395dc50ec076e063590
**Verdict**: PASS
**Proofs**: `proofs.md` at 4841784
**Verifier**: independent sub-agent (author != verifier)

## Findings

None - probes run: PUT reordering technologies and omitting each optional link; POST with odd values for year, category, status, technologies, title and URLs; migration script after the new back-end had already booted on the old table with rows (H2); page with network failure, 404, 500, non-JSON 200 and empty 200, each followed by a failed retry (PRJ-22/N2).

## Notes

- Decimal `year` is truncated, not refused: `2100.9` is saved as 2100 and `2025.5` as 2025 (PRJ-11 edge).
- `category` and `status` accept enum ordinals: `0` is saved as `FULLSTACK` / `IN_DEVELOPMENT`.
- `category` or `status` sent as `""` or an unknown value returns 400 and saves nothing, but without `errors`, so the field is not named. An omitted `category`, `status`, `year` or `technologies` does name it (PRJ-10).
- A title made only of a non-breaking space is accepted: `@NotBlank` does not treat it as blank.
- The URL patterns check little beyond the prefix: `http://?` is accepted as `repoUrl`, and `/\evil.com` as `imageUrl`, which browsers resolve as another host (PRJ-12 edge).
- Not probed, from reading the CSS: `.project-card__cover` is 12rem high with `overflow: hidden` and the title aligned to the bottom, so a title near the 120-character limit may be cut at the top and meet the status badge.
- The migration was exercised on H2 only; PostgreSQL remains unproven, a risk the user accepted (design.md).
- C1 and C2 are not judged here; they belong to the screens sub-agent (`screens.md`).
