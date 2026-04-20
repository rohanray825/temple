# Repo Setup

This repository does not include local Firebase secret/config files that should stay machine-specific.

## Android app

Place your Firebase Android config file here before building:

- `app/google-services.json`

That file should be downloaded from:

- Firebase Console
- `Project settings`
- your Android app entry for `com.srigokuldham.app`

## Admin CMS

Create this local file before running the admin app:

- `admin/.env.local`

Use the values from your Firebase **Web app** config:

- `NEXT_PUBLIC_FIREBASE_API_KEY`
- `NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN`
- `NEXT_PUBLIC_FIREBASE_PROJECT_ID`
- `NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET`
- `NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID`
- `NEXT_PUBLIC_FIREBASE_APP_ID`

An example template already exists at:

- `admin/.env.example`

## Notes

- `google-services.json` is intentionally ignored in Git.
- `admin/.env.local` is intentionally ignored in Git.
- `local.properties` is intentionally ignored in Git.
