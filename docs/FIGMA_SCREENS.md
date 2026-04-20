# Sri Gokul Dham Screen Blueprint

This screen blueprint describes the currently implemented app structure and intended behavior of the main Android experience.

## 1. Splash
- Dark premium background with glow and gradient treatment
- Temple name lockup: `Sri Gokul Dham`
- Used as branded loading state during startup and auth transitions

## 2. Auth Screen
- Focused sign-in screen with premium dark theme
- Single primary CTA:
  - `Continue with Google`
- Short explanation about updates, interaction, and personalized access

## 3. First-Time Profile Form
- Required after first sign-in if profile is incomplete
- Fields:
  - Full Name
  - Phone Number
  - Gender
  - Age
- Gender is selected through two buttons:
  - `Male`
  - `Female`
- Primary CTA:
  - `Complete Profile`

## 4. Home
- Greeting header
- Automatic top slider with 4-5 items total
- Slider composition target:
  - 1 featured darshan
  - 2-3 upcoming events
  - 1 latest lecture or video
- Slider cards auto-advance and can be swiped manually
- Quick actions:
  - Darshan
  - Events or Social destination
  - Donate
  - Contact
- Supporting sections below the slider:
  - Upcoming events
  - Latest videos
  - Daily lectures
  - Recent blogs
- Loading state should use shimmer skeletons

## 5. Darshan
- Chronological daily darshan feed
- Each darshan entry can contain multiple images
- Exactly one image is treated as the featured image of the day
- Featured image receives priority treatment in preview cards

## 6. Darshan Detail
- Featured image hero area
- Additional daily images shown below
- Actions:
  - `Set as Wallpaper`
  - optional wallpaper automation preference
- Lock-screen support remains device-dependent and should fail gracefully

## 7. Social
- Unified section for both Events and Blogs
- Prevents Blog from being buried under `More`
- Social supports toggling between:
  - Events
  - Blogs

## 8. Social: Events View
- Event cards show:
  - image
  - title
  - date
  - short summary
  - donation availability
- Event cards expand in place when selected
- Expanded event card can show:
  - longer description
  - venue or timing context
  - `Donate for This Event`
- `Need an 80G receipt?` should appear only after the user taps the donate action for that event
- 80G helper remains optional and should never block donation

## 9. Social: Blogs View
- Blog cards show:
  - title
  - excerpt
  - engagement summary
- Blog cards expand in place when selected
- Expanded blog view reveals:
  - full content area or larger excerpt area
  - likes
  - comments area

## 10. Media
- Unified destination for temple videos and daily lectures
- Video and lecture cards follow a shared modern card pattern
- Items launch externally to YouTube

## 11. More
- Secondary destination for utility and informational sections
- Intended to hold items like:
  - Contact
  - Donate
  - Settings
- Blog should not live here anymore

## 12. Contact
- Temple phone number
- `Call Temple` action
- `Message on WhatsApp` action
- Address and timings area

## 13. Donate
- Main donation call to action via UPI
- Optional 80G guidance can be shown here as a helper surface
- The main donation flow must remain simple and uninterrupted

## 14. Settings
- Notification preferences
- Wallpaper preference
- Profile summary
- Sign out

## 15. Loading States
- Prefer skeleton shimmer blocks and glass placeholders
- Avoid plain spinners as the primary experience for content loading

## 16. Error States
- Calm, short, retryable messaging
- Clear CTA to recover

## Interaction Flow Summary
- Splash -> Auth -> Profile Setup -> Home
- Home -> Darshan -> Wallpaper actions
- Home -> Social -> Event expand -> Donate -> Optional 80G helper
- Home -> Social -> Blog expand -> Like / Comment
- Home -> More -> Contact / Donate / Settings
