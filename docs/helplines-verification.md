# Helplines Verification Log — Ms. Attorney

Last verified: **2026-12-13**

This document tracks every offline Indian emergency, crime, legal-aid, consumer, and support helpline bundled in `app/src/main/java/com/example/data/datasource/HelpSeed.kt`.

## Bundled Directory

| ID | Category | Helpline | Number | Alt Number | Hours | Official Site | Primary Source | Verified Date |
|---|---|---|---|---|---|---|---|---|
| `h_112` | Emergency | Emergency Response (ERSS) | `112` | — | 24x7 | `https://112.gov.in` | `https://www.mha.gov.in/emergency-response-support-system-erss` | 2026-12-13 |
| `h_1930` | Cyber crime | National Cyber Crime Helpline | `1930` | — | 24x7 | `https://cybercrime.gov.in` | `https://pib.gov.in/Pressreleaseshare.aspx?PRID=1814120` | 2026-12-13 |
| `h_181` | Women | Women Helpline | `181` | — | 24x7 | `https://www.myscheme.gov.in/schemes/whl-181` | `https://www.myscheme.gov.in/schemes/whl-181` | 2026-12-13 |
| `h_14490` | Women | NCW Women Helpline | `14490` | `7827170170` | 24x7 | `https://www.ncw.gov.in/ncw-cells/ncw-women-helpline/` | `https://pib.gov.in/FactsheetDetails.aspx?Id=150678` | 2026-12-13 |
| `h_1098` | Children | CHILDLINE | `1098` | — | 24x7 | `https://www.childlineindia.org` | `https://childlineindia.org/a/about/childline-india` | 2026-12-13 |
| `h_1933` | Narcotics | MANAS (Narcotics Control Bureau) | `1933` | — | 24x7 | `https://ncbmanas.gov.in` | `https://www.pib.gov.in/PressReleseDetailm.aspx?PRID=2153181` | 2026-12-13 |
| `h_14446` | Narcotics | National De-addiction Helpline | `14446` | — | See official site | `https://socialjustice.gov.in/schemes/42` | `https://pib.gov.in/PressReleasePage.aspx?PRID=2085142` | 2026-12-13 |
| `h_15100` | Legal aid | NALSA Legal Aid Helpline | `15100` | — | See official site | `https://nalsa.gov.in` | `https://nalsa.gov.in/?p=10080` | 2026-12-13 |
| `h_1915` | Consumer | National Consumer Helpline | `1915` | `1800-11-4000` | 8 AM-8 PM, except national holidays | `https://consumerhelpline.gov.in` | `https://consumerhelpline.gov.in/public/contact` | 2026-12-13 |
| `h_14416` | Mental health | Tele-MANAS | `14416` | `1800-891-4416` | 24x7 | `https://telemanas.mohfw.gov.in/home` | `https://pib.gov.in/PressReleasePage.aspx?PRID=2022057` | 2026-12-13 |
| `h_14567` | Senior citizens | Elderline | `14567` | — | 8 AM-8 PM | `https://scw.dosje.gov.in/elderline` | `https://www.pib.gov.in/PressReleasePage.aspx?PRID=2314163` | 2026-12-13 |

## Monthly Verification Checklist

1. **Number & Hours Check:** Confirm each primary and alternate number and operating-hours window against its listed `officialUrl` and `sourceUrl`.
2. **Staleness Guard (`> 120 days`):** The app UI highlights any helpline whose `verifiedDate` is more than 120 days old with an amber caution badge prompting users to check the official site. Update `verifiedDate` in `HelpSeed.kt` and this log only after re-verifying all numbers.
3. **Allowlist & Link Check:** Verify every `officialUrl` and `sourceUrl` uses `https://` and resolves cleanly within `UrlSecurityValidator.HELPLINE_SITE_BASE_DOMAINS`.
4. **Dialer Safety Check:** Confirm all call actions use `Intent.ACTION_DIAL` (`tel:<number>`) only, with no `ACTION_CALL` usage and no `CALL_PHONE` permission in `AndroidManifest.xml`.
5. **User Escalations:** Triage any reports received via **"Report a wrong number"** (`BuildConfig.CUSTOMER_CARE_EMAIL`) immediately.
