# UI Loading States

Vitue uses Room as the local source of truth, so the UI waits for the first local database snapshot rather than waiting for a network request.

## Startup

- The logo stays until Home has its habits and plans from Room, for 1.5 seconds at most. After that Home shows its own loading state.
- Home is built once, with its data in it, so an empty or half-filled Home never flashes.
- Only the first start on a new phone waits for the cloud, for 2.5 seconds at most. Every later start shows what is in Room at once, and cloud changes are merged afterwards.
- Opening from a notification draws the logo in `LaunchLogo.kt`, because Android shows an empty screen there.

## Screen-level loading

- Home shows a small loader in the daily summary/habit section when the selected date changes. The app shell, date controls, and other screens remain visible.
- History shows a loader below its date controls until the selected day's history is available.
- Progress uses the same History ViewModel loading state and keeps its heading visible.
- Programs shows a loader only in the saved-program section while the local program cache is first read. The program catalogue remains usable.
- Opening a saved program while its data is still loading shows a loader in that content area.
- Static Profile content does not need a loading state. Authentication actions retain their existing button-level loading feedback.

## Manual verification

1. Launch with an account that already has saved habits. The splash should remain until the saved local snapshot is emitted; Home should then appear with correct counts, without an empty-state flash.
2. Launch with an account that has no habits. After the first Room emission, Home should show the genuine empty state.
3. Change the Home date and History date. Only the relevant data section should show its loader.
4. Open Programs. The catalogue should remain visible while saved programs load.
5. Repeat offline. Cached Room data should still render; no screen should wait for Firestore.
