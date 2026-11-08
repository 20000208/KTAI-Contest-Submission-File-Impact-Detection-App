package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.SettingsStore
import com.example.engine.GuardEngine
import com.example.engine.UpdateChecker
import com.example.service.Notifications
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class App : Application() {
  val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  lateinit var settings: SettingsStore
    private set
  lateinit var engine: GuardEngine
    private set
  lateinit var updates: UpdateChecker
    private set

  override fun onCreate() {
    super.onCreate()
    settings = SettingsStore(this)
    engine = GuardEngine(this, settings, AppDatabase.get(this).fallLogDao(), scope)
    updates = UpdateChecker(this, scope, BuildConfig.VERSION_CODE)
    Notifications.createChannels(this)
    // 이미 새 버전을 설치했으면 남아 있는 '새 업데이트가 있어요' 알림을 지웁니다.
    if (updates.available.value == null) Notifications.cancelUpdate(this)
  }
}
