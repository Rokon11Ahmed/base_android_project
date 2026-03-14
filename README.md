# Android Interview Base Project

A **production-ready** base project built with modern Android best practices. Designed to be cloned and quickly adapted to any coding interview task that requires fetching API data and displaying it in a Jetpack Compose UI.

## ✅ What's Included

| Category | Implementation |
|---|---|
| **Architecture** | Clean Architecture (data / domain / presentation layers) |
| **Design Pattern** | MVVM with UiState + one-time events via Channel |
| **DI** | Hilt (singleton scoped modules) |
| **Networking** | Ktor client (singleton, JSON, logging, timeouts) |
| **Local DB** | Room (entity, DAO, offline caching) |
| **Image Loading** | Coil (AsyncImage) |
| **Navigation** | Type-safe Navigation Compose with Kotlin Serialization |
| **UI** | Jetpack Compose + Material3 + Dynamic Color |
| **State Management** | StateFlow + collectAsStateWithLifecycle |
| **Error Handling** | Centralized AppException → Resource wrapper → single safeApiCall |
| **Offline Support** | Network-first with Room fallback + connectivity observer |
| **Network Monitor** | Real-time connectivity Flow (OfflineBanner component) |
| **Pull to Refresh** | PullToRefreshBox (Material3) |
| **Permissions** | Runtime permission handler composables (single & multiple) |
| **Logging** | Timber (debug only) |
| **Build Config** | BASE_URL via buildConfigField (debug/release) |
| **ProGuard** | Rules for Ktor, Kotlinx Serialization, Room |

## 📁 Project Structure

```
com.interview.baseapp/
│
├── data/                          # DATA LAYER
│   ├── local/
│   │   ├── AppDatabase.kt        # Room database
│   │   ├── dao/ItemDao.kt        # Data access object
│   │   └── entity/ItemEntity.kt  # DB entity + toDomain()
│   ├── remote/
│   │   ├── api/
│   │   │   ├── ApiService.kt     # Ktor API calls
│   │   │   └── SafeApiCall.kt    # try-catch wrapper → Resource
│   │   └── dto/ItemDto.kt        # API response DTO + mappers
│   └── repository/
│       └── ItemRepositoryImpl.kt  # Offline-first repository
│
├── di/                            # DEPENDENCY INJECTION
│   ├── NetworkModule.kt           # Ktor HttpClient (singleton)
│   ├── DatabaseModule.kt          # Room DB + DAOs
│   └── RepositoryModule.kt        # Binds interface → impl
│
├── domain/                        # DOMAIN LAYER
│   ├── model/Item.kt             # Domain model (UI uses this)
│   ├── repository/ItemRepository.kt  # Abstract contract
│   └── usecase/ItemUseCases.kt   # GetItems, GetById, Refresh
│
├── presentation/                  # PRESENTATION LAYER
│   ├── MainActivity.kt
│   ├── theme/Theme.kt            # Material3 + dynamic color
│   ├── navigation/
│   │   ├── Route.kt              # Type-safe routes
│   │   └── AppNavHost.kt         # NavHost setup
│   ├── common/
│   │   ├── components/           # LoadingContent, ErrorContent,
│   │   │   └── CommonComponents.kt  EmptyContent, OfflineBanner, PermissionDialog
│   │   └── util/
│   │       └── PermissionHandler.kt  # Composable permission helpers
│   └── screens/
│       ├── home/
│       │   ├── HomeUiState.kt
│       │   ├── HomeViewModel.kt
│       │   └── HomeScreen.kt
│       └── details/
│           ├── DetailsUiState.kt
│           ├── DetailsViewModel.kt
│           └── DetailsScreen.kt
│
├── util/                          # UTILITIES
│   ├── Resource.kt               # Success / Error / Loading wrapper
│   ├── AppException.kt           # Typed error hierarchy
│   ├── NetworkMonitor.kt         # Connectivity observer
│   ├── PermissionUtil.kt         # Permission check helpers
│   └── Extensions.kt             # Flow.asResource(), toAppException()
│
└── BaseApp.kt                    # @HiltAndroidApp + Timber
```

## 🚀 Quick Adapt Guide (Interview Day)

### Step 1: Change Package Name (optional)
Refactor `com.interview.baseapp` → your interview package name.

### Step 2: Update BASE_URL
In `app/build.gradle.kts`:
```kotlin
buildConfigField("String", "BASE_URL", "\"https://your-api.com/\"")
```

### Step 3: Update Data Models
1. **`dto/ItemDto.kt`** → Match the API JSON response fields
2. **`entity/ItemEntity.kt`** → Match fields for caching
3. **`domain/model/Item.kt`** → What the UI actually needs
4. Update `toDomain()` and `toEntity()` mappers

### Step 4: Update API Endpoints
In `ApiService.kt`, change the endpoint paths:
```kotlin
override suspend fun getItems(): List<YourDto> {
    return client.get("your-endpoint").body()
}
```

### Step 5: Update Screens
- `HomeScreen.kt` → Customize the list item card layout
- `DetailsScreen.kt` → Customize the detail view
- Add new screens: create folder in `screens/`, add Route, register in NavHost

### Step 6: Add New Features (if needed)
- **New API call**: Add to ApiService → DTO → UseCase → ViewModel
- **New DB table**: Add Entity → DAO → register in AppDatabase
- **New screen**: Add Route → composable in NavHost → ViewModel + Screen
- **Search/Filter**: Add to UseCase with transformation logic

## 🔑 Key Patterns to Highlight in Interview

### Single Source of Truth (Repository)
```
API → cache in Room → serve from Room
Offline? → serve cached data directly
```

### Centralized Error Handling
```
Any Exception → toAppException() → AppException sealed class
                                   → Resource.Error
                                   → UI shows ErrorContent
```

### Clean Architecture Flow
```
Screen → ViewModel → UseCase → Repository → ApiService / DAO
         (StateFlow)  (logic)   (data source)  (network/db)
```

### Permission Flow
```kotlin
val cameraPermission = rememberPermissionHandler(
    permission = Manifest.permission.CAMERA,
    rationaleTitle = "Camera Required",
    rationaleMessage = "We need camera to scan barcodes.",
    onGranted = { /* proceed */ },
    onDenied = { /* show message */ }
)
Button(onClick = { cameraPermission.launch() }) { Text("Scan") }
```

## 📦 Dependencies Summary

- **Kotlin 2.1.0** + KSP
- **Compose BOM 2024.12.01** + Material3
- **Hilt 2.54** (DI)
- **Ktor 3.0.3** (Networking)
- **Room 2.6.1** (Local DB)
- **Coil 2.7.0** (Image loading)
- **Navigation Compose 2.8.5** (Type-safe)
- **Kotlinx Serialization 1.7.3**
- **Timber 5.0.1** (Logging)
- **DataStore 1.1.1** (Preferences, if needed)
- **Testing**: JUnit, MockK, Turbine, Compose UI Test

## License
Free to use for interview preparation.
