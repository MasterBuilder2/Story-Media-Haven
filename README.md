# Story Media Haven

Story Media Haven is a desktop platform for rating and reviewing books and movies that tell a complete story. Readers search the catalog, filter by type, rate titles from 0 to 5 stars, write reviews and save favorites. Publishers submit new titles for review, and administrators approve or reject submissions, add and remove media, and moderate reviews.

Team (Versatile Software Solutions): Ahmad Abu Eid, Pawel Sarwinski. ECE 35400, Fall 2026.

## Tech stack

- Java JDK 25 or higher
- JavaFX SDK (any recent version) for the user interface
- JUnit 5 for automated tests
- IntelliJ IDEA (no build tool; the project runs from the IDE)

## Install

1. Install a Java JDK, version 25 or higher.
2. Download the JavaFX SDK for your operating system from https://openjfx.io and extract it.
3. Clone the repository:
   ```
   git clone https://github.com/MasterBuilder2/Story-Media-Haven
   ```
4. Open the `Story-Media-Haven` folder in IntelliJ IDEA.
5. Mark the folders (right-click → **Mark Directory as**):
   - `v0.1/src` → **Sources Root**
   - `v0.1/test` → **Test Sources Root**
   - `v0.1/resources` → **Resources Root** (needed for the app logo)
6. Add JavaFX: **File → Project Structure → Libraries → + → Java**, then select the `lib` folder inside the extracted JavaFX SDK.
7. Add JUnit 5: open any test class and choose **Add 'JUnit5' to classpath** when IntelliJ offers it.

## How to run

1. Open `v0.1/src/Main.java`.
2. Click the green ▶ next to `main` and choose **Run 'Main.main()'**.

The login screen opens. Log in with one of the demo accounts below, or click **"Don't have an account? Create one"** to sign up.

If you see "JavaFX runtime components are missing", go to **Run → Edit Configurations → Main → Modify options → Add VM options** and paste (with your own path):
```
--module-path /path/to/javafx-sdk/lib --add-modules javafx.controls
```

### Demo accounts

These are created when the app starts. They use fake data, and all passwords are `password123`.

| Username | Role | Opens |
|---|---|---|
| `reader` | Reader | Search, ratings, reviews, favorites |
| `publisher` | Verified publisher | Submit a title |
| `newpublisher` | Unverified publisher | Shows the "couldn't verify your publisher account" error |
| `admin` | Administrator | Pending requests, catalog, review moderation, add media |

The sample catalog contains *Siddhartha*, *Siddhartha (Modern Edition)* and *Marvel's The Avengers*.

## How to run the tests

Right-click the `v0.1/test` folder → **Run 'All Tests'**.

| Test class | Covers |
|---|---|
| `AuthenticationTest` | FR 3.1.5, 3.1.6: sign-up, sign-up validation, login, publisher verification, admin accounts |
| `MetadataValidatorTest` | FR 3.1.9: submission field rules |
| `SubmissionPortalTest` | FR 3.1.9: verification, invalid metadata, duplicate titles, valid submissions |
| `AdminPanelTest` | FR 3.1.7, 3.1.8, 3.1.12: review queue, approve/reject, add/remove media, remove reviews |
| `MediaTest`, `ReviewTest`, `SearchTest`, `UserTest` | FR 3.1.1–3.1.4, 3.1.10–3.1.12: search, ratings, reviews, favorites |
| `NFRTest` | NFR 3.2.1 performance, 3.2.5 reliability, 3.2.6 scalability |

## Requirements and versions

| Requirement | Feature | Main classes | Version |
|---|---|---|---|
| FR 3.1.1 Title Search | Search the catalog by title | `Search`, `TitleSearch` | v0.1 (console), v0.2 (UI) |
| FR 3.1.2 Media Rating System | Rate a title 0–5 stars; average updates | `Media`, `Review`, `User`, `TitleSearch` | v0.3 |
| FR 3.1.3 Written Reviews | Add a written review to a rating | `Review`, `User`, `TitleSearch` | v0.3 |
| FR 3.1.4 Saving Favorites | Bookmark titles and view favorites | `User`, `TitleSearch` | v0.2 |
| FR 3.1.5 User Account Creation | Sign up as a reader or publisher with validation | `AuthenticationSystem`, `SignUpPanel` | v0.1 (console), v0.3 (UI) |
| FR 3.1.6 User Login | Log in and open the screen for your role | `AuthenticationSystem`, `LoginPanel`, `AccountSession`, `Main` | v0.1 (console), v0.2 (UI), v1.0 (routing) |
| FR 3.1.7 Administrative Media Addition | Approve pending requests or add media directly | `AdminPanel`, `AdminView` | v0.3 |
| FR 3.1.8 Administrative Media Removal | Delete a title from the catalog | `AdminPanel`, `Search`, `AdminView` | v0.3 |
| FR 3.1.9 Stakeholder Requests | Publishers submit titles to the review queue | `SubmissionPortal`, `MetadataValidator`, `SubmitMediaPanel` | v0.3 |
| FR 3.1.10 Review Display | Show a title's reviews and average rating | `Media`, `TitleSearch` | v0.2 |
| FR 3.1.11 Type Filtering | Filter search results by Book or Movie | `TitleSearch` | v0.2 |
| FR 3.1.12 Review Management and Moderation | Users edit/delete their reviews; admins remove any review | `TitleSearch`, `AdminPanel`, `AdminView` | v0.2, v0.3 |

## Version plan

| Version | Contents |
|---|---|
| v0.1 | Core domain classes, console title search, console sign-up and login |
| v0.2 | JavaFX login and search screens, filtering, favorites, review display, first tests |
| v0.3 | Publisher submissions, admin screen, sign-up screen, ratings and written reviews, tests for every FR |
| v1.0 | All screens connected through `Main`, NFR tests, documentation |

Plan changes:
- We switched from Swing to JavaFX during v0.2.
- Connecting all screens into one app moved from v0.3 to v1.0.
- The source folder keeps the name `v0.1` for all versions.

## Documents

- `docs/SRS.pdf`: requirements
- `docs/ui/`: lo-fi and hi-fi designs
- `docs/ai-prompt-log.md`: AI prompt log
- `docs/Phase3_2_Report.pdf`: Phase 3.2 report
- `docs/AllTests.png`, `docs/NFRtests.png`: test results
