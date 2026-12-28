package com.countai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.countai.app.data.Prefs
import com.countai.app.nav.AppNav

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Prefs.init(this)
        setContent {
            var lang by rememberSaveable { mutableStateOf(Prefs.lang) }
            AppNav(lang = lang, onLang = { lang = it; Prefs.setLang(it) })
        }
    }
}
