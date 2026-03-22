<div align="center">

# StoryLoomTV

**Your voice. Their story.**

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Compose TV](https://img.shields.io/badge/Compose%20TV-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Gemini AI](https://img.shields.io/badge/Gemini%20AI-8E75B2?style=for-the-badge&logo=google&logoColor=white)
![Android TV](https://img.shields.io/badge/Android%20TV-3DDC84?style=for-the-badge&logo=android&logoColor=white)

</div>

---

## What Is This?

An AI-powered voice-driven interactive story experience
built for Android TV. Pick Horror or Mystery, name your
hero, then literally speak to the characters — Gemini AI
reads your response and shapes the next chapter around
what you actually said.

Not a game. Not a show. Something in between.

---

## How It Works
```
Choose genre → Name your hero
        ↓
Gemini generates Chapter 1
        ↓
TTS narrates the story aloud
        ↓
NPC character asks you something
        ↓
You speak your response
        ↓
Gemini reads what you said
and writes the next chapter around it
        ↓
Repeat until The End
```

Your silence = fear.
Your bravery = harder story.
Every playthrough is completely different.

---

## Screenshots

![Home Screen](readme_assets/home.png)

![Genre Selection](readme_assets/genre.png)

![Story Forging](readme_assets/forging.png)

![Game Screen](readme_assets/game.png)

![Story End](readme_assets/story_end.png)

---

## Tech Stack

| | |
|---|---|
| UI | Jetpack Compose for TV — zero XML |
| Architecture | MVVM + Clean Architecture + Hilt |
| AI | Gemini 1.5 Flash — structured JSON output |
| Voice Input | Android SpeechRecognizer — free on-device |
| Voice Output | Android TTS — narrator + character voices |
| Database | Room DB — story and chapter persistence |
| Audio | MediaPlayer — mood-matched ambient sounds |

---

## Setup
```bash
git clone https://github.com/yourusername/storyloomtv.git
```

Add your Gemini API key to `local.properties`:
```
GEMINI_API_KEY=your_key_here
```

Get a free key at
[aistudio.google.com](https://aistudio.google.com/app/apikey)
— 1500 requests/day, no credit card needed.

Run on an Android TV emulator:
```
Android Studio
→ Tools → Device Manager
→ Create Virtual Device
→ Category: TV → Android TV 1080p
→ API 33 → Run
```

---

## Download

**[⬇️ Download Latest APK](https://github.com/yourusername/storyloomtv/releases/latest)**

Requires Android 8.0+ — Android TV only

---

<div align="center">

Built by Samarth · Powered by Google Gemini AI

⭐ Star this repo if you found it useful

</div>
