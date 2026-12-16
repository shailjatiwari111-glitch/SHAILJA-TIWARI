# ⚖️ Ms. Attorney — Social Gaming Hub & 100% Free Legal Learning

**Ms. Attorney** is a gamified, privacy-first mobile casual learning application built for law students, advocates, and judicial aspirants. It combines Duolingo-style winding skill trees, interactive daily mystery cards, and routine habit tracking with a full-fledged **Social Gaming Hub** — entirely **100% Free to Play** with zero paywalls, zero real-money wagering, zero paid chance-based mechanics, and rigorous privacy protections.

---

## 🛡️ Trust, Privacy & Free-to-Play Commitment

### 1. 100% Free of Cost (Zero Hidden Fees)
- **No Paywalls or Subscriptions:** All units, criminal law master packs (BNS 2024), judicial prelims mock exams, and drafting kits are unlocked and permanently free for all players.
- **No Real-Money Wagering or Cash Prizes:** Points (XP) and Gems (💎 Lingots) are purely educational progression markers. They cannot be purchased, deposited, or cashed out.
- **Fair Hearts Economy:** Hearts (❤️ 5/5) regenerate naturally or can be refilled for free by practicing missed questions in the Mistake Book or using earned study gems.
- **Disclosed Sustainable Funding:** An optional, user-initiated Rewarded Video Ad is available strictly at the player's choice to earn bonus daily study gems. No forced pop-ups interrupt quizzes.

### 2. Privacy by Design & Data Minimization
- **Local-Only Storage:** Quiz history, habit streaks, mistake catalogs, and gamer identities reside in device-local memory (`StateFlow`).
- **No Telemetry or Profiling:** No third-party data tracking, location harvesting, contact scraping, or device fingerprinting.
- **Zero Password Policy:** Social media integrations (LinkedIn, Instagram, Facebook, X) never ask for or store passwords; sharing uses verified app intents with prior user review.
- **Right to Erasure (Account Deletion):** Integrated **"Reset & Delete My Account Data"** feature allows users to permanently wipe all local stats and records in accordance with GDPR and the Indian DPDP Act 2023.

### 3. Safety, Fair Play & Age Protections
- **Intended Audience:** Designed for legal scholars, university students, and adults (13+ / 18+). Under-13 accounts have public discovery disabled by default (aligning with US COPPA and Section 9 of the India DPDP Act 2023).
- **Fair Play Standards:** Anti-cheating guidelines prohibit bots, automated scripts, and answer-key exploits.
- **In-App Moderation:** Instant **"Report User"** (Harassment, Inappropriate profile, Spam, Cheating) and **"Block User"** controls.
- **Grievance Redressal Support:** Clear in-app access to support and statutory Grievance Officer details.

---

## ✨ Key Features

### 1. 📚 Three 100%-Free Learning Tracks
- **Know Your Law (For Everyone):** Plain-language legal words, everyday documents ("Doc peek"), and practical rights explained clearly without jargon.
- **Ms. Attorney's Docket (For Everyone):** Monthly "Law in the News" editions summarizing real Indian legal developments with official source links.
- **Chambers (Professional Track):** Role-gated Constitutional, Criminal (BNS/BNSS/BSA), Contract, and Cyber Law study briefs with statutory provisions, case notes, and verified dates — 100% free with no paywalls.

### 2. 🎯 5-Minute Drills & Spot the Risk
- Daily 5-minute multiple-choice drills across 9 legal categories with instant explanations and statutory citations.
- **Spot the Risk:** Interactive contract-clause drills where learners tap the risky clause segment, select the safer rewrite, and review a concise rationale.

### 3. 💡 Mistake Book & Guided Lesson Briefs
- Interactive **Lesson Brief Sheet** before quizzes with key takeaways, everyday examples, leading cases, common traps, and HTTPS-verified official links (`indiacode.nic.in`, `sci.gov.in`, `egazette.gov.in`, `prsindia.org`).
- **Mistake Book:** Automatically saves missed questions with statutory explanations for focused spaced-repetition review.

### 4. 🛟 Help & Safety (Offline Directory) & Bilingual Toggle
- **Help & Safety:** Bundled, zero-network directory of verified Indian emergency, crime, legal-aid, consumer, mental-health, and senior-citizen helplines (112, 1930, 181, 14490, 1098, 1933, 14446, 15100, 1915, 14416, 14567). Opens the system dialer via `ACTION_DIAL` without auto-calling or requesting call permissions, never logs opened helplines, and links directly to `docs/helplines-verification.md`.
- **English ↔ Hindi Quick Switcher:** One-tap top-bar and settings toggle switching interface copy between English (`EN`) and Hindi (`हि`).

---

## 🧭 Jurisdiction & Compliance Analysis

| Jurisdiction / Policy | Assessment & Measures Implemented |
|---|---|
| **India — DPDP Act, 2023 & Consumer Protection Rules** | Data minimization; zero cloud profiling; Right to Erasure implemented; Grievance Officer details disclosed; 100% free with no gambling, wagering, or prize pools. |
| **Google Play Real-Money Gaming & Gambling Policies** | All cash prizes, wagering, and paid loot boxes removed; virtual study gems have no monetary value; camera permission and UPI payment queries completely stripped from manifest. |
| **United States — COPPA & State Privacy Laws** | Intended audience 13+; zero targeted advertising or tracking of minors; parental consent disclosure in Trust Center. |
| **European Union — GDPR** | Transparent, plain-language privacy notice; local data processing; one-tap right to erasure / data deletion. |

*Disclaimer: Ms. Attorney is an educational gamified study companion and does not constitute formal legal counsel. Market-specific deployments should be reviewed by qualified local counsel.*

---

## 🛠️ Tech Stack & Building

- **Language:** Kotlin (100%)
- **UI Framework:** Jetpack Compose (Material Design 3)
- **Architecture:** Clean MVVM + Repository Pattern
- **State Management:** Kotlin Coroutines & `StateFlow`
- **Build System:** Gradle (Kotlin DSL)
- **Minimum SDK:** Android 7.0 (API Level 24)
- **Target SDK:** Android 15 (API Level 36)

To build the APK:
```bash
./gradlew :app:assembleDebug
```
The compiled debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk` (or via AI Studio's Settings menu under APK/AAB export).
