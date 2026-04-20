# Sri Gokul Dham Implementation Foundation

This document reflects the code-first implementation that currently exists in the repository. It replaces the earlier post-Figma handoff framing.

## Current Stack
- Android Studio
- Kotlin
- Jetpack Compose
- Navigation Compose style app shell
- MVVM-oriented presentation flow
- Firebase Authentication
- Cloud Firestore
- Firebase Storage
- Firebase Cloud Messaging planned
- Cloud Functions planned
- WorkManager planned for wallpaper automation
- Next.js-based admin scaffold

## Current Build Status
- Android app scaffold is implemented and builds successfully
- Debug builds can be installed and run on the emulator
- Google sign-in flow is wired with Credential Manager + Firebase Auth
- Firebase project setup has begun with:
  - `google-services.json`
  - Firestore
  - Storage
- Some screens still use placeholder repository data while backend integration is completed

## Current App Structure
### Android packages
- `auth`
- `core/data`
- `core/designsystem`
- `home`
- `ui`

Additional product sections are represented in the UI layer and repository layer for:
- Darshan
- Social
- Media
- More

### Admin scaffold
- `admin/` contains a starter web app structure for staff-facing management
- It is currently a scaffold, not a complete production CMS

## Current UX Constraints
- Login at app start
- Profile completion required after first sign-in when data is incomplete
- Gender selection is button-based, not a text field
- Social merges Events and Blogs into a shared section
- 80G helper remains optional
- For event donations, 80G help appears only after the donate action is tapped
- Wallpaper automation remains opt-in
- Notification permissions remain contextual

## Current Theme Direction
- Premium dark mode
- Deep charcoal and near-black surfaces
- Neon violet and electric cyan accents
- Selective gold gradients for premium emphasis
- Rounded surfaces and glass-style cards
- Motion-heavy but controlled interactions

## Implemented and Planned Data Types
### Darshan
- `id`
- `date`
- `title`
- `description`
- `featuredImageId`
- `published`

### Darshan Image
- `id`
- `darshanId`
- `imageUrl`
- `caption`
- `isFeatured`
- `sortOrder`

### Event
- `id`
- `title`
- `description`
- `coverImageUrl`
- `eventDateTime`
- `venue`
- `donationEnabled`
- `upiLink`
- `published`

### Video
- `id`
- `title`
- `youtubeUrl`
- `thumbnailUrl`
- `publishedAt`
- `published`

### Lecture
- `id`
- `title`
- `youtubeUrl`
- `thumbnailUrl`
- `publishedAt`
- `published`

### Blog
- `id`
- `title`
- `body`
- `coverImageUrl`
- `authorName`
- `publishedAt`
- `published`

### Comment
- `id`
- `blogId`
- `userId`
- `text`
- `createdAt`

### Like
- `id`
- `blogId`
- `userId`
- `createdAt`

### User Profile
- `id`
- `displayName`
- `phoneNumber`
- `gender`
- `age`
- `photoUrl`

### User Preferences
- `id`
- `notificationsEnabled`
- `eventNotificationsEnabled`
- `blogNotificationsEnabled`
- `videoNotificationsEnabled`
- `lectureNotificationsEnabled`
- `autoWallpaperEnabled`

## Home Composition Rules
- Top slider should contain 4-5 items total
- Priority composition:
  - 1 featured darshan of the day
  - 2-3 upcoming events
  - 1 latest lecture or video
- Fallback order when content is missing:
  - featured darshan
  - upcoming events
  - latest lecture
  - latest video

## Current Repository Reality
- `TempleRepository` currently provides demo or placeholder content for the UI
- `EventItem` includes donation support through `upiLink`
- Real Firestore-backed content reads are still a next implementation step for some surfaces

## Next Implementation Priorities
- Complete Firestore-backed content loading
- Finish auth failure handling and profile persistence polish
- Wire real donation, contact, and configuration data from backend
- Add notification publishing flow
- Add wallpaper automation
- Expand the admin scaffold into real CRUD flows for temple staff
