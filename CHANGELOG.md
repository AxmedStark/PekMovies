# Changelog

All notable changes to PekMovies will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.1.3] - 2026-12-31
### Added
- **Movies From TMDB:** The app can search for movies and read their details, and it knows if TMDB has a scene during or after the credits. No sign means "not known", never "no". There is no screen for it yet.

## [0.1.2] - 2026-12-31
### Added
- **Blind Pick Rules:** The app knows which movies of your list can win tonight: by length, by genre and by your earlier answers. "Later" brings a movie back after 7 days. When nothing is left, it knows why. There is no screen for it yet.

## [0.1.1] - 2026-12-31
### Added
- **My List:** The app can save the movies you want to see on the phone, without an account. There is no screen for it yet.

## [0.1.0] - 2026-12-31
### Added
- **First App:** PekMovies can be built and opened. It shows its name and has the duck with a "PekMovies" sign as its icon, but no movies yet.
- **Shared Code:** The build, the design and the test tools come from `pek-platform`, the same as in the other Pek apps.
- **Checks:** Every pull request is checked on GitHub: code format, detekt, lint, all tests with their coverage, the debug and the release build. Dependabot suggests updates once a week.
