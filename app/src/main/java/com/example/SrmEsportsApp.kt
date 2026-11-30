package com.example

import android.app.Application
import com.example.data.SrmStore

class SrmEsportsApp : Application() {
    val store: SrmStore by lazy { SrmStore() }
}
