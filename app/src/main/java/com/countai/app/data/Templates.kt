package com.countai.app.data

import androidx.compose.runtime.mutableIntStateOf
import com.countai.app.i18n.Lang

/** Pictogram drawn for a template tile: a simple shape, never an emoji. */
enum class Shape { ENDS, RINGS, BLOCKS, SHEETS, SACKS, OVALS, BIRDS, PILLS, BOXES, BOTTLES, ANIMALS, PLANTS, PEOPLE, AUTO }

data class Template(val en: String, val am: String, val shape: Shape) {
    fun name(lang: Lang) = if (lang == Lang.AM) am else en
    /** Stable id for models and saved counts: "Rebar ends" -> "rebar_ends". */
    val key: String get() = en.lowercase().replace(Regex("[^a-z]+"), "_").trim('_')
}

/**
 * Templates per job category, in the same order as the categories on Welcome.
 * The first template of every category is Auto, so counting still works with zero choices.
 * Amharic names are drafts for native-speaker review.
 */
object Templates {
    val auto = Template("Auto", "ራስ-ሰር", Shape.AUTO)

    val byCategory: List<List<Template>> = listOf(
        // Construction
        listOf(
            auto,
            Template("Rebar ends", "የፌሮ ጫፎች", Shape.ENDS),
            Template("Pipes", "ቱቦዎች", Shape.RINGS),
            Template("Concrete blocks", "ብሎኬቶች", Shape.BLOCKS),
            Template("Bricks", "ጡቦች", Shape.BLOCKS),
            Template("Corrugated sheets", "ቆርቆሮዎች", Shape.SHEETS),
            Template("Poles and timber", "ምሰሶዎችና እንጨቶች", Shape.ENDS),
            Template("Cement sacks", "የሲሚንቶ ጆንያዎች", Shape.SACKS),
        ),
        // Poultry and eggs
        listOf(
            auto,
            Template("Eggs", "እንቁላሎች", Shape.OVALS),
            Template("Egg trays", "የእንቁላል ትሪዎች", Shape.BOXES),
            Template("Chickens", "ዶሮዎች", Shape.BIRDS),
            Template("Chicks", "ጫጩቶች", Shape.BIRDS),
            Template("Feed sacks", "የመኖ ጆንያዎች", Shape.SACKS),
        ),
        // Pharmacy
        listOf(
            auto,
            Template("Tablets", "ኪኒኖች", Shape.PILLS),
            Template("Capsules", "ካፕሱሎች", Shape.PILLS),
            Template("Blister packs", "የኪኒን ካርዶች", Shape.SHEETS),
            Template("Medicine boxes", "የመድኃኒት ሳጥኖች", Shape.BOXES),
            Template("Bottles and vials", "ጠርሙሶችና ብልቃጦች", Shape.BOTTLES),
        ),
        // Warehouse
        listOf(
            auto,
            Template("Cartons", "ካርቶኖች", Shape.BOXES),
            Template("Sacks", "ጆንያዎች", Shape.SACKS),
            Template("Pallets", "ፓሌቶች", Shape.SHEETS),
            Template("Crates", "ሳጥኖች", Shape.BLOCKS),
            Template("Bottles", "ጠርሙሶች", Shape.BOTTLES),
            Template("Cans", "ጣሳዎች", Shape.RINGS),
        ),
        // Farm
        listOf(
            auto,
            Template("Seedlings", "ችግኞች", Shape.PLANTS),
            Template("Fruit", "ፍራፍሬዎች", Shape.OVALS),
            Template("Sheep and goats", "በጎችና ፍየሎች", Shape.ANIMALS),
            Template("Cattle", "ከብቶች", Shape.ANIMALS),
            Template("Coffee sacks", "የቡና ጆንያዎች", Shape.SACKS),
        ),
        // Other
        listOf(
            auto,
            Template("People", "ሰዎች", Shape.PEOPLE),
            Template("Bottles", "ጠርሙሶች", Shape.BOTTLES),
            Template("Chairs", "ወንበሮች", Shape.BLOCKS),
            Template("Tyres", "ጎማዎች", Shape.RINGS),
            Template("Logs", "ግንዶች", Shape.ENDS),
        ),
    )

    /** Selected category (index into byCategory) and template (index into that list). */
    val category = mutableIntStateOf(0)
    val template = mutableIntStateOf(0)

    val selected: Template get() = byCategory.getOrElse(category.intValue) { byCategory[0] }.getOrElse(template.intValue) { auto }

}
