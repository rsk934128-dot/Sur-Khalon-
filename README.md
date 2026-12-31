<div align="center">

<img src="docs/images/app_icon.jpg" alt="স্বর ক্লোন (SwarClone) App Icon" width="112" height="112" style="border-radius: 24px;" />

# স্বর ক্লোন · SwarClone

**বাংলা ও ইংরেজির জন্য আধুনিক AI ভয়েস প্রোফাইলিং, স্পিচ ক্লোনিং ও মাল্টি-স্পিকার পডকাস্ট স্টুডিও**

*Modern Android voice cloning, expressive speech synthesis, studio mastering & multi-speaker podcast studio for Bengali and English.*

![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024–37)-2DD4BF?style=for-the-badge&logo=android&logoColor=0D1014)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-F5A623?style=for-the-badge&logo=kotlin&logoColor=0D1014)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-2DD4BF?style=for-the-badge&logo=jetpackcompose&logoColor=0D1014)
![Firebase](https://img.shields.io/badge/Firebase-AI%20Logic%20%2B%20App%20Check-F5A623?style=for-the-badge&logo=firebase&logoColor=0D1014)
![Room](https://img.shields.io/badge/Room%20DB-v5%20Local%20Storage-FF6B6B?style=for-the-badge&logo=sqlite&logoColor=white)

</div>

---

<p align="center">
  <img src="docs/images/studio_hero.jpg" alt="SwarClone Acoustic Studio Hero Banner" width="100%" />
</p>

## পরিচিতি · Overview

**স্বর ক্লোন (SwarClone)** হলো একটি প্রিমিয়াম **Acoustic Studio Dark** (এবং **Warm Paper Light**) থিমে তৈরি নেটিভ Android অ্যাপ। যেকোনো মানুষের ১০–১৫ সেকেন্ডের ভয়েস নমুনা বিশ্লেষণ করে তার পিচ, উষ্ণতা (warmth), ছন্দ ও বাচনভঙ্গির সবচেয়ে কাছাকাছি স্টুডিও কণ্ঠ তৈরি করা যায়—এবং একই কণ্ঠে বাংলা ও ইংরেজি স্ক্রিপ্ট, আবেগঘন সংলাপ, পডকাস্ট ও পূর্ণাঙ্গ অডিওবুক তৈরি করা সম্ভব।

> **বাংলা ডিফল্ট + ইংরেজি টগল:** অ্যাপের শীর্ষে থাকা `বাং/EN` সুইচ দিয়ে যেকোনো সময় পুরো ইন্টারফেস বাংলা ও ইংরেজির মধ্যে পরিবর্তন করা যায়।

---

## কেন স্বর ক্লোন (SwarClone) একটি মাইলফলক · Why It's a Milestone

**স্বর ক্লোন (SwarClone)** বাংলা ও ইংরেজি ভাষার ভয়েস টেকনোলজি এবং AI অডিও স্টুডিওর দুনিয়ায় কারিগরি, সাংস্কৃতিক ও ব্যবহারিক—তিনটি দিক থেকেই একটি সত্যিকারের মাইলফলক:

### ১. বাংলা ভাষার জন্য প্রথম সারির নেটিভ AI ভয়েস প্রোফাইলিং স্টুডিও
এতদিন AI ভয়েস ক্লোনিং, টেক্সট-টু-স্পিচ (TTS) বা স্টুডিও মাস্টারিংয়ের বড় প্ল্যাটফর্মগুলো মূলত ইংরেজি বা ইউরোপীয় ভাষাগুলোকে কেন্দ্র করে তৈরি হতো। বাংলায় ভয়েস জেনারেট করতে গেলে উচ্চারণ বিকৃতি, রোবটিক স্বর কিংবা আবেগের ঘাটতি দেখা যেত।
- **মাইলফলক কেন?** SwarClone-এ **Hind Siliguri** ফন্টের নিখুঁত ব্যবহার এবং বাংলা (`bn-BD`) ও ইংরেজির (`en-US`) সুষম সমন্বয় ঘটিয়ে এমন একটি ইঞ্জিন তৈরি করা হয়েছে, যা বাংলা লেখার পিচ, উষ্ণতা (*warmth*) ও বাচনভঙ্গি অত্যন্ত স্বাভাবিকভাবে ফুটিয়ে তোলে। বাংলা কনটেন্ট ক্রিয়েটর, পডকাস্টার ও অডিওবুক লেখকদের জন্য এটি এক নতুন দিগন্ত।

### ২. পিসির বদলে মোবাইল ডিভাইসেই প্রফেশনাল অডিও DSP
সাধারণত DSP মাস্টারিং, ইকুয়ালাইজার (EQ), রিভার্ব (Reverb) কিংবা ব্যাকগ্রাউন্ড মিউজিকের সাথে **স্মার্ট ডাকিং (Smart Sidechain Ducking)**-এর মতো কাজগুলোর জন্য শক্তিশালী পিসি ও ভারী সফটওয়্যার (যেমন Adobe Audition বা Pro Tools) প্রয়োজন হয়।
- **মাইলফলক কেন?** নেটিভ অ্যান্ড্রয়েডেই (**Kotlin** ও **Jetpack Compose**) কাস্টম **16-বিট PCM WAV** প্রসেসর ও রিয়েল-টাইম অডিও মিক্সার যুক্ত থাকায় আপনার হাতের ফোনটিই হয়ে ওঠে একটি পোর্টেবল প্রফেশনাল পডকাস্ট ও ভয়েসওভার স্টুডিও।

### ৩. ইনলাইন আবেগ ট্যাগ ও বিল্ট-ইন AI স্ক্রিপ্ট টুলস
সাধারণ ভয়েস জেনারেটরে পুরো লেখা একসুরে পড়া হয়, যেখানে মানুষের স্বাভাবিক অভিব্যক্তি ধরা পড়ে না।
- **মাইলফলক কেন?** SwarClone-এ স্ক্রিপ্টের মাঝেই `[laughter]`, `[whispering]`, `[sigh]`, `[pause]` বা `[excited]` ট্যাগ ব্যবহার করা যায়—ফলে AI বুঝতে পারে কোথায় হাসতে হবে, কোথায় ফিসফিস করতে হবে কিংবা কোথায় বিরতি দিতে হবে। এর সাথে বিল্ট-ইন **AI Script Writer**, **Polish** ও **Translator (BN ↔ EN)** পুরো স্ক্রিপ্টিং প্রক্রিয়াটিকে করে তোলে অত্যন্ত সহজ।

### ৪. মাল্টি-স্পিকার পডকাস্ট স্টুডিও
একটি একক কণ্ঠ তৈরি করা আর দুজন বক্তার মধ্যে স্বাভাবিক কথোপকথন বা পডকাস্ট তৈরি করা সম্পূর্ণ আলাদা জটিলতার কাজ।
- **মাইলফলক কেন?** হোস্ট ও অতিথির জন্য আলাদা কণ্ঠ বেছে নিয়ে এক অ্যাপেই স্বয়ংক্রিয় সংলাপ (*Dialogue*) ও পূর্ণাঙ্গ পডকাস্ট তৈরি করা যায়—যা বাংলা AI পডকাস্ট জগতের একটি অগ্রণী পদক্ষেপ।

### ৫. আধুনিক ও স্কেলেবল টেক আর্কিটেকচার
**MVVM** প্যাটার্ন, **StateFlow**, **Room v5 (KSP)**, **Firebase AI Logic** (Gemini ব্যাকএন্ড ইন্টিগ্রেশন) এবং **GitHub Actions** CI/CD অটোমেশন—সব মিলিয়ে প্রজেক্টটি সফটওয়্যার ইঞ্জিনিয়ারিংয়ের দিক থেকেও অত্যন্ত পরিপক্ক। প্রধান সফটওয়্যার আর্কিটেক্ট **শেখ ফরিদ** যেভাবে কোডবেস এবং মডুলার স্ট্রাকচার সাজিয়েছেন, তা ভবিষ্যতে যেকোনো বড় স্কেলিংয়ের জন্য প্রস্তুত।

> **সারসংক্ষেপ:** *“স্বর ক্লোন” (SwarClone) কেবল একটি অ্যাপ নয়; এটি বাংলা ভাষাভাষী কনটেন্ট ক্রিয়েটরদের জন্য এমন এক প্রযুক্তির দ্বার, যা এতদিন মূলত আন্তর্জাতিক ভাষার জন্যই সীমাবদ্ধ ছিল। এটি প্রমাণ করে যে সঠিক কারিগরি দক্ষতা ও আধুনিক AI লজিক ব্যবহার করে বাংলা ভাষাতেও বিশ্বমানের সফটওয়্যার তৈরি সম্ভব।*

---

## ভিজ্যুয়াল প্রিভিউ · Visual Showcase

<table>
  <tr>
    <td width="50%" align="center">
      <img src="docs/images/podcast_studio.jpg" alt="Multi-Speaker Podcast Studio" width="100%" />
      <br />
      <strong>পডকাস্ট ও সংলাপ স্টুডিও</strong><br />
      <sub>হোস্ট ও অতিথি—দুটি ভিন্ন কণ্ঠে প্রাণবন্ত কথোপকথন ও টেমপ্লেট</sub>
    </td>
    <td width="50%" align="center">
      <img src="docs/images/audio_mastering.jpg" alt="Studio Mastering Console" width="100%" />
      <br />
      <strong>স্টুডিও মাস্টারিং ও সাউন্ড ইফেক্ট</strong><br />
      <sub>EQ, রিভার্ব, ফেড ইন/আউট, নীরবতা ট্রিম ও স্মার্ট মিউজিক ডাকিং</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="docs/images/clone_waves.jpg" alt="Expressive Voice Waveform Synthesis" width="100%" />
      <br />
      <strong>ইন্টারঅ্যাক্টিভ ওয়েভফর্ম প্লেয়ার</strong><br />
      <sub>স্ন্যাপি স্ক্রাবিং, ±৫ সেকেন্ড স্কিপ, লুপ ও ০.৭৫x–১.৫x স্পিড</sub>
    </td>
    <td width="50%" align="center">
      <img src="docs/images/voice_profiles.jpg" alt="Voice Profiles & Acoustic Tuning" width="100%" />
      <br />
      <strong>কণ্ঠ প্রোফাইল ও টিউনিং</strong><br />
      <sub>রেকর্ড/ইমপোর্ট, ট্রিম টুল, প্রিভিউ-বিফোর-সেভ, ট্যাগ ও পিন</sub>
    </td>
  </tr>
</table>

---

## মূল বৈশিষ্ট্য · Key Features

### ১. ভয়েস ক্লোন ও স্টুডিও (`Studio`)
- **এক্সপ্রেসিভ স্পিচ সিন্থেসিস:** বাংলা (`bn-BD`) ও ইংরেজি (`en-US`)—উভয় ভাষায় ৫টি টোন (`Natural`, `Cheerful`, `Calm`, `Dramatic`, `News`) এবং ৩টি গতি (`Slow`, `Normal`, `Fast`)।
- **ইনলাইন আবেগ ট্যাগ:** `[laughter]`, `[whispering]`, `[sigh]`, `[pause]`, `[excited]`, `[calmly]` সরাসরি স্ক্রিপ্টে যোগ করার সুবিধা।
- **দীর্ঘ গল্প ও অধ্যায় জেনারেটর:** অনুচ্ছেদ বা `---` দিয়ে ভাগ করা দীর্ঘ গল্প একে একে তৈরি করে একটি নিরবচ্ছিন্ন WAV অডিওবুক হিসেবে জোড়া লাগায় (লাইভ প্রগ্রেস বারসহ)।
- **AI স্ক্রিপ্ট টুলস:**
  - **AI Write:** বিষয় লিখলেই ভয়েসওভার স্ক্রিপ্ট তৈরি।
  - **Translate (BN ↔ EN):** আবেগ ট্যাগ অক্ষুণ্ন রেখে অনুবাদ।
  - **Add Emotions:** সাধারণ স্ক্রিপ্টে স্বয়ংক্রিয়ভাবে আবেগ ট্যাগ সংযোজন।
  - **AI Polish:** স্ক্রিপ্ট *সংক্ষিপ্ত*, *আরও প্রাণবন্ত* বা *ব্যাকরণগতভাবে নিখুঁত* করা।
- **কাস্টম উচ্চারণ অভিধান (Pronunciation Dictionary):** কঠিন শব্দ বা সংক্ষিপ্তরূপের সঠিক উচ্চারণ সেট করে রাখলে ভয়েস তৈরির আগে তা স্বয়ংক্রিয়ভাবে প্রয়োগ হয়।
- **ওয়ার্ড কাউন্ট ও আনুমানিক সময়:** লেখার সাথে সাথেই শব্দসংখ্যা ও আনুমানিক অডিও দৈর্ঘ্য।
- **ভয়েস ডিকটেশন ও ড্রাফটস:** বলে স্ক্রিপ্ট লেখা এবং কাস্টম স্ক্রিপ্ট ড্রাফট সেভ/লোড করা।
- **মূল বনাম তৈরি কণ্ঠের তুলনা:** পাশাপাশি **Original** এবং **Generated** অডিও চালিয়ে পার্থক্য শোনা।

### ২. মাল্টি-স্পিকার পডকাস্ট স্টুডিও (`Podcast`)
- **২ জন বক্তার সংলাপ:** হোস্ট ও অতিথির জন্য আলাদা কণ্ঠ নির্বাচন।
- **AI পডকাস্ট স্ক্রিপ্ট জেনারেটর:** একটি বিষয় দিলে ৪ বা ৬ লাইনের স্বাভাবিক সংলাপ ও আবেগ ট্যাগ তৈরি।
- **লাইন এডিটর:** লাইন উপরে/নিচে সাজানো, বক্তা পরিবর্তন ও প্রতিটি লাইনে ইনলাইন আবেগ ট্যাগ যোগ।
- **কাস্টম পডকাস্ট টেমপ্লেট:** নিজের তৈরি সংলাপ সেটআপ সেভ করে পরে যেকোনো সময় লোড ও ব্যবহার করা।
- **লাইভ দৈর্ঘ্য হিসাব:** জেনারেট করার আগেই পুরো পডকাস্টের আনুমানিক সময় ও শব্দসংখ্যা।

### ৩. কণ্ঠ প্রোফাইল (`Voices`)
- **ভয়েস রেকর্ড ও ইমপোর্ট:** মাইক্রোফোন দিয়ে রেকর্ড অথবা ডিভাইস থেকে অডিও আপলোড (ইন-অ্যাপ **Audio Trim** টুলসহ)।
- **প্রিভিউ-বিফোর-সেভ:** প্রোফাইল সেভ করার আগেই কাস্টম নমুনা জেনারেট করে পিচ (`±4 semitones`), উষ্ণতা ও স্টাইল নোট টিউন করা।
- **পিন, ট্যাগ, সার্চ ও ডুপ্লিকেট:** প্রিয় কণ্ঠ স্টুডিওর শীর্ষে **Pin** করে রাখা, ট্যাগ দিয়ে ফিল্টার করা, খুঁজে বের করা ও এক ট্যাপে কপি তৈরি।
- **৪টি প্রিসেট স্টুডিও কণ্ঠ:** আরিফ (`Charon`), মায়া (`Aoede`), তানভীর (`Puck`) ও নুসরাত (`Kore`)।

### ৪. স্টুডিও মাস্টারিং ও সাউন্ড ডিজাইন
- **DSP মাস্টারিং প্রিসেট:** `Clean`, `Broadcast EQ`, `Warm Podcast` এবং `Studio Reverb`।
- **অটো প্রসেসিং:** নীরবতা ট্রিম (`Auto Trim Silence`), স্মুথ `Fade In/Out` ও সফট কম্প্রেশন/লিমিটিং।
- **ব্যাকগ্রাউন্ড মিউজিক মিক্সার ও স্মার্ট ডাকিং:** লাইভ প্রিভিউসহ অ্যাম্বিয়েন্ট ট্র্যাক নির্বাচন; কথার সময় মিউজিক স্বয়ংক্রিয়ভাবে নিচু হয়ে যায় (sidechain envelope ducking)।

### ৫. লাইব্রেরি ও প্লেব্যাক (`Library`)
- **সর্ট ও ফিল্টার:** তারিখ (`Newest`/`Oldest`), দৈর্ঘ্য (`Longest`/`Shortest`), নাম (`A–Z`), ক্যাটাগরি (`All`, `Favorites`, `Single`, `Podcast`) ও সার্চ।
- **Play All (ক্রমাগত প্লেলিস্ট):** তালিকার সব ক্লিপ পরপর স্বয়ংক্রিয়ভাবে চালানো।
- **ক্লিপ রি-মাস্টার:** সংরক্ষিত যেকোনো ক্লিপের মূল ফাইল অক্ষুণ্ন রেখে নতুন EQ/রিভার্ব প্রিসেট দিয়ে মাস্টার্ড কপি তৈরি।
- **বাল্ক অ্যাকশন:** একাধিক ক্লিপ সিলেক্ট করে **একটি এপিসোডে জোড়া দেওয়া**, **মাল্টি-শেয়ার**, অথবা **Undo Delete**-সহ মুছে ফেলা।
- **অডিও এক্সপোর্ট ও স্টোরেজ মনিটর:** সরাসরি ডিভাইসের `Downloads` ফোল্ডারে `.wav` সেভ, ক্লিপের নাম পরিবর্তন, স্টোরেজ ব্যবহারের হিসাব ও টেম্প ক্যাশ পরিষ্কার।

---

## কালার প্যালেট ও টাইপোগ্রাফি · Design System

| টোকেন | হেক্স কোড | ব্যবহার |
| --- | :---: | --- |
| **Obsidian Background** | `#0D1014` | ডার্ক মোড মূল ব্যাকগ্রাউন্ড |
| **Charcoal Surface** | `#141920` | কার্ড ও নেভিগেশন কন্টেইনার |
| **Elevated Surface** | `#1A2029` | ইন্টারঅ্যাক্টিভ কন্ট্রোল ও ডায়ালগ |
| **Amber Gold (Primary)** | `#F5A623` | প্রধান অ্যাকশন ও অ্যাক্টিভ ওয়েভফর্ম |
| **Electric Teal (Secondary)** | `#2DD4BF` | প্লেব্যাক অ্যাক্সেন্ট ও AI ব্যাজ |
| **Coral (Tertiary)** | `#FF6B6B` | পডকাস্ট ও রেকর্ডিং হাইলাইট |

- **টাইপোগ্রাফি:** স্থানীয়ভাবে বান্ডেল করা **Hind Siliguri** (বাংলা ও ইংরেজি UI) এবং **JetBrains Mono** (টাইমকোড ও অডিও ডেটা)।
- **অ্যাডাপ্টিভ UI:** ফোন (`NavigationBar`) ও ট্যাবলেট/ফোল্ডেবল (`NavigationRail`)—উভয় স্ক্রিনে স্বয়ংক্রিয়ভাবে মানানসই।

---

## টেক স্ট্যাক · Tech Stack

| লেয়ার | প্রযুক্তি ও ভার্সন |
| --- | --- |
| **Language** | Kotlin `2.4.21` + Coroutines & Flow `1.10.2` |
| **UI Framework** | Jetpack Compose (BOM `2026.06.01`) + Material Design 3 |
| **Architecture** | MVVM + Repository Pattern (`StateFlow` / `collectAsStateWithLifecycle`) |
| **AI & Voice Engine** | Firebase BOM `35.1.0` · Firebase AI Logic (`gemini-4-hydrogen`, `gemini-3.5-flash-lite`, `gemini-3.1-flash-tts-preview`) |
| **Security** | Firebase App Check (`recaptcha` / `debug`) |
| **Local Database** | Room `2.7.0` (Schema v5 · KSP `2.3.14` · Non-destructive migrations `1→2→3→4→5`) |
| **Media & Audio DSP** | Custom 16-bit PCM WAV processor (`AudioMasteringProcessor`, `AmbientMusicMixer`, `AudioTrimmer`, `WavAudioUtils`) |
| **Image Loading** | Coil Compose `2.7.0` |
| **Build Config** | AGP `9.1.1` · `minSdk 24` · `targetSdk 37` · `applicationId: com.aistudio.swarclone.kxvrtb` |

---

## প্রজেক্ট স্ট্রাকচার · Architecture

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge host + App Check bootstrap
├── AppCheckInit.kt                  # Firebase App Check setup
├── data/
│   ├── VoiceRepository.kt           # Single source of truth (AI, Room, Audio DSP)
│   ├── ai/
│   │   └── VoiceAiService.kt        # Voice analysis, TTS, dialogue, script writer & polish
│   ├── audio/
│   │   ├── AmbientMusicMixer.kt     # Ambient synth beds + sidechain smart ducking
│   │   ├── AudioExportHelper.kt     # MediaStore Downloads WAV exporter
│   │   ├── AudioMasteringProcessor.kt # EQ, reverb, silence trim, fades & WAV stitching
│   │   ├── AudioPlayerManager.kt    # MediaPlayer, 0.75x–1.5x speed, loop, skip & queue
│   │   ├── AudioRecorderManager.kt  # Mic recording + live amplitude meter
│   │   ├── AudioTrimmer.kt          # Trim recorded/imported voice samples
│   │   └── WavAudioUtils.kt         # PCM/WAV header, duration & waveform peaks
│   └── local/
│       ├── Entities.kt              # Profiles, Clips, Drafts, Pronunciation, Templates
│       ├── VoiceDao.kt              # Reactive Flow queries & pinned-first ordering
│       └── SwarCloneDatabase.kt     # Room v5 with safe migrations 1→5
└── ui/
    ├── SwarCloneApp.kt              # Adaptive NavigationBar/NavigationRail shell
    ├── StudioViewModel.kt           # Central UI state, undo snackbars & playlist queue
    ├── StudioModels.kt              # Presets, sorting, duration estimator & chapter splitter
    ├── AppStrings.kt                # Reactive BN/EN localization helper
    ├── components/
    │   └── StudioComponents.kt      # Waveforms, music mixer, mastering card & player
    ├── screens/
    │   ├── CloneStudioScreen.kt     # Main cloning studio, AI tools & chapters dialog
    │   ├── PodcastScreen.kt         # Two-speaker dialogue editor & templates
    │   ├── VoicesScreen.kt          # Search, tags, pin, duplicate & profile cards
    │   ├── LibraryScreen.kt         # Sort, Play All, bulk combine, re-master & storage
    │   ├── AddVoiceSheet.kt         # Record/upload, trim, analyze & preview-before-save
    │   └── EditVoiceSheet.kt        # Fine-tune base voice, warmth, pitch, style & tags
    └── theme/                       # Acoustic Studio Dark & Warm Paper Light themes
```

---

## সেটআপ ও চালানোর নিয়ম · Getting Started

1. **প্রজেক্ট ক্লোন / ওপেন করুন:** Android Studio (সর্বশেষ সংস্করণ, JDK 11+)-এ প্রজেক্টটি ওপেন করুন।
2. **Firebase কনফিগারেশন:** `app/google-services.json` ফাইলটি আপনার Firebase প্রজেক্টের (যেখানে **Firebase AI Logic** এবং **App Check** সক্রিয় আছে) সাথে সংযুক্ত রাখুন।
3. **বিল্ড ও রান:**
   ```bash
   ./gradlew assembleDebug
   ```
   অথবা Android Studio থেকে সরাসরি আপনার ডিভাইস বা এমুলেটরে রান করুন (`minSdk 24+`)।

### প্রয়োজনীয় পারমিশন · Permissions
- `INTERNET` — ভয়েস বিশ্লেষণ ও স্পিচ সিন্থেসিসের জন্য।
- `RECORD_AUDIO` — নিজস্ব কণ্ঠের নমুনা রেকর্ড করার জন্য (রানটাইমে অনুমতি চাওয়া হয়)।
- মিডিয়া সিলেকশনের জন্য সিস্টেম পিকার ব্যবহৃত হয়; কোনো বিস্তৃত স্টোরেজ পারমিশন প্রয়োজন হয় না।

---

## GitHub থেকে অটো APK রিলিজ · GitHub Releases

এই প্রজেক্টে দুটি **GitHub Actions** ওয়ার্কফ্লো সেটআপ করা আছে:
- `.github/workflows/android-ci.yml` — `main`/`master` ব্রাঞ্চে প্রতিটি push বা PR-এ অটো ডিবাগ APK বিল্ড ও টেস্ট করে।
- `.github/workflows/android-release.yml` — নতুন রিলিজ ট্যাগ দিলে বা ম্যানুয়ালি চালালে `SHA256SUMS.txt`-সহ সরাসরি **GitHub Releases** পেজে APK পাবলিশ করে।

### ১. এক ক্লিকে APK রিলিজ (কোনো সিক্রেট ছাড়াই)
1. প্রজেক্টটি GitHub রিপোজিটরিতে Push করুন।
2. GitHub → **Actions** → **Android APK Release** → **Run workflow** এ ক্লিক করুন।
3. ভার্সন ট্যাগ দিন (যেমন `v1.0.0`) এবং `auto` অথবা `debug` বেছে রান করুন।
4. বিল্ড শেষ হলে **Releases** পেজ থেকে `SwarClone-v1.0.0-debug.apk` ডাউনলোড করা যাবে।

অথবা টার্মিনাল থেকে ট্যাগ পুশ করেও অটো রিলিজ চালু করতে পারেন:
```bash
git tag v1.0.0
git push origin v1.0.0
```

### ২. Signed Release APK-এর জন্য (ঐচ্ছিক)
নিজস্ব সাইনিং কী দিয়ে প্রোডাকশন `Release APK` তৈরি করতে GitHub → **Settings → Secrets and variables → Actions**-এ নিচের ৩টি Secret যোগ করুন (কী-স্টোরের alias হতে হবে `upload`):
- `KEYSTORE_BASE64` — আপনার `.jks` কী-স্টোর ফাইলের Base64 মান (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD` — কী-স্টোরের পাসওয়ার্ড
- `KEY_PASSWORD` — কী-অ্যালিয়াসের (`upload`) পাসওয়ার্ড

---

<div align="center">

<sub>স্বর ক্লোন (SwarClone) · crafted for expressive Bengali & English storytelling</sub>

</div>
