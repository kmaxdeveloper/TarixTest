package uz.kmax.tarixtest.data.di.app

import android.app.Application
import com.google.firebase.database.FirebaseDatabase
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // Firebase ma'lumotlarini offline xotirada saqlashni faqat asosiy jarayonda yoqish
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        } catch (e: Exception) {
            // Boshqa jarayonlarda (masalan AppMetrica) FirebaseApp hali init bo'lmagan bo'lishi mumkin
        }
    }
}
