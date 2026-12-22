# Projetos screens

**Verifier**: independent sub-agent (author != verifier)
**Round**: 2

| Screen | Compared with | Verdict | Finding |
| --- | --- | --- | --- |
| `captures/projects.running.png` | `captures/projects.png` | matches | |
| `captures/projects-mobile.running.png` | criterion PRJ-29 (no source capture) | matches | |

Pictures: retaken by the verifier, full page, at 1440 and 375 px wide, in EN. Capture coordinates are inside the drawn frame, without the white margin. Fonts and colours are not judged (AD-008). Round 2 retook `projects.running.png` and judged only its 5 `differs` rows.

### `captures/projects.running.png`

| Element | Result | Picture draws |
| --- | --- | --- |
| header: hamburger, 08MS, ELDRITCH, V4.2.0 | same | site navbar (AD-009) |
| page order: hero, filter bar, card grid, final call; content from x=160 to x=1280 | same | |
| hero: text column on the left, panel on the right, vertically centred | same | |
| hero: short red line and small spaced line above the title | same | real text (AD-010) |
| hero: large title in capitals | same | one gold line, "Projects" (AD-010) |
| hero: description, about 29px line pitch | same | two lines, shorter real text (AD-010) |
| hero: solid red button, 56px high, label and right arrow | same | "View projects" (AD-010) |
| hero: SYST_SECURE_AUTH with icon | same | absent (AD-010) |
| panel: 520 x 340 box, thin border, four gold corners | same | 520 x 346, 8px further right, flush with the cards |
| panel: heading left, bracketed red mark right, separator below | same | real text (AD-010) |
| panel: three `>>` lines, 20px line pitch | same | 20px line pitch |
| panel: `[....] 100%` bar | same | absent (AD-010) |
| panel: gold italic `//` sentence | same | real text (AD-010) |
| panel: lower separator, then code, database and globe icons | same | |
| filter bar: funnel icon, options on one row, line across the page below | same | |
| filter bar: "All" selected, gold border and gold text, 72 x 36 | same | |
| filter bar: other options without border | same | real categories (AD-012) |
| filter bar: 16px gap between options | same | 16px gap |
| filter bar: count aligned right | same | "6 projects" |
| filter bar: line before the count, 96px, even along its whole length, 2px | same | 96px, 2px, one even colour |
| grid: three columns, two rows, 347px cards, 40px gaps, equal height per row | same | |
| card: image on top, about 192px, fading to black at the bottom | same | fourth card has no image and shows the default background (PRJ-18) |
| card: status badge at the top right of the image | same | real statuses (AD-012) |
| card: REF line above the title | same | absent (AD-012) |
| card: title in capitals over the lower part of the image | same | |
| card: 42px red box with icon left of the description | same | |
| card: icon in the red box is an empty scroll | same | empty scroll, drawn 16px wide against 18px |
| card: description, 24px line pitch | same | shorter texts |
| card: bordered technology chips, 8px gaps, wrapping when needed | same | |
| card: separator, then cube icon and year on the left | same | |
| card: chip icon and "Stable" beside the year | same | absent (AD-012) |
| card: two 40px square buttons on the right, repository and external link | same | Orders API has one and Report Engine none (PRJ-28) |
| card: first card red border, glow and corners; the others gold corners | same | |
| final call: full-width bordered box, red glow top right, gold glow bottom left | same | 462px high against 500px; the text takes one line instead of two (AD-011) |
| final call: centred gold bolt, 48px icon (drawn 39 x 43) | same | 48px icon, drawn 34 x 44; the icon library draws this bolt slightly narrower |
| final call: centred title in capitals, centred grey text | same | real text (AD-011) |
| final call: red button and outlined button side by side, 64px high, 24px gap | same | dimmed because disabled (AD-011) |
| footer: metrics, version, central text, icons | same | absent (AD-009) |
| render: nothing overlapping, cut off or unreadable | same | |

### `captures/projects-mobile.running.png`

| Element | Result | Picture draws |
| --- | --- | --- |
| cards in one column at 375px | same | |
| no horizontal scroll at 375px (scrollWidth 375, page does not move sideways) | same | |
| two columns at 640px, three at 1024px (measured, not in the picture) | same | |
| hero stacked: text, then panel | same | |
| filter options wrap to two rows inside the page, count below | same | |
| cards: title, badge, chips, year and buttons inside the card, nothing overlapping | same | |
| final call: buttons stacked, text inside the box | same | |
