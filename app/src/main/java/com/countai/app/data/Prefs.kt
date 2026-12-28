package com.countai.app.data

import android.content.Context
import android.content.SharedPreferences
import com.countai.app.i18n.Lang

/** What the app remembers between launches: language, chosen job and template, and whether setup is done. */
object Prefs {
    private var sp: SharedPreferences? = null

    fun init(context: Context) {
        val p = context.getSharedPreferences("countai", Context.MODE_PRIVATE)
        sp = p
        Templates.category.intValue = p.getInt("cat", 0).coerceIn(0, Templates.byCategory.lastIndex)
        Templates.template.intValue = p.getInt("tpl", 0).coerceIn(0, Templates.byCategory[Templates.category.intValue].lastIndex)
    }

    val onboarded: Boolean get() = sp?.getBoolean("onboarded", false) ?: true
    /** The chosen language; before any choice, Amharic if the phone is set to Amharic. */
    val lang: Lang get() {
        val phone = if (java.util.Locale.getDefault().language == "am") "am" else "en"
        return if (sp?.getString("lang", phone) == "am") Lang.AM else Lang.EN
    }

    fun setLang(l: Lang) = sp?.edit()?.putString("lang", if (l == Lang.AM) "am" else "en")?.apply()
    fun setOnboarded() = sp?.edit()?.putBoolean("onboarded", true)?.apply()

    /** Chooses a job and template and remembers them. */
    fun choose(category: Int, template: Int) {
        Templates.category.intValue = category
        Templates.template.intValue = template
        sp?.edit()?.putInt("cat", category)?.putInt("tpl", template)?.apply()
    }
}
