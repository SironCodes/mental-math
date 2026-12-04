# Publishing MathEveryDay on Google Play

## Files

| What | File |
|---|---|
| App bundle to upload | `app/build/outputs/bundle/release/app-release.aab` |
| App icon (512×512) | `store/icon-512.png` |
| Feature graphic (1024×500) | `store/feature-graphic.png` |
| Phone screenshots (1080×1920) | `store/screenshots/1-practice.png` … `4-finished.png` |
| Privacy policy | Hosted at https://sironcodes.github.io/matheveryday-privacy/ (source: `store/privacy-policy.html`, repo SironCodes/matheveryday-privacy) |
| Upload key (back up both files somewhere safe, not in the cloud folder you share) | `release-keys/upload.jks`, `release-keys/keystore.properties` |

Package ID: `com.sironzhao.mentalmath` · versionCode 1 · versionName 1.0 · targetSdk 36

## 1. Privacy policy (done)
It's live at **https://sironcodes.github.io/matheveryday-privacy/**. To change it, edit `index.html` in the SironCodes/matheveryday-privacy repo; GitHub Pages republishes automatically.

## 2. Create the app (Play Console → Create app)
- App name: **MathEveryDay**
- Default language: English (United States)
- App or game: **App** · Free or paid: **Free**
- Accept the declarations (Developer Program Policies and US export laws). You have to tick these yourself.

## 3. App content (Policy → App content)
| Section | Answer |
|---|---|
| Privacy policy | https://sironcodes.github.io/matheveryday-privacy/ |
| App access | All functionality is available without special access |
| Ads | No, my app does not contain ads |
| Content rating | Category: Reference, News, or Educational. Answer **No** to every question (violence, sexual content, language, controlled substances, gambling, user interaction/sharing, location sharing, digital purchases). Expect an Everyone / PEGI 3 rating. |
| Target audience | **13+** keeps review simple. If you include ages under 13, Google's Families policy applies. The app already meets it (no ads, no data collected), but review takes longer. |
| Data safety | Does your app collect or share any of the required user data types? **No**. (All data stays on the device and nothing is transmitted. Under Play's definitions, that's not "collected".) |
| Government apps / Financial features / Health | No / None / No |

## 4. Store listing (Grow → Store presence → Main store listing)
**App name** (30 max): `MathEveryDay`

**Short description** (80 max):
```
Proven mental math tricks with daily drills, streaks and a stopwatch.
```

**Full description:**
```
Get fast at mental math, a few minutes a day.

MathEveryDay teaches the techniques that strong mental calculators actually use, then drills them with endless fresh problems.

FOUR TIERS, FROM BASICS TO EXPERT
• Foundations: making tens, counting up, ×5 and ×10, halving, divisibility rules, 10%/25%/50%
• Intermediate: round and compensate, complements to 1000, ×9, ×11 and ×25, percent change, splitting in a ratio
• Advanced: near-100 multiplication, squares ending in 5, difference of squares, reverse percents, discounts plus tax, work and speed problems
• Expert: 2-digit × 2-digit criss-cross, casting out nines, compound growth, the Rule of 72, average speed, chained rates

COVERS EVERYTHING
Addition, subtraction, multiplication, division, percents, ratios and rates.

PRACTICE FIRST
• Multiple-choice answers with close distractors, so estimating and checking the last digit pay off
• Every question type gets new numbers each set, so you never run out of practice
• A wrong answer names the method to use. Each method has a rule, why it works, and a worked example.
• A stopwatch times every set and keeps your best time per tier

BUILD THE HABIT
• Daily streak: finish one set a day
• Streak freezes: earn one for every 3 streak days, used automatically if you miss a day
• Daily reminder at the time you choose, and only on days you haven't practiced yet

PRIVATE BY DESIGN
No account, no ads, no tracking, no internet access. Your progress stays on your phone.

Great for students, test prep (SAT, GRE, GMAT), consulting and trading interviews, or just doing the math in your head at the store.
```

- **App category:** Education
- **Contact email:** your support email (it's shown publicly)
- **Graphics:** upload the icon, the feature graphic and the 4 screenshots listed above

## 5. Closed test (required for personal accounts created after Nov 13, 2023)
1. Go to Test and release → Testing → **Closed testing** → Create track. Upload `app-release.aab` and accept **Play App Signing** when asked.
2. Release notes: `First release.`
3. Testers: add an email list with **at least 12** people, then share the opt-in link with them.
4. Testers must stay opted in for **14 days in a row**. Ask them to open the app a few times, because Google looks at engagement.
5. After the 14 days, go to Dashboard → **Apply for production** and answer the short questionnaire about your test.

## 6. Production
Once production access is granted, go to Production → Create new release, promote or upload the same AAB, and send it for review. Reviews usually take a few days.

## Shipping an update later
1. In `app/build.gradle`, increase `versionCode` by 1 and update `versionName`.
2. Rebuild:
   ```
   JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home ./gradlew bundleRelease
   ```
3. Upload the new `app-release.aab` to a new release.
