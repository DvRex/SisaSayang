package com.sisasayang.app.ui.components

import androidx.annotation.DrawableRes
import com.sisasayang.app.R
import com.sisasayang.app.domain.model.FoodCategory

/**
 * Pure Kotlin resolver that maps food name and category to the appropriate illustration drawable.
 *
 * Matching ladder:
 * 1. Normalized food name check
 * 2. Multi-word phrase precedence (e.g. "minyak goreng", "kornet sapi", "bakso sapi", "tahu isi")
 * 3. Discrete token/alias matching (whole words, preventing substring collisions like "bayam" -> "ayam")
 * 4. Category fallback (safe defaults for all 7 FoodCategories)
 * 5. Universal fallback (ic_sticker_fridge)
 */
object FoodIllustrationResolver {

    @DrawableRes
    fun resolve(
        foodName: String?,
        category: FoodCategory
    ): Int {
        val normalized = normalize(foodName)
        if (normalized.isNotBlank()) {
            val specificRes = resolveSpecific(normalized)
            if (specificRes != null) {
                return specificRes
            }
        }
        return resolveCategoryFallback(category)
    }

    fun normalize(name: String?): String {
        if (name.isNullOrBlank()) return ""
        return name.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    @DrawableRes
    private fun resolveSpecific(normalized: String): Int? {
        val tokens = normalized.split(" ").filter { it.isNotBlank() }.toSet()

        // 1. High-precedence multi-word phrases & disambiguations

        // Cooking oil phrases (must resolve to cooking oil, NEVER fried snacks)
        if (normalized.contains("minyak goreng") || normalized.contains("minyak sayur") ||
            normalized.contains("minyak kelapa") || normalized.contains("minyak sawit") ||
            normalized.contains("minyak zaitun") || normalized.contains("minyak wijen")
        ) {
            return R.drawable.ic_food_cooking_oil
        }

        // Meatball multi-word phrases (higher precedence than pure meat beef/chicken)
        if (normalized.contains("bakso sapi") || normalized.contains("bakso ayam") ||
            normalized.contains("bakso urat") || normalized.contains("bakso ikan") ||
            normalized.contains("mie bakso") || normalized.contains("mi bakso")
        ) {
            return R.drawable.ic_food_meatball
        }

        // Fried snack multi-word phrases (tahu isi must resolve to fried snack, not plain tofu)
        if (normalized.contains("tahu isi") || normalized.contains("bakwan jagung") ||
            normalized.contains("bakwan sayur") || normalized.contains("gorengan tempe")
        ) {
            return R.drawable.ic_food_fried_snack
        }

        // Egg phrases ("telur mata sapi", "telor ceplok", "telur ayam", "telor ayam", "telur bebek")
        if (normalized.contains("telur mata sapi") || normalized.contains("telor ceplok") ||
            normalized.contains("telur ayam") || normalized.contains("telor ayam") ||
            normalized.contains("telur bebek") || normalized.contains("telor bebek") ||
            normalized.contains("telur puyuh") || normalized.contains("telor puyuh")
        ) {
            return R.drawable.ic_sticker_egg
        }

        // Beef multi-word phrases (kornet sapi retains specific beef illustration precedence)
        if (normalized.contains("daging sapi") || normalized.contains("kornet sapi") ||
            normalized.contains("daging cincang") || normalized.contains("daging giling") ||
            normalized.contains("steak sapi") || normalized.contains("iga sapi") ||
            normalized.contains("buntut sapi")
        ) {
            return R.drawable.ic_food_beef
        }

        // Canned food multi-word phrases
        if (normalized.contains("makanan kaleng") || normalized.contains("ikan sarden") ||
            normalized.contains("sarden kaleng") || normalized.contains("kornet ayam") ||
            normalized.contains("daging kaleng")
        ) {
            return R.drawable.ic_food_canned_food
        }

        // Coconut milk multi-word phrases
        if (normalized.contains("santan kelapa") || normalized.contains("santan cair") ||
            normalized.contains("santan kental") || normalized.contains("santan kara") ||
            normalized.contains("santan bubuk")
        ) {
            return R.drawable.ic_food_coconut_milk
        }

        // Butter / Margarine multi-word phrases
        if (normalized.contains("mentega wisman") || normalized.contains("margarin blue band") ||
            normalized.contains("butter unsalted") || normalized.contains("salted butter")
        ) {
            return R.drawable.ic_food_butter
        }

        // Watermelon multi-word phrases
        if (normalized.contains("semangka merah") || normalized.contains("semangka kuning") ||
            normalized.contains("semangka non biji")
        ) {
            return R.drawable.ic_food_watermelon
        }

        // Avocado multi-word phrases
        if (normalized.contains("alpukat mentega") || normalized.contains("alpukat kocok") ||
            normalized.contains("jus alpukat")
        ) {
            return R.drawable.ic_food_avocado
        }

        // Mushroom multi-word phrases
        if (normalized.contains("jamur tiram") || normalized.contains("jamur kancing") ||
            normalized.contains("jamur kuping") || normalized.contains("jamur enoki") ||
            normalized.contains("jamur shiitake")
        ) {
            return R.drawable.ic_food_mushroom
        }

        // Stir-fry / Oseng multi-word phrases
        if (normalized.contains("tumisan sayur") || normalized.contains("tumis sayur") ||
            normalized.contains("tumis kangkung") || normalized.contains("oseng tempe") ||
            normalized.contains("oseng oseng") || normalized.contains("oseng kacang")
        ) {
            return R.drawable.ic_food_stir_fry
        }

        // Takeout box / Meal prep multi-word phrases
        if (normalized.contains("kotak bekal") || normalized.contains("meal prep") ||
            normalized.contains("wadah makanan") || normalized.contains("lunch box") ||
            normalized.contains("bento box")
        ) {
            return R.drawable.ic_food_takeout_box
        }

        // Shallot / Onion multi-word phrases
        if (normalized.contains("bawang merah") || normalized.contains("bawang bombay") ||
            normalized.contains("bawang bombai") || normalized.contains("daun bawang")
        ) {
            return R.drawable.ic_food_shallot
        }

        // Garlic multi-word phrases
        if (normalized.contains("bawang putih") || normalized.contains("garlic powder")) {
            return R.drawable.ic_food_garlic
        }

        // Green beans / buncis multi-word phrases
        if (normalized.contains("kacang panjang") || normalized.contains("kacang buncis") ||
            normalized.contains("tumis buncis") || normalized.contains("sayur buncis")
        ) {
            return R.drawable.ic_food_green_beans
        }

        // Noodles multi-word phrases
        if (normalized.contains("mi instan") || normalized.contains("mie instan") ||
            normalized.contains("mi goreng") || normalized.contains("mie goreng") ||
            normalized.contains("mi kuah") || normalized.contains("mie kuah") ||
            normalized.contains("mie ayam") || normalized.contains("mi ayam") ||
            normalized.contains("bihun goreng") || normalized.contains("bihun kuah")
        ) {
            return R.drawable.ic_food_noodles
        }

        // Bread multi-word phrases
        if (normalized.contains("roti tawar") || normalized.contains("roti gandum") ||
            normalized.contains("roti bakar") || normalized.contains("roti manis") ||
            normalized.contains("roti sobek")
        ) {
            return R.drawable.ic_food_bread
        }

        // Cheese multi-word phrases
        if (normalized.contains("keju cheddar") || normalized.contains("keju mozzarella") ||
            normalized.contains("keju parut") || normalized.contains("keju slice") ||
            normalized.contains("keju edam")
        ) {
            return R.drawable.ic_food_cheese
        }

        // Soup / cooked dish multi-word phrases
        if (normalized.contains("sayur sop") || normalized.contains("sayur sup") ||
            normalized.contains("sop buntut") || normalized.contains("sop iga") ||
            normalized.contains("sup ayam") || normalized.contains("sup daging") ||
            normalized.contains("soto ayam") || normalized.contains("soto daging") ||
            normalized.contains("soto mie") || normalized.contains("soto betawi") ||
            normalized.contains("soto lamongan") || normalized.contains("makanan matang")
        ) {
            return R.drawable.ic_food_pot_soup
        }

        // Potato multi-word phrases
        if (normalized.contains("kentang goreng") || normalized.contains("kentang balado") ||
            normalized.contains("kentang rebus") || normalized.contains("french fries")
        ) {
            return R.drawable.ic_food_potato
        }

        // Apple multi-word phrases
        if (normalized.contains("apel fuji") || normalized.contains("apel malang") ||
            normalized.contains("apel merah") || normalized.contains("apel hijau")
        ) {
            return R.drawable.ic_food_apple
        }

        // Orange / Citrus multi-word phrases
        if (normalized.contains("jeruk nipis") || normalized.contains("jeruk manis") ||
            normalized.contains("jeruk mandarin") || normalized.contains("jeruk bali") ||
            normalized.contains("jeruk peras") || normalized.contains("jeruk lemon")
        ) {
            return R.drawable.ic_food_orange
        }

        // Shrimp / Prawn multi-word phrases
        if (normalized.contains("udang balado") || normalized.contains("udang goreng") ||
            normalized.contains("udang tepung") || normalized.contains("udang rebon") ||
            normalized.contains("udang vaname") || normalized.contains("udang windu")
        ) {
            return R.drawable.ic_food_shrimp
        }

        // Tempe multi-word phrases
        if (normalized.contains("tempe mendoan") || normalized.contains("tempe bacem") ||
            normalized.contains("tempe orek") || normalized.contains("keripik tempe") ||
            normalized.contains("tempe goreng")
        ) {
            return R.drawable.ic_food_tempe
        }

        // Tofu multi-word phrases
        if (normalized.contains("tahu putih") || normalized.contains("tahu kuning") ||
            normalized.contains("tahu pong") || normalized.contains("tahu sutra") ||
            normalized.contains("tahu bakso") || normalized.contains("tahu goreng")
        ) {
            return R.drawable.ic_food_tofu
        }

        // Chicken multi-word phrases
        if (normalized.contains("daging ayam") || normalized.contains("ayam fillet") ||
            normalized.contains("fillet ayam") || normalized.contains("ayam potong") ||
            normalized.contains("paha ayam") || normalized.contains("dada ayam") ||
            normalized.contains("sayap ayam") || normalized.contains("ceker ayam") ||
            normalized.contains("ayam goreng")
        ) {
            return R.drawable.ic_food_chicken
        }

        // Chili multi-word phrases
        if (normalized.contains("cabai rawit") || normalized.contains("cabe rawit") ||
            normalized.contains("cabe merah") || normalized.contains("cabai merah") ||
            normalized.contains("cabe ijo") || normalized.contains("cabe hijau") ||
            normalized.contains("cabai keriting") || normalized.contains("cabe keriting")
        ) {
            return R.drawable.ic_food_chili
        }

        // Milk multi-word phrases
        if (normalized.contains("susu uht") || normalized.contains("susu cair") ||
            normalized.contains("susu sapi") || normalized.contains("susu full cream") ||
            normalized.contains("susu bubuk") || normalized.contains("susu kental manis")
        ) {
            return R.drawable.ic_food_milk
        }

        // Rice multi-word phrases
        if (normalized.contains("nasi putih") || normalized.contains("nasi goreng") ||
            normalized.contains("nasi uduk") || normalized.contains("nasi kuning") ||
            normalized.contains("beras putih") || normalized.contains("beras merah") ||
            normalized.contains("beras ketan")
        ) {
            return R.drawable.ic_food_rice
        }

        // Banana multi-word phrases
        if (normalized.contains("pisang raja") || normalized.contains("pisang ambon") ||
            normalized.contains("pisang cavendish") || normalized.contains("pisang kepok") ||
            normalized.contains("pisang goreng")
        ) {
            return R.drawable.ic_food_banana
        }

        // Fish multi-word phrases
        if (normalized.contains("ikan lele") || normalized.contains("ikan tongkol") ||
            normalized.contains("ikan nila") || normalized.contains("ikan salmon") ||
            normalized.contains("ikan tuna") || normalized.contains("ikan gurame") ||
            normalized.contains("ikan bandeng") || normalized.contains("ikan kakap") ||
            normalized.contains("ikan teri") || normalized.contains("ikan patin") ||
            normalized.contains("fillet ikan") || normalized.contains("ikan goreng")
        ) {
            return R.drawable.ic_food_fish
        }

        // Spinach / greens multi-word phrases
        if (normalized.contains("sayur bayam") || normalized.contains("bayam hijau") ||
            normalized.contains("bayam merah") || normalized.contains("sawi hijau") ||
            normalized.contains("sawi putih") || normalized.contains("daun singkong") ||
            normalized.contains("daun pepaya")
        ) {
            return R.drawable.ic_food_spinach
        }

        // 2. Discrete token / alias matching (exact word tokens)
        if (tokens.any { it in EGG_TOKENS }) return R.drawable.ic_sticker_egg
        if (tokens.any { it in OIL_TOKENS }) return R.drawable.ic_food_cooking_oil
        if (tokens.any { it in MEATBALL_TOKENS }) return R.drawable.ic_food_meatball
        if (tokens.any { it in FRIED_SNACK_TOKENS }) return R.drawable.ic_food_fried_snack
        if (tokens.any { it in SHRIMP_TOKENS }) return R.drawable.ic_food_shrimp
        if (tokens.any { it in CANNED_FOOD_TOKENS }) return R.drawable.ic_food_canned_food
        if (tokens.any { it in COCONUT_MILK_TOKENS }) return R.drawable.ic_food_coconut_milk
        if (tokens.any { it in BUTTER_TOKENS }) return R.drawable.ic_food_butter
        if (tokens.any { it in WATERMELON_TOKENS }) return R.drawable.ic_food_watermelon
        if (tokens.any { it in AVOCADO_TOKENS }) return R.drawable.ic_food_avocado
        if (tokens.any { it in MUSHROOM_TOKENS }) return R.drawable.ic_food_mushroom
        if (tokens.any { it in STIR_FRY_TOKENS }) return R.drawable.ic_food_stir_fry
        if (tokens.any { it in TAKEOUT_BOX_TOKENS }) return R.drawable.ic_food_takeout_box
        if (tokens.any { it in NOODLES_TOKENS }) return R.drawable.ic_food_noodles
        if (tokens.any { it in BREAD_TOKENS }) return R.drawable.ic_food_bread
        if (tokens.any { it in CHEESE_TOKENS }) return R.drawable.ic_food_cheese
        if (tokens.any { it in POTATO_TOKENS }) return R.drawable.ic_food_potato
        if (tokens.any { it in GREEN_BEANS_TOKENS }) return R.drawable.ic_food_green_beans
        if (tokens.any { it in SHALLOT_TOKENS }) return R.drawable.ic_food_shallot
        if (tokens.any { it in GARLIC_TOKENS }) return R.drawable.ic_food_garlic
        if (tokens.any { it in APPLE_TOKENS }) return R.drawable.ic_food_apple
        if (tokens.any { it in ORANGE_TOKENS }) return R.drawable.ic_food_orange
        if (tokens.any { it in SOUP_TOKENS }) return R.drawable.ic_food_pot_soup
        if (tokens.any { it in TEMPE_TOKENS }) return R.drawable.ic_food_tempe
        if (tokens.any { it in TOFU_TOKENS }) return R.drawable.ic_food_tofu
        if (tokens.any { it in CHICKEN_TOKENS }) return R.drawable.ic_food_chicken
        if (tokens.any { it in BEEF_TOKENS }) return R.drawable.ic_food_beef
        if (tokens.any { it in FISH_TOKENS }) return R.drawable.ic_food_fish
        if (tokens.any { it in SPINACH_TOKENS }) return R.drawable.ic_food_spinach
        if (tokens.any { it in CHILI_TOKENS }) return R.drawable.ic_food_chili
        if (tokens.any { it in RICE_TOKENS }) return R.drawable.ic_food_rice
        if (tokens.any { it in BANANA_TOKENS }) return R.drawable.ic_food_banana
        if (tokens.any { it in MILK_TOKENS }) return R.drawable.ic_food_milk
        if (tokens.any { it in CARROT_TOKENS }) return R.drawable.ic_sticker_carrot
        if (tokens.any { it in TOMATO_TOKENS }) return R.drawable.ic_sticker_tomato

        return null
    }

    @DrawableRes
    fun resolveCategoryFallback(category: FoodCategory): Int {
        return when (category) {
            FoodCategory.VEGETABLES -> R.drawable.ic_sticker_carrot
            FoodCategory.FRUITS -> R.drawable.ic_sticker_tomato
            FoodCategory.FRESH_PROTEIN -> R.drawable.ic_sticker_egg
            FoodCategory.DAIRY -> R.drawable.ic_food_milk
            FoodCategory.STAPLE_SEASONING -> R.drawable.ic_food_rice
            FoodCategory.COOKED_LEFTOVER -> R.drawable.ic_sticker_pot
            FoodCategory.PROCESSED_FOOD -> R.drawable.ic_sticker_fridge
        }
    }

    // Phase 3 Tokens
    private val MEATBALL_TOKENS = setOf("bakso", "baso", "meatball")
    private val FRIED_SNACK_TOKENS = setOf("gorengan", "bakwan", "mendoan")
    private val CANNED_FOOD_TOKENS = setOf("sarden", "kornet")
    private val COCONUT_MILK_TOKENS = setOf("santan")
    private val BUTTER_TOKENS = setOf("mentega", "margarin", "butter")
    private val WATERMELON_TOKENS = setOf("semangka", "watermelon")
    private val AVOCADO_TOKENS = setOf("alpukat", "avocado")
    private val MUSHROOM_TOKENS = setOf("jamur", "mushroom", "enoki", "shiitake")
    private val STIR_FRY_TOKENS = setOf("tumis", "tumisan", "oseng")
    private val TAKEOUT_BOX_TOKENS = setOf("bekal", "bento")

    // Phase 2 Tokens
    private val OIL_TOKENS = setOf("minyak")
    private val SHRIMP_TOKENS = setOf("udang", "lobster", "ebi")
    private val NOODLES_TOKENS = setOf("mi", "mie", "bihun", "kwetiau", "ramen")
    private val BREAD_TOKENS = setOf("roti", "toast")
    private val CHEESE_TOKENS = setOf("keju", "cheddar", "mozzarella")
    private val POTATO_TOKENS = setOf("kentang", "potato")
    private val GREEN_BEANS_TOKENS = setOf("buncis")
    private val SHALLOT_TOKENS = setOf("shallot", "bombay", "bombai", "bawang")
    private val GARLIC_TOKENS = setOf("garlic")
    private val APPLE_TOKENS = setOf("apel", "apple")
    private val ORANGE_TOKENS = setOf("jeruk", "lemon", "orange")
    private val SOUP_TOKENS = setOf("sup", "sop", "soto", "rawon", "gulai", "kari")

    // Phase 1 Tokens
    private val TEMPE_TOKENS = setOf("tempe", "tempeh")
    private val TOFU_TOKENS = setOf("tahu", "tofu")
    private val CHICKEN_TOKENS = setOf("ayam")
    private val BEEF_TOKENS = setOf("sapi")
    private val FISH_TOKENS = setOf("ikan", "lele", "tongkol", "nila", "salmon", "tuna", "gurame", "bandeng", "patin", "kakap", "teri")
    private val SPINACH_TOKENS = setOf("bayam", "kangkung", "sawi", "pakcoy", "pokchoy", "selada")
    private val CHILI_TOKENS = setOf("cabai", "cabe", "lombok")
    private val RICE_TOKENS = setOf("nasi", "beras")
    private val BANANA_TOKENS = setOf("pisang")
    private val MILK_TOKENS = setOf("susu")
    private val EGG_TOKENS = setOf("telur", "telor")
    private val CARROT_TOKENS = setOf("wortel")
    private val TOMATO_TOKENS = setOf("tomat")
}
