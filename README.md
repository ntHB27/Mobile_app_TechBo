# SportsBooking

A native Android app for finding and booking sports courts (badminton, football, tennis and more).

## Features
- **Players:** search venues by name and sport, find venues near you, pick 30-minute time slots, pay by VietQR bank transfer, cancel with the refund policy, and review the court after playing.
- **Venue owners:** add and edit venues with photos, add courts, confirm payments and send refunds.
- **Admins:** approve new venues and turn users into venue owners.
- Notifications in the app and in the Android system tray.

## Tech stack
- **Android app (`android/`):** Kotlin, Jetpack Compose, Material 3, Navigation Compose, Retrofit, Coil
- **Backend (`backend/`):** Java 21, Spring Boot, MySQL, Firebase Authentication, Cloudinary
- **CI/CD:** GitHub Actions (build, lint and unit tests), Docker image on release

## Run it
1. Start the API: see [backend/README.md](backend/README.md).
2. Start the app: see [android/README.md](android/README.md), which also lists the test accounts to create.

## Team
- **La Thoại Tân:** project setup, CI, login and profile, owner venues and courts, image upload, my bookings, reviews, owner bookings.
- **Nguyễn Trần Hoài Bảo:** database, venue search, nearby venues, booking and VietQR payment, admin, notifications, unit tests.
