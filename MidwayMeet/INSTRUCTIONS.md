# MidwayMeet Android Application

## Project Overview

MidwayMeet is an Android application that helps users find an optimal meeting point based on their real-time GPS locations. The app calculates the exact midway point between two locations using the Haversine formula and real cosines, making it especially useful for people traveling toward each other.

## Core Requirements

1. Real-time GPS tracking functionality
2. Input capability for secondary GPS location
3. Midpoint calculation using Haversine formula
4. Real-time calculation adjustments for moving parties
5. Map overlay for visualization
6. Multi-user support
7. Android 15 compatibility

## Technical Stack

- Language: Kotlin
- Platform: Android
- Minimum SDK: Android 15
- Build System: Gradle

## Architecture

- `app/src/main/java/com/example/midwaymeet/`
  - `MainActivity.kt` - Main entry point
  - `utils/` - Utility classes including location calculations
  - `model/` - Data models for user and meeting sessions
  - `service/` - Background services for socket and location updates

## Coding Standards

1. All code must be written in Kotlin
2. Follow Android Material Design guidelines
3. Implement proper error handling for GPS and network failures
4. Include comprehensive documentation
5. Write unit tests for critical components (especially location calculations)

## Testing Requirements

1. Unit tests for Haversine formula implementation
2. Integration tests for GPS functionality
3. UI tests for main user flows
4. Performance testing for real-time calculations

## Git Workflow

1. Use feature branches for new functionality
2. Include detailed commit messages
3. Require code review before merging
4. Maintain a clean git history

Reference: [DeepSeek Chat](https://chat.deepseek.com/share/fuh6fmii4kkq9ob5hf)
