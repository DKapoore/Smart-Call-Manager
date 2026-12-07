# Preserve Room entities and generated classes
-keep class com.smartcallmanager.app.database.** { *; }
-keep class * extends androidx.room.RoomDatabase

# Preserve WorkManager workers
-keep class com.smartcallmanager.app.services.** { *; }
