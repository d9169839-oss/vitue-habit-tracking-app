# Adaptive UI and display-size support

## Goal

Vitue should adapt to available **window width in dp**, not a hard-coded 720p/1080p pixel resolution. Android density, font scale, split-screen, orientation and system display settings all affect usable space. Two devices with the same pixel resolution may have different dp widths.

## How it works

- Screens are designed for phones first. On wide windows the content is centered with a maximum width of 600 dp.
- Explore plans is a grid of two columns, or a list if the person chooses it.
- Chips and choices wrap, and every screen scrolls when height is small, so nothing is cut off at 130% text.

## Required manual QA

Test on emulator/device configurations representing:

- 720 × 1280 and 1080 × 1920 pixel devices, both portrait and landscape.
- Compact-width Android phone (about 360 dp), medium window (600–899 dp), and wide/tablet window (900 dp or more).
- Split-screen or resizable emulator windows.
- Font scale 1.0 and 1.3–1.5.
- Long localized strings, long program titles/descriptions, empty catalog and premium dialog.
- Login/register, Home, History, Programs catalog, detail, personalization, review, active plan and Profile.
- Bottom navigation and dialog buttons remain reachable; no unintended horizontal scrolling or clipped text.

## Acceptance criteria

- No screen relies on a fixed pixel width or fixed screen resolution.
- Content scrolls vertically when the available height is small.
- Interactive elements remain reachable at larger font scales.
- No layout regression is considered verified until the project builds and the manual matrix above has been run on emulators or devices.
