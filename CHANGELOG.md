# Changelog

## 0.18.0 (build 143) — 2026-07-17

### Fixes
- Deduplicate chat messages by ID on load to prevent BFF context duplicate crash
- Chat deep-link highlight scroll now properly waits for layout before animating
- Force `CHAT_MENTION` notification type when `messageId` is present (fixes cold-start routing)
- Decouple auth-wait from `snapshotFlow` to unblock cold-start notification navigation
- Align game cost/reward defaults with BFF actual values
- Prevent pending composition crash on `AnimatedVisibility`/`ModalBottomSheet` teardown

## 0.17.54 (build 142) — 2026-07-16

### Features
- Chat notification deep links load target message via context API (older/newer window)
- Route cold-start chat notification launches after auth completes

### Fixes
- Frontend username validation aligned with BFF: 3–15 alphanumeric characters

## 0.17.3 (build 142) — 2026-07-13/15

### Features
- Anisurge `.asx` extension packs — install Anokoto from official catalog
- Anokoto MegaPlay built-in stream source
- Chat mention deep links

### Fixes
- Anisurge pack test button resolves stream URL, not search
- Expand Anokoto HLS into Auto + quality ladder

## 0.17.1 (build 138) — 2026-07-13

### Fixes
- Anikoto proxy and subtitle handling
- Live video profile pictures
- Watch XP capped at level 75

## 0.17.0 (build 139) — 2026-07-13

### Features
- Premium video avatars encoded as 6s WebM with MP4 fallback
- Emoji reactions on chat messages
- Honor default Sub/Dub language preference on stream start

### Fixes
- Smooth community chat scrolling
- App lock UX refinements
- Looping video profile pictures
- Show newly equipped avatar frames for other users in real-time
- Convert large chat images to WebP before upload
- Show image attachment for level 10+ (not staff-only)

## 0.16.31 (build 138) — 2026-07-11

### Features
- Google Authenticator-style TOTP 2FA setup with QR code and key entry
- Optional app lock with biometrics
- Sessions page — list and revoke logged-in devices
- BFF FCM registration check and re-register on app open
- Reply UI with quote jump and open chat from reply/mention push notification
- Chat highlight scroll and flash on deep-link open

### Fixes
- Security tab layout, hierarchy, and button polish
- Remove nested `verticalScroll` from Security and Sessions pages
- Clear focus before composable teardown to prevent pending composition crash
- Use `FragmentActivity` for biometrics (no AppCompat theme required)
- Anime share and `anisurgex://` deep links open target screen
- Flix-if berry rewards and mines profit UI + flash
- Chat XP layout
- Keep Security action buttons single-line

## 0.16.30 (build 138) — 2026-07-11

### Fixes
- General crash hardening
- OP rank display in chat
- Chat image attachment at level 10

## 0.16.15 (build 137) — 2026-07-11

### Features
- Google Cast with softsub support for stream playback

### Fixes
- TV: D-pad exit dialog, rail focus, lean player, auto server
- D-pad focus on bottom navigation

## 0.16.10 (build 136) — 2026-07-09

### Fixes
- Pending composition crash on `AndroidView` removal

## 0.16.9 (build 135) — Base version
