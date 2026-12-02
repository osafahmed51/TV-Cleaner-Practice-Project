# Keep Hilt / Billing entry points
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends android.app.Application
-keepclassmembers class * {
    @dagger.hilt.android.lifecycle.HiltViewModel <init>(...);
}

# Billing
-keep class com.android.vending.billing.** { *; }
-keep class com.android.billingclient.** { *; }
