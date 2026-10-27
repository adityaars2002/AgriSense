# AgriSense

> Intelligent Farm Platform — Empowering precision agriculture through Machine Learning soil crop recommendations and vision-based plant disease detection.

[![Android](https://img.shields.io/badge/Platform-Android-green.svg?logo=android)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.2.10-blue.svg?logo=kotlin)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-brightgreen.svg?logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Min API](https://img.shields.io/badge/Min%20SDK-24-orange.svg)](https://developer.android.com)
[![Target API](https://img.shields.io/badge/Target%20SDK-36-blue.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

---

## Overview

Smallholder farmers and agronomists frequently face challenges in selecting optimal crop types for specific soil profiles and identifying plant leaf diseases early. Inappropriate crop selection leads to reduced agricultural yield and soil degradation, while untreated crop diseases can cause severe harvest loss.

**AgriSense** is a modern Android application designed to bridge the gap between agricultural technology and field practices. By leveraging Machine Learning models, soil nutrient analytics, and computer vision disease detection, AgriSense provides actionable insights directly to farmers, students, and agricultural enthusiasts.

---

## Key Features

- **Precision Crop Recommendation**: Predicts the optimal crop to cultivate based on NPK soil nutrients (Nitrogen, Phosphorus, Potassium) and climate parameters (Temperature, Relative Humidity, Soil pH, and Rainfall).
- **Vision-Based Disease Detection**: Captures or uploads leaf photos to identify crop diseases instantly using MobileNetV2 deep learning model inference with confidence scores and top-3 probability distribution.
- **Comprehensive Crop Catalog**: Searchable offline-cached database of agricultural crops containing scientific names, preferred soil types, pH ranges, growing durations, and cultivation guidance.
- **Historical Soil Evaluation Records**: Saves past soil recommendation results locally using Room Database for offline access and field trend comparison.
- **Server Configuration Engine**: Dynamic base URL configuration bottom sheet allowing real-time switching between local development hosts and production servers.
- **Offline First & Automatic Caching**: Automatically serves cached crop profiles and recommendation logs when network connectivity is degraded.

---

## Screenshots

| Home Screen | Crop Match (NPK Inputs) | Disease Scan | Crop Catalog |
| :---: | :---: | :---: | :---: |
| ![Home Screen](/screenshots/home.png) | ![Crop Match](/screenshots/recommend.png) | ![Disease Scan](/screenshots/disease.png) | ![Crop Catalog](/screenshots/crops.png) |

---

## Tech Stack

### Core Technologies & Libraries
- **Language**: Kotlin `2.2.10`
- **UI Framework**: Jetpack Compose (Compose BOM `2024.09.00`) with Material 3 Design
- **Architecture**: Clean Architecture + MVVM (Model-View-ViewModel) pattern
- **Asynchronous & Reactive**: Kotlin Coroutines & `StateFlow` / `Flow` (`1.10.2`)
- **Networking**: Retrofit `2.12.0`, Moshi `1.15.2` (Kotlin Codegen), OkHttp `4.10.0`
- **Local Database**: Room Database `2.7.0` (with KSP annotation processor)
- **Image Loading**: Coil Compose `2.7.0`
- **Dependency Injection**: Manual DI via AppContainer / Factory pattern
- **Security & Secret Management**: Secrets Gradle Plugin `.env` config
- **Cloud & AI**: Firebase BOM `34.17.0` (Firebase AI, App Check)
- **Testing**: JUnit `4.13.2`, Robolectric `4.16.1`, KotlinX Coroutines Test

---

## Architecture & Project Structure

The application strictly follows Clean Architecture principles divided into three primary layers: **Data**, **Domain**, and **Presentation**.

```text
AgriSense/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   ├── dao/          # Room DAOs for Crops & Recommendation History
│       │   │   │   │   ├── database/     # SmartAgriDatabase Room configuration
│       │   │   │   │   └── entity/       # Local Room database entities
│       │   │   │   ├── mapper/           # Bidirectional DTO <-> Domain <-> Entity mappers
│       │   │   │   ├── remote/
│       │   │   │   │   ├── api/          # Retrofit endpoints & ApiBaseUrlManager
│       │   │   │   │   └── dto/          # Network Data Transfer Objects
│       │   │   │   └── repository/       # AgricultureRepositoryImpl implementation
│       │   │   ├── di/                   # AppContainer (Central dependency graph)
│       │   │   ├── domain/
│       │   │   │   ├── model/            # Pure domain models (Crop, Recommendation, Disease)
│       │   │   │   ├── repository/       # AgricultureRepository contract interface
│       │   │   │   └── usecase/          # Business logic use cases (RecommendCrop, DetectDisease, etc.)
│       │   │   ├── presentation/
│       │   │   │   ├── components/       # Reusable Compose components (Cards, Buttons, Inputs)
│       │   │   │   ├── cropdetails/      # Crop Profile view & ViewModel
│       │   │   │   ├── crops/            # Crop Catalog view & ViewModel
│       │   │   │   ├── disease/          # Disease Detection view & ViewModel
│       │   │   │   ├── history/          # Historical Records view & ViewModel
│       │   │   │   ├── home/             # Main Dashboard view & ViewModel
│       │   │   │   ├── navigation/       # NavHost graph & SmartAgriAppShell
│       │   │   │   ├── recommendation/   # Soil ML Recommendation form view & ViewModel
│       │   │   │   └── settings/         # Base URL config bottom sheet
│       │   │   ├── ui/theme/             # Compose color palettes, typography, and theme
│       │   │   └── utils/                # Resource wrappers, ImageCompressor, Input validators
│       │   └── res/                      # Android resources, strings, and XML configurations
│       └── test/                         # Unit tests (ViewModel, Mapper, Validation logic)
```

---

## Machine Learning Models

### 1. Soil Crop Recommendation Engine
- **Task**: Multi-class classification to predict optimal crop suitability.
- **Input Parameters**:
  - `Nitrogen (N)`: 0 - 250 mg/kg
  - `Phosphorus (P)`: 0 - 250 mg/kg
  - `Potassium (K)`: 0 - 300 mg/kg
  - `Temperature`: -10.0 °C to 60.0 °C
  - `Relative Humidity`: 0.0% to 100.0%
  - `Soil pH Level`: 0.0 to 14.0
  - `Seasonal Rainfall`: 0.0 mm to 1000.0 mm
- **Output**: Top recommended crop label, prediction confidence score, ranked alternative recommendations, and agronomic summary.
- **Integration**: Requests processed via API endpoint `POST /api/v1/crops/recommend/` with client-side input validation (`ValidateSoilInputsUseCase`) and Room offline storage (`LocalRecommendationEntity`).

### 2. Plant Disease Detection Vision Model
- **Architecture**: MobileNetV2 Deep Convolutional Neural Network (CNN).
- **Dataset**: PlantVillage benchmark dataset (leaf health classification across healthy and diseased plant species).
- **Preprocessing**: Client-side adaptive image compression (`ImageCompressor.toMultipartPart`) reducing payload size while preserving spatial feature clarity.
- **Output**: Top prediction class, plant species, condition name, health status (`healthy` / `diseased`), and top-3 probability breakdown.
- **Integration**: Dispatched via multipart request `POST /api/v1/crops/disease/predict/` with fallback Firebase AI analysis capabilities.

---

## How It Works

### Crop Recommendation Flow
1. User opens **Crop Match** screen and inputs soil test values ($N, P, K$) and environmental metrics.
2. `ValidateSoilInputsUseCase` validates range constraints on all inputs in real-time.
3. Upon submission, `RecommendCropUseCase` issues a request to the Machine Learning server.
4. Response is mapped into `SoilRecommendationResult` and simultaneously cached in Room database.
5. Result view displays top recommended crop, suitability confidence, top alternative candidates, and option to inspect full crop details.

### Disease Scan Flow
1. User selects **Disease Scan** and captures a leaf photograph via camera or chooses an existing image from gallery.
2. `ImageCompressor` compresses and prepares a `MultipartBody.Part` payload.
3. `DetectDiseaseUseCase` sends the image file to the disease detection inference endpoint.
4. App renders the diagnosis result card showing disease name, health classification badge, confidence meter, top-3 candidate diseases, and agronomic management advice.

---

## Getting Started

### Prerequisites
- **Android Studio**: Ladybug (2024.2) or newer
- **JDK**: JDK 17 or JDK 21
- **Gradle**: Gradle 9.4.1 (configured in Gradle Wrapper)
- **Min Android SDK**: API Level 24 (Android 7.0+)

### Setup Instructions

1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/AgriSense.git
   cd AgriSense
   ```

2. **Configure Environment Variables**:
   Create a `.env` file in the project root directory (refer to `.env.example`):
   ```properties
   API_BASE_URL=https://smart-agriculture-api-7wvb.onrender.com/
   ```

3. **Open Project in Android Studio**:
   - Open Android Studio and select **Open**.
   - Navigate to the cloned `AgriSense` folder.
   - Wait for **Gradle Sync** to finish downloading dependencies.

4. **Run the App**:
   - Select an Android Emulator or connected physical device (API 24+).
   - Press **Run** (`Shift + F10`) or execute:
     ```bash
     ./gradlew app:assembleDebug
     ```

---

## Usage Guide

- **Explore Dashboard**: Launch the app to view quick capabilities, featured crop highlights, and past recommendation logs.
- **Run Soil Recommendation**: Tap **Crop Match**, enter NPK and weather readings (or click "Rice (Loamy)" / "Maize" sample presets), and tap **Get Recommendation**.
- **Scan Leaf for Disease**: Tap **Disease Scan**, capture a photo of an affected crop leaf, and review the MobileNetV2 diagnosis.
- **Browse Crop Catalog**: Select **Crops** tab, filter by name or scientific name in the search bar, and tap any crop card to open its full profile.
- **Review History**: Select **History** tab to inspect all previous soil evaluation records offline.
- **Configure Server**: Tap the **Dns / Server Settings** icon on the top right of the Home screen to update the backend API URL dynamically.

---

## Permissions Used

Declared in `app/src/main/AndroidManifest.xml`:

| Permission | Purpose |
| :--- | :--- |
| `android.permission.INTERNET` | Required to communicate with the REST API server for crop recommendations and disease predictions. |
| `android.permission.ACCESS_NETWORK_STATE` | Required to detect network availability and seamlessly switch between live API calls and offline Room cache. |
| `android.permission.CAMERA` | Required to capture crop leaf photographs for real-time disease diagnosis. |

---

## Future Improvements & Roadmap

- [ ] **On-Device TFLite Inference**: Integrate offline `.tflite` model runtime for complete offline disease classification.
- [ ] **Weather API Integration**: Automatically populate ambient temperature, humidity, and rainfall based on user's current GPS location.
- [ ] **Multi-Language Support (Localization)**: Add localized translations for regional agricultural languages.
- [ ] **Export PDF Reports**: Allow farmers to export and share detailed soil health and disease diagnosis PDF summaries.

---

## Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository.
2. Create a feature branch (`git checkout -b feature/AmazingFeature`).
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`).
4. Push to the branch (`git push origin feature/AmazingFeature`).
5. Open a Pull Request.

---

## License

Distributed under the **MIT License**. See [`LICENSE`](LICENSE) for more information.

---

## Author

- **Developer**: AgriSense Engineering Team
- **GitHub**: [https://github.com/your-username](https://github.com/your-username)
- **LinkedIn**: [https://linkedin.com/in/your-profile](https://linkedin.com/in/your-profile)
- **Email**: contact@agrisense.example.com

---

## Acknowledgements

- **PlantVillage Dataset**: Benchmark crop disease image repository.
- **Jetpack Compose**: Modern Android UI toolkit by Google.
- **Retrofit & Moshi**: Type-safe HTTP client & JSON parser by Square.
- **Coil**: Image loading library for Android backends.
