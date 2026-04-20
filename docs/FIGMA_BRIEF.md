# Sri Gokul Dham Product and UI Brief

This document reflects the app that is currently being built in code. It replaces the earlier Figma-first brief and should be treated as a product and visual reference for the Android app and supporting admin scaffold.

## Current Direction
- Code-first Android app built in Kotlin + Jetpack Compose
- Simple companion admin web scaffold for temple staff
- Firebase-backed architecture for authentication, database, storage, and notifications
- Visual style shifted from warm devotional festival tones to a premium dark, modern, slightly futuristic product aesthetic

## Product Goals
- Make `Sri Gokul Dham` feel polished, smooth, and trustworthy
- Keep the app easy to understand for temple visitors and regular devotees
- Balance spiritual content with a modern app experience
- Keep the UI minimal, fast, and high contrast rather than ornate

## Visual Direction
- Premium dark mode interface
- Deep charcoal and matte black foundations
- Accent colors built around neon violet, electric cyan, and selective gold gradients
- Glassmorphism-inspired surfaces with soft blur, translucent fills, and gradient strokes
- Bold but minimal cards, generous spacing, and rounded corners
- Motion-rich UI with subtle scale, fade, and spring interactions

## Color Direction
### Foundation
- `Deep Charcoal` `#0F172A`
- `Matte Black` `#020617`
- `Slate Surface` `#111827`

### Accent
- `Neon Violet` `#8B5CF6`
- `Electric Cyan` `#22D3EE`
- `Gold` `#F59E0B`
- `Soft Gold` `#FCD34D`

### Supporting
- High-contrast white and cool gray text
- Soft translucent white overlays for glass cards
- Error and warning colors should remain accessible and easy to read on dark surfaces

## Typography
- Modern sans-serif direction similar to `Inter`, `Satoshi`, or `SF Pro`
- Strong hierarchy with:
  - bold display treatment for headers
  - compact, clear labels
  - comfortable body text for posts and temple information
- Typography should do more work than borders for structure

## Motion Direction
- Tap feedback on key controls using scale plus opacity change
- Smooth screen transitions with fade, slide, and slight zoom
- Auto slider motion on Home
- Shimmer skeleton loading states instead of plain empty placeholders
- Motion should support focus and clarity, not distract from devotional content

## Main Navigation
- Bottom navigation currently built around:
  - Home
  - Darshan
  - Social
  - Media
  - More

## Core Product Rules
- Login is mandatory on first open
- Google sign-in is implemented with Credential Manager + Firebase Auth
- After sign-in, first-time users must complete profile information
- Profile currently collects:
  - Full Name
  - Phone Number
  - Gender
  - Age
- Gender selection is button-based, not free-text
- Daily Darshan supports multiple images per day
- Exactly one darshan image is featured each day
- Featured darshan supports manual wallpaper action
- Auto wallpaper remains optional and opt-in
- Donation must work without requiring 80G
- `Need an 80G receipt?` is optional help, not a required flow
- For events, the 80G helper should only appear after the user taps the event donation action

## Home Screen Rules
- Home contains a top automatic slider with 4-5 items total
- Slider composition:
  - 1 featured darshan of the day
  - 2-3 upcoming events
  - 1 latest lecture or latest video
- Slider supports auto-advance, swipe, and deep linking
- Home also includes quick actions and supporting content sections below the slider

## Social Section Rules
- Events and Blogs are merged into one bottom-nav section called `Social`
- Social currently uses switchable views for:
  - Events
  - Blogs
- Event cards expand in place to reveal more details and donation actions
- Blog cards expand in place to reveal engagement details such as likes and comments

## Current Major Screens
- Splash
- Google sign-in
- First-time profile form
- Home
- Darshan
- Social
- Media
- More

## Key Interaction Notes
- `Continue with Google` starts Credential Manager sign-in
- `Donate` uses UPI deep linking where applicable
- `Need an 80G receipt?` opens WhatsApp with prefilled text:
  - `I want an 80g receipt`
- `Call Temple` opens the dialer
- `Message on WhatsApp` opens WhatsApp
- Wallpaper and notification permissions should remain contextual

## Implementation Reality
- The app shell, auth flow, theme foundation, and primary screens are already scaffolded
- Firebase setup is partially connected
- Some content is still driven by placeholder repository data while backend wiring continues
- This brief should guide documentation and implementation decisions, not a separate design tool workflow
