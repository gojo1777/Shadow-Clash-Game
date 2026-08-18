# Shadow Clash ⚔️

**Shadow Clash** is a fast-paced 3D mobile action fighting game crafted natively for Android with **Kotlin** and **Jetpack Compose**. Inspired by cinematic ninja/samurai fantasy combat, the gameplay revolves around the core principle: **"READ. REACT. STRIKE."**

---

## 🌟 Key Gameplay Features

- **Signature Combat Mechanics**:
  - **Fluid 3D Perspective Arena**: Custom high-performance 3D perspective Canvas engine with dynamic lighting, smooth camera follow, cinematic slow-motion matrix zoom, and particle physics.
  - **Dynamic Parry & Shadow Counter**: Time enemy attacks to execute a **Perfect Parry**, triggering screen time-slowdown, golden shockwaves, enemy stagger, and devastating instant **Shadow Counters**.
  - **Dodge Rolls & Shadow Clones**: Directional evasion with invulnerability windows and decoy trails.
  - **Combo System & Ranks**: String together Light Attacks, Heavy Overhead Cleaves, and Dash strikes to climb through combo multiplier ranks (D, C, B, A, S, SSS).
  - **Stamina & Shadow Energy**: Resource management for special abilities including **Shadow Shurikens**, **Void Dash**, and the screen-clearing **Eclipse Ultimate**.

- **5 Distinct Enemy Archetypes & Legendary Bosses**:
  - **Ronin Warriors**: Dual-blade fighters with lunging slashes.
  - **Shadow Assassins**: Ultra-fast flanking strike specialists.
  - **Iron Guardians**: Shielded heavy tanks.
  - **Shadow Archers & Void Mages**: Long-range projectile and area vortex casters.
  - **Legendary Bosses**: *Ronin Kage*, *Iron Monk*, *Shadow Hunter*, *Blood Moon*, and *Eclipse Lord* featuring multi-phase behavior and enrage transitions.

- **Game Modes**:
  - **Story Campaign (5 Chapters)**: *Moon Temple*, *Neon District*, *Bamboo Forest*, *Volcanic Shrine*, and *Eclipse Palace* with star performance ratings (1–5 Stars).
  - **Boss Rush**: Consecutive 1v1 duels against the Shadow Lords.
  - **Survival Onslaught**: Relentless wave-based combat.
  - **Training Dojo**: Infinite sparring dummy with combo and timing meters.
  - **Daily Trials**: Modifier challenges (*Swift Shadows*, *Shadow Surge*, *Death Strike*, *Unshielded*).

- **Progression, Skill Tree & The Forge**:
  - **Skill Branches**: *Blade Arts*, *Shadow Mastery*, and *Guardian Defense*.
  - **Weapon Forge**: *Shadow Katana*, *Twin Void Daggers*, *Crimson Dragon Blade*, and *Eclipse Singularity*.
  - **Armor Forge**: *Shadow Garb*, *Ronin Master Robes*, and *Void Walker Exosuit*.

- **Audio & Haptics**:
  - Real-time procedural audio synthesis for metallic sword clashes, heavy impact thuds, and dynamic battle rhythms.
  - Tactile haptic feedback on hits, parries, and ultimates.

---

## 🛠️ Tech Stack & Architecture

- **Language**: Kotlin 2.0+
- **UI Framework**: Jetpack Compose & Material Design 3 (M3)
- **Architecture**: MVVM with Kotlin Coroutines & StateFlow
- **Graphics**: Hardware-accelerated Jetpack Compose Canvas with 3D projection, dynamic hitboxes, and particle systems
- **Audio Engine**: Native low-latency AudioTrack sound synthesizer
