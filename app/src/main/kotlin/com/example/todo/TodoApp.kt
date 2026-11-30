package com.example.todo

import android.app.Application
import com.example.todo.data.Repository
import com.example.todo.update.Updater

class TodoApp : Application() {
  lateinit var repository: Repository
    private set

  lateinit var updater: Updater
    private set

  override fun onCreate() {
    super.onCreate()
    repository = Repository(this)
    updater = Updater(this)
  }
}
