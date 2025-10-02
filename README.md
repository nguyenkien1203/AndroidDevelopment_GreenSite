# Environmental Cleanup Site Management App

An Android application designed to facilitate environmental cleanup initiatives by connecting volunteers with cleanup sites. Users can create, join, and manage cleanup sites while tracking volunteer participation and generating reports.

## 👨‍💻 Developer

**Student Name:** Vo Nguyen Kien  
**Student ID:** s3938016

## 📱 Features

### User Features
- **Authentication System**
  - User registration and login
  - Secure authentication via Firebase Auth

- **Site Management**
  - Create cleanup sites with location data
  - View all available cleanup sites
  - Apply to join cleanup sites
  - View all joined sites
  - Track volunteer participation for owned sites

- **Reporting System**
  - Create detailed reports for owned sites
  - View reports for participated sites
  - Track cleanup progress and outcomes

- **Notification System**
  - Receive real-time notifications when site information is updated
  - Stay informed about changes to joined sites

### Admin Features
- **Admin Dashboard**
  - View all cleanup sites across the platform
  - Monitor all submitted reports
  - Comprehensive oversight of cleanup activities

### Map Features
- **Google Maps Integration**
  - Display all available cleanup sites on an interactive map
  - Custom markers for different site types
  - Show detailed site information when clicking markers
  - Calculate and display route from current location to selected site
  - Real-time location services

## 🛠 Technology Stack

### Development Environment
- **IDE:** Android Studio
- **Language:** Java
- **Build System:** Gradle (Kotlin DSL)

### Android Configuration
- **Minimum SDK:** 21 (Android 5.0 Lollipop)
- **Target SDK:** 34 (Android 14)
- **Compile SDK:** 34

### Key Libraries & Services

#### Firebase Services
- **Firebase Authentication** (v22.3.0) - User authentication and authorization
- **Firebase Firestore** (v24.9.1) - Cloud-hosted NoSQL database
- **Firebase Storage** (v20.3.0) - File storage and retrieval

#### Google Services
- **Google Maps SDK** (v18.1.0) - Map display and interaction
- **Google Maps Utils** (v3.8.0) - Marker clustering and utility functions
- **Google Places API** (v3.3.0) - Location services
- **Google Maps Services** (v2.2.0) - Directions and routing

#### UI & Utilities
- **Material Design Components** (v1.10.0) - Modern UI components
- **Glide** (v4.16.0) - Image loading and caching
- **SDP Library** (v1.1.0) - Scalable size units for responsive layouts
- **AndroidX AppCompat** (v1.6.1) - Backward compatibility
- **ConstraintLayout** (v2.1.4) - Flexible UI layouts

## 📋 Prerequisites

Before running this application, ensure you have:

1. **Android Studio** (Latest stable version recommended)
2. **JDK 8 or higher**
3. **Android SDK** with API level 34
4. **Google Play Services** installed on your emulator/device
5. **Firebase Project** configured with:
   - Authentication enabled
   - Firestore database created
   - Storage bucket configured
6. **Google Maps API Key** (already included in manifest)

## 🚀 Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd AndroidDevelopment
```

### 2. Configure Firebase
- The project includes `google-services.json` file
- Ensure Firebase project is properly configured in the Firebase Console
- Enable Email/Password authentication in Firebase Authentication

### 3. Configure Google Maps API
- The API key is already configured in `AndroidManifest.xml`
- For production, consider storing it in `local.properties`:
  ```properties
  MAPS_API_KEY=your_api_key_here
  ```

### 4. Build the Project
```bash
./gradlew build
```

### 5. Run the Application
- Open the project in Android Studio
- Wait for Gradle sync to complete
- Connect an Android device or start an emulator
- Click Run or use `Shift + F10`

## 📱 App Structure

### Activities
- `LoginActivity` - User authentication entry point
- `RegisterActivity` - New user registration
- `MainActivity` - Main dashboard with fragments
- `AddSiteActivity` - Create new cleanup sites
- `SiteDetailActivity` - View detailed site information
- `JoinSiteActivity` - Apply to join a site
- `AllJoinedSiteActivity` - View all joined sites
- `MapSiteActivity` - Interactive map view of sites
- `AdminActivity` - Admin dashboard
- `AdminViewActivity` - Detailed admin views
- `NotificationActivity` - Notification center

### Fragments
- `MySiteFragment` - User's owned sites
- `CreateReportFragment` - Create cleanup reports
- `ViewReportFragment` - View site reports
- `UpdateSiteFragment` - Edit site information
- `AdminViewSiteFragment` - Admin site overview
- `AdminViewReportFragment` - Admin report overview

### Models
- `User` - User account information
- `Site` - Cleanup site data
- `Report` - Cleanup report data
- `Notification` - Notification data
- `CustomMarker` - Map marker information
- `PolylineData` - Route polyline data

### Adapters
Custom RecyclerView adapters for displaying lists of:
- Sites
- Users/Volunteers
- Reports
- Notifications

### Services
Background services for:
- Data synchronization
- Notification handling

### Utils
Utility classes for:
- Data validation
- Date/time formatting
- Permission handling
- Firebase operations

## 🔐 Permissions

The app requires the following permissions:
- `INTERNET` - Network communication with Firebase and Google services
- `ACCESS_FINE_LOCATION` - Precise location for route calculation
- `ACCESS_COARSE_LOCATION` - Approximate location services
- `WRITE_EXTERNAL_STORAGE` - Store images and reports (API < 29)

## 🗂 Project Structure

```
AndroidDevelopment/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   ├── Adapter/          # RecyclerView adapters
│   │   │   │   ├── Callback/         # Interface callbacks
│   │   │   │   ├── Model/            # Data models
│   │   │   │   ├── rmit/ad/assignmen2/ # Activities
│   │   │   │   ├── Service/          # Background services
│   │   │   │   └── Utils/            # Utility classes
│   │   │   ├── res/
│   │   │   │   ├── layout/           # XML layouts
│   │   │   │   ├── drawable/         # Vector graphics
│   │   │   │   ├── values/           # Strings, colors, themes
│   │   │   │   └── raw/              # Raw resource files
│   │   │   └── AndroidManifest.xml
│   │   ├── androidTest/              # Instrumented tests
│   │   └── test/                     # Unit tests
│   ├── build.gradle.kts
│   └── google-services.json
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## 🐛 Known Issues & Future Improvements

### Current Limitations
- Search functionality for sites is not yet implemented
- Offline mode is limited (requires internet connection)

### Planned Features
- **Search System:** Implement site search by location, name, or date
- **Advanced Filtering:** Filter sites by category, distance, or date
- **Offline Support:** Cache data for offline viewing
- **Social Features:** Share achievements and invite friends
- **Analytics Dashboard:** Visualize cleanup impact statistics
- **Multi-language Support:** Internationalization
- **Dark Mode:** Enhanced dark theme support

## 🧪 Testing

### Run Unit Tests
```bash
./gradlew test
```

### Run Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## 📄 License

This project was created as part of an academic assignment at RMIT University.

## 🤝 Contributing

This is an academic project. For any questions or suggestions, please contact the developer.

## 📞 Support

For issues or questions, please reach out to:
- **Email:** s3938016@rmit.edu.vn
- **University:** RMIT University

## 🙏 Acknowledgments

- RMIT University for project guidance
- Firebase for backend infrastructure
- Google Maps Platform for location services
- Material Design for UI components

---

**Version:** 1.0  
**Last Updated:** October 2025

