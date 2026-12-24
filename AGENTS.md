# AGENTS.md: UI/UX redesign (Virtue habit app)

You are an Android engineer working inside this Android Studio project. Your job is to
redesign the UI of **all screens** to match the spec below, in **both light and dark
mode**, without changing business logic, data models, navigation routes or persistence.

Design reference: interactive mockups at
https://claude.ai/artifact/GftMa9gLFHtxT3qZR3H7Pa
(Home, plus Programs, History and Profile in dark and light).
If anything here conflicts with the mockups, the mockups win. Ask the user if still unsure.

---

## 0. Ground rules

1. **UI only.** Do not change ViewModels' public API, repositories, Room/DB schema,
   DataStore keys, analytics events or navigation route names. Adding UI-only state is fine.
2. **Detect the toolkit first.** This file assumes **Jetpack Compose + Material 3**.
   If the project uses XML Views/Fragments, apply the same tokens and layouts with
   Material Components themes (`values/` and `values-night/`) and tell the user.
3. **Work in small phases** (section 9). Build and commit after each phase. Never leave
   the app not compiling.
4. **Both themes are required** for every screen and component. Nothing ships that is
   only checked in one theme.
5. **No hard-coded colors, sizes or strings in screens.** Colors come from the theme
   tokens, text from `strings.xml`, spacing from the spacing object.
6. Placeholder content in the mockups (see section 10) must **not** be copied into the app.
   Always bind to real data.
7. If something is ambiguous, make the most reasonable choice, note it in the PR
   description, and continue. Do not stop to ask unless it blocks the build.

---

## 1. Design principles (apply everywhere)

- **Habits first.** The primary action (marking a habit done) is one tap, visible without scrolling.
- **Show each thing once.** No duplicated information across cards, chips and lists.
- **Quiet by default.** Secondary info (descriptions, syllabus, extra tags) lives on a detail screen.
- **Glass look.** Translucent cards over a soft gradient background with a thin light edge.
- **Thumb-friendly.** Touch targets at least 48dp. Primary actions in the lower half of the screen.
- **Never rely on color alone.** Status is always also text or an icon (for example the check mark and the label "Done today").

---

## 2. Theme and design tokens

Create `ui/theme/` with `Color.kt`, `Theme.kt`, `Type.kt`, `Spacing.kt` and `Glass.kt`.
Support light and dark via `isSystemInDarkTheme()` with an in-app override
(System / Light / Dark) stored in the existing settings store.

### 2.1 Color tokens

Expose these through a `VirtueColors` data class provided with a `CompositionLocal`
(`LocalVirtueColors`), and map the matching ones into Material 3 `ColorScheme`
so standard components pick them up.

| Token | Light | Dark |
|---|---|---|
| `background` base | `#F6EDE1` | `#0D1512` |
| background glow 1 | `#E8C7AD` (top-right, ~48% radius) | `#3A2418` (top-right, ~46%) |
| background glow 2 | `#C9D3B9` (left, ~52%) | `#1C3A2D` (left, ~55%) |
| `card` (glass fill) | White 45% | White 6% |
| `cardBorder` | White 80% | White 13% |
| `textPrimary` | `#3B2A20` | `#F1EBE0` |
| `textMuted` | `#5C4637` | `#B6AD9D` |
| `accent` | `#8A3F1F` | `#EBA77A` |
| `success` | `#2F6B4A` | `#8CCFA8` |
| `successContainer` | `#2F6B4A` at 14% | `#8CCFA8` at 16% |
| `primaryButton` (container) | `#8A3F1F` | `#EBA77A` |
| `onPrimaryButton` | `#FFFFFF` | `#2A1409` |
| `track` (progress/inactive) | `#9A4A26` at 18% | White 10% |
| `selected` (chip/nav selected) | White 75% | `#EBA77A` at 20% |
| `navBar` | White 55% | `#141E1A` at 65% |
| `danger` | `#A3322A` | `#F09A92` |

Cover gradients, which are the same in both themes (text on them is always white over a dark scrim):

- Fitness: `#C2693C` to `#6E2F15` (135 degrees)
- Focus: `#5B6FB0` to `#2C3668`
- Care: `#C97A8C` to `#7A3347`

Rules:
- Do **not** use pure white (`#FFF`) or pure black (`#000`) as surfaces or text in dark mode.
- Body text contrast at least 4.5:1, large text/icons at least 3:1, in both themes.
- Primary buttons use `primaryButton`/`onPrimaryButton` (a solid fill, no gradients).
- Selected chips and the selected segmented option use `primaryButton`; unselected use glass.
- Success (done) states use `success` with a text label or check icon.

### 2.2 Typography

- Headings and numerals: **Cormorant Garamond** SemiBold (greeting, plan names, section titles).
- UI text: **Plus Jakarta Sans** Medium/SemiBold/Bold.
- Load via Downloadable Fonts (Google Fonts provider) or bundled `res/font/`, and always
  declare fallbacks (`FontFamily.Serif` / `FontFamily.SansSerif`).
- Scale (sp): caption/overline 11 (letter-spacing 1.5 to 2), small 12, body 14 to 16, row title 16 bold,
  screen title 22 to 28, hero title 24.
- Use `sp` and never lock font scaling. Layouts must survive 130% font scale without clipping.

### 2.3 Shape and spacing

- Corner radii: cards 22 to 26dp, chips and buttons fully rounded (pill), nav bar 32dp.
- Spacing object: 4, 8, 12, 16, 20, 24dp. Screen horizontal padding 16dp (20dp for headers).
- Elevation is soft: use a subtle shadow (light `0 8 24 @ 12%` warm brown, dark `0 8 24 @ 35%` black).

### 2.4 Glass component

Implement `Modifier.glass(shape)` / `GlassCard { }` in `Glass.kt`:
- Fill = `card`, 1dp border = `cardBorder`, soft shadow.
- **Backdrop blur is optional.** On API 31+ you may blur using the project's existing blur
  approach, or the `dev.chrisbanes.haze` library if the user approves adding it.
  On API 30 and below, or if blur is disabled, fall back to the plain translucent fill.
  The design must read correctly **without** blur.
- Never blur the content inside the card, only what is behind it.

---

## 3. Shared components (build these first)

Build each with `@Preview` for light and dark (`uiMode = UI_MODE_NIGHT_YES/NO`) and large font scale.

| Component | Spec |
|---|---|
| `AppBar` | Overline caption (11sp, accent), title (Cormorant), optional trailing action (44dp+ target). |
| `GlassCard` | See 2.4. |
| `PrimaryButton` | Min height 48dp, pill, `primaryButton` / `onPrimaryButton`, 15sp bold. |
| `SecondaryGlassButton` | Pill, glass fill, `textPrimary`. |
| `FilterChip` | Min height 44dp, pill. Selected = primary colors, unselected = glass. |
| `SegmentedControl` | Glass container, selected segment uses primary colors. 40dp+ segments. |
| `ProgressRing` | Stroke caps rounded, `track` background, `accent` or `success` arc. |
| `ProgressBarThin` | 4 to 6dp, rounded, `track` + fill. |
| `StreakBadge` | Small pill `Nd streak`. Show only when streak at least `STREAK_BADGE_MIN` (constant, default 3). |
| `FloatingNavBar` | 4 tabs (Home, Programs, History, Profile). Pill 64dp tall, 16dp from the edges and bottom. Selected tab = icon + label in a `selected` pill; others icon only. Provide at least 48dp targets and `contentDescription`. Screens add bottom content padding (about 100dp, more when the plan card is docked) so nothing hides behind it. |
| `UndoSnackbar` | Dark surface, "Marked done" + Undo (44dp+ target). |
| `CoverCard` | Gradient cover + oversized faint line icon (white 22%) + bottom scrim (black 60% to 0) + white text. |

---

## 4. Home screen

Goal: the habit list is visible and tappable immediately.

Top to bottom:
1. **Compact app bar** (about 56dp). Left: caption with greeting ("Good morning, <name>", 12sp, accent), and below it the date title ("Today, Dec 16" 22sp bold) with a small chevron.
   Tapping the title expands a **glass week strip** (7 days, 48dp tall, selected = primary, future days dimmed and disabled). It collapses after selection.
   Right: **Go Premium** pill (44dp, primary colors, crown icon). Hide it for premium users.
2. **Progress line**: "N of M completed" left, "%" right, 4dp progress bar below. No card around it.
3. **Habit list**, grouped by time of day with small overline labels (for example ANYTIME, EVENING with "After 5 PM").
   Current/anytime group first. Each row is a `GlassCard`, min height 72dp:
   - Leading 40dp icon tile, habit name (16sp bold, single line with ellipsis, never truncate before it has to), optional `StreakBadge`, trailing **48dp check circle**.
   - **The check circle toggles done in one tap.** Tapping the rest of the row opens a dropdown inside the same
     card with three options: Mark as not done (or Mark as done), Rest day, Archive habit. One row is open at a time.
   - Done state: row tint = `successContainer`, name struck through at 55% opacity, circle filled `success` with white check.
   - Gestures (if feasible with the current list implementation): swipe right = done, swipe left = rest/skip. Also expose these as accessibility custom actions.
   - Long-press or row overflow opens details and edit. No helper text such as "Tap card for options".
   - On toggle: light haptic (`HapticFeedbackType.TextHandleMove` or the project's equivalent), a short check animation (150 to 250ms), then show `UndoSnackbar`.
4. **Docked plan card** just above the nav bar (60dp): small progress ring, plan name, "Day N · X% complete", chevron. Whole card opens the plan. If several plans are active, show a 2-dot pager on the right that switches plans (or support horizontal swipe).
5. **"New habit" extended FAB**: 52dp, primary colors, plus icon with the label "New habit", bottom-right, above the plan card. It must not overlap rows' check circles when the list is short.
6. **Floating nav bar.**

Edge cases: empty state (illustration/icon + "Add your first habit" + primary button), all done (greeting becomes a short celebration line, soft animation), many habits (list scrolls, FAB and docked card stay).

Remove from Home: the big progress card, the Done/Rested/Left pills, the always-visible filter chips (show chips only when there are 8 or more habits), the history button in the header.

---

## 5. Programs screen

Top to bottom (scrollable):
1. `AppBar` with overline "GUIDED PLANS", title "Find a plan", and a 44dp search icon button.
2. **Your plans** (only when the user has active plans). Header row: "Your plans" left, "X of N sessions done today" right (success color).
   - Horizontal **snap carousel** of hero cards, 176dp tall. **1 active plan = full width. 2 or more = 84% width** so the next card peeks. Show dots under it when more than one.
   - **Hero card** = `CoverCard`: gradient cover for the plan's category, oversized faint icon top-right, top-left pill "Day N of M" (black 38%), bottom-left plan name (Cormorant 24sp), today's session (13sp, 1 line), thin progress bar with %, and a **52dp round action button** bottom-right:
     - not done today: primary fill with a play icon, label "Start <plan> session"
     - done today: white fill with a green check, label "<plan>: done today"
   - Tapping the card body opens plan detail. Tapping the button starts today's session.
   - For 4 or more active plans, show the first 3 plus a "See all" link.
3. **Explore plans** header with a **grid/list switch** (two icon buttons in a glass pill).
   Default = grid (2 columns, tile height 176dp). List = 1 column, tile height 112dp. Remember the choice.
4. **Category chips** (All plus the categories present in the data), horizontally scrollable, 44dp.
5. **Plan tiles**: `CoverCard` with category overline, plan name (15sp bold), meta line (for example "60 days · 4 to 5/wk"). **Exclude plans the user is already doing** from this list.

Do not show: long descriptions, tag chips, "Syllabus" buttons or the intro paragraph on the list. Move them into plan detail.

Plan detail (new screen if it does not exist, otherwise restyle): cover header using the same cover, then description, weekly syllabus, and one primary "Start plan" / "Continue" button.

---

## 6. History screen

Top to bottom (scrollable):
1. `AppBar` ("RHYTHM & INSIGHTS" / "Your History") with a 44dp calendar icon button for a custom date range.
2. **One range control**: segmented 7D / 30D / 90D / All. Remove duplicate "Last 7 days" chips.
3. **Summary card**: 92dp progress ring with the % inside, an overline showing the range label (for example "LAST 7 DAYS"), one short motivational sentence (Cormorant 21sp). Below a divider: three stats (Done in `success`, Rested in `textMuted`, Open in `accent`).
   Always label the period so it never conflicts with today's 0%.
4. **Habit progress** (section title in Cormorant 22sp): one glass card, one block per habit with name, `StreakBadge`, 6dp progress bar, %, and "x/y recorded days".
5. **Rhythm card** with a 2-option segmented control: **This week | 12 weeks**.
   - This week: 7 bars (24dp wide, max 64dp tall, empty = 8dp stub), weekday labels, selected/today label in `accent`, caption "Dec 14 – Dec 20 · Wed 16: 0 of 3 done".
   - 12 weeks: heatmap with 22dp cells, 4dp gaps, 12 columns by 7 rows, done = `success`, empty = `track`, today = outlined in `accent`. Tapping a cell shows that day's detail. Caption "N perfect days · M active".

Provide `contentDescription` or `semantics` summaries for charts (for example "Mon 3 of 3 done").

---

## 7. Profile screen

Top to bottom:
1. `AppBar` ("YOUR SANCTUARY" / "Profile").
2. **Identity card**: 56dp avatar circle (initials, accent border), name (Cormorant 22sp), email (ellipsized), sync status line in `success` ("Synced · works offline").
3. **Premium card** (hide if already premium): solid brand-clay gradient fill, crown icon, "Go Premium", one-line benefit, white "Upgrade" pill button. It is the only gradient fill allowed besides covers.
4. **One grouped glass list** with dividers (no separate card per row), each row at least 60dp with a 36dp icon tile and a **one-line** subtitle:
   - Appearance (segmented: System / Light / Dark)
   - Daily reminders (inline switch, subtitle shows the times)
   - Quick guide and starter habits
   - Privacy and health notice (with app version)
   Remove rows that duplicate bottom-nav tabs (Progress History, Guided Plans).
5. **Sign out**: full-width glass button, 52dp.
6. **Delete account**: small `danger` text button at the very bottom, always behind a confirmation dialog.

---

## 8. Cross-cutting requirements

**Accessibility**
- Min touch target 48dp. Every icon-only button has a `contentDescription`.
- Merge row semantics (`Modifier.semantics(mergeDescendants = true)`) with the state ("Drink water, not done, double tap to mark done").
- Respect system font scale and "remove animations". Don't use color as the only indicator.
- Check TalkBack order on all four screens.

**Motion**: 150 to 250ms easing for state changes, no looping or decorative animations. Respect reduced motion.

**Performance**: use `LazyColumn`/`LazyVerticalGrid` with stable keys, `remember` derived data, no blur on scrolling lists if frame time suffers (fall back to the translucent fill).

**Insets**: use edge-to-edge with `WindowInsets.systemBars` and `navigationBars` handled. Keep content clear of the status bar and gesture area.

**Localization**: all new text in `strings.xml`. Support RTL (use `start`/`end`, mirror chevrons).

**Responsive**: phone first. On wide screens (tablet/foldable), center content at about 600dp max width.

---

## 9. Execution plan

Do these in order, committing after each (`feat(ui): ...`):

1. **Recon**: list screens/composables, current theme, navigation graph, DI. Summarize in the PR description. Confirm Compose vs XML.
2. **Theme**: tokens (2.1), typography (2.2), spacing/shape (2.3), theme switch with System/Light/Dark.
3. **Shared components** (section 3) with previews in light and dark.
4. **Home** (section 4).
5. **Programs and plan detail** (section 5).
6. **History** (section 6).
7. **Profile** (section 7).
8. **QA pass**: see the checklist below. Fix everything you find.

After each phase run:
```
./gradlew assembleDebug
./gradlew lint
./gradlew test
```
If the project has screenshot tests (Paparazzi/Roborazzi), update the goldens for both themes.

### Definition of done
- [ ] All four main screens plus plan detail match the mockups in light **and** dark.
- [ ] No hard-coded colors/dp/strings left in the touched screens.
- [ ] Contrast checked (at least 4.5:1 body) on every screen in both themes.
- [ ] 130% font scale: nothing clipped or overlapping.
- [ ] TalkBack labels present, targets at least 48dp.
- [ ] Marking a habit done = one tap on the check circle, with haptic and Undo.
- [ ] Works with 0, 1, 2, 3 and many habits, and with 0, 1, 2, 3 active plans.
- [ ] Back stack, deep links and saved state unchanged.
- [ ] Build, lint and tests pass.

---

## 10. Mockup placeholder content (do not ship)

These were invented to complete the mockups. Always use real data in the app:
- Second and third plan names/descriptions and their "Today:" lines
- Plan metadata (durations, days per week) for plans not visible in the original screens
- The 12-week heatmap values and the History habit percentages
- The email address and name shown on the Profile screen
- Premium benefit copy ("Support your growth journey"), which should be replaced by real benefits
