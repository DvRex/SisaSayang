package com.sisasayang.app.ui.components

import com.sisasayang.app.R
import com.sisasayang.app.domain.model.FoodCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class FoodIllustrationResolverTest {

    @Test
    fun `resolves exact single tokens correctly for all phases`() {
        // Phase 1 illustrations
        assertEquals(R.drawable.ic_food_tempe, FoodIllustrationResolver.resolve("tempe", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_tofu, FoodIllustrationResolver.resolve("tahu", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_chicken, FoodIllustrationResolver.resolve("ayam", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_beef, FoodIllustrationResolver.resolve("sapi", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_fish, FoodIllustrationResolver.resolve("ikan", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_spinach, FoodIllustrationResolver.resolve("bayam", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_chili, FoodIllustrationResolver.resolve("cabai", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_rice, FoodIllustrationResolver.resolve("nasi", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_banana, FoodIllustrationResolver.resolve("pisang", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_milk, FoodIllustrationResolver.resolve("susu", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_sticker_egg, FoodIllustrationResolver.resolve("telur", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_sticker_carrot, FoodIllustrationResolver.resolve("wortel", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_sticker_tomato, FoodIllustrationResolver.resolve("tomat", FoodCategory.FRUITS))

        // Phase 2 illustrations
        assertEquals(R.drawable.ic_food_shallot, FoodIllustrationResolver.resolve("shallot", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_garlic, FoodIllustrationResolver.resolve("garlic", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_potato, FoodIllustrationResolver.resolve("kentang", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_green_beans, FoodIllustrationResolver.resolve("buncis", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_noodles, FoodIllustrationResolver.resolve("mie", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_bread, FoodIllustrationResolver.resolve("roti", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_cooking_oil, FoodIllustrationResolver.resolve("minyak", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_cheese, FoodIllustrationResolver.resolve("keju", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_apple, FoodIllustrationResolver.resolve("apel", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_orange, FoodIllustrationResolver.resolve("jeruk", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_shrimp, FoodIllustrationResolver.resolve("udang", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_pot_soup, FoodIllustrationResolver.resolve("sop", FoodCategory.COOKED_LEFTOVER))

        // Phase 3 illustrations
        assertEquals(R.drawable.ic_food_mushroom, FoodIllustrationResolver.resolve("jamur", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_avocado, FoodIllustrationResolver.resolve("alpukat", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_watermelon, FoodIllustrationResolver.resolve("semangka", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_butter, FoodIllustrationResolver.resolve("mentega", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_coconut_milk, FoodIllustrationResolver.resolve("santan", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_canned_food, FoodIllustrationResolver.resolve("sarden", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_meatball, FoodIllustrationResolver.resolve("bakso", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_stir_fry, FoodIllustrationResolver.resolve("tumisan", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_fried_snack, FoodIllustrationResolver.resolve("gorengan", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_takeout_box, FoodIllustrationResolver.resolve("bento", FoodCategory.COOKED_LEFTOVER))
    }

    @Test
    fun `resolves multi-word phrases with high precedence`() {
        // Phase 1 phrases
        assertEquals(R.drawable.ic_food_beef, FoodIllustrationResolver.resolve("Daging Sapi Giling", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_beef, FoodIllustrationResolver.resolve("Kornet Sapi", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_chicken, FoodIllustrationResolver.resolve("Ayam Fillet Dada", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_chicken, FoodIllustrationResolver.resolve("Paha Ayam Potong", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_chili, FoodIllustrationResolver.resolve("Cabai Rawit Merah", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_milk, FoodIllustrationResolver.resolve("Susu UHT Cokelat", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_rice, FoodIllustrationResolver.resolve("Beras Merah Organik", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_rice, FoodIllustrationResolver.resolve("Nasi Goreng Kampung", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_banana, FoodIllustrationResolver.resolve("Pisang Cavendish Manis", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_tempe, FoodIllustrationResolver.resolve("Tempe Mendoan Hangat", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_tofu, FoodIllustrationResolver.resolve("Tahu Sutra Lembut", FoodCategory.FRESH_PROTEIN))

        // Phase 2 phrases
        assertEquals(R.drawable.ic_food_shallot, FoodIllustrationResolver.resolve("bawang merah brebes", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_shallot, FoodIllustrationResolver.resolve("Bawang Bombay Manis", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_garlic, FoodIllustrationResolver.resolve("Bawang Putih Kating", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_green_beans, FoodIllustrationResolver.resolve("Kacang Panjang Segar", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_green_beans, FoodIllustrationResolver.resolve("Tumis Buncis Jagung", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_noodles, FoodIllustrationResolver.resolve("Mi Instan Goreng", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_noodles, FoodIllustrationResolver.resolve("Mie Instan Kuah Soto", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_bread, FoodIllustrationResolver.resolve("Roti Tawar Gandum", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_cooking_oil, FoodIllustrationResolver.resolve("Minyak Goreng Sawit", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_cooking_oil, FoodIllustrationResolver.resolve("Minyak Sayur Kelapa", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_cheese, FoodIllustrationResolver.resolve("Keju Cheddar Kraft", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_cheese, FoodIllustrationResolver.resolve("Keju Mozzarella Parut", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_apple, FoodIllustrationResolver.resolve("Apel Fuji Manis", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_apple, FoodIllustrationResolver.resolve("Apel Malang Segar", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_orange, FoodIllustrationResolver.resolve("Jeruk Nipis Peras", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_orange, FoodIllustrationResolver.resolve("Jeruk Mandarin Manis", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_shrimp, FoodIllustrationResolver.resolve("Udang Balado Pedas", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_pot_soup, FoodIllustrationResolver.resolve("Sayur Sop Bening", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_pot_soup, FoodIllustrationResolver.resolve("Soto Ayam Lamongan", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_pot_soup, FoodIllustrationResolver.resolve("Makanan Matang", FoodCategory.COOKED_LEFTOVER))

        // Phase 3 phrases
        assertEquals(R.drawable.ic_food_mushroom, FoodIllustrationResolver.resolve("Jamur Tiram Putih", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_mushroom, FoodIllustrationResolver.resolve("Jamur Enoki Segar", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_avocado, FoodIllustrationResolver.resolve("Alpukat Mentega Super", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_avocado, FoodIllustrationResolver.resolve("Jus Alpukat Cokelat", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_watermelon, FoodIllustrationResolver.resolve("Semangka Merah Manis", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_watermelon, FoodIllustrationResolver.resolve("Semangka Non Biji", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_butter, FoodIllustrationResolver.resolve("Margarin Blue Band", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_butter, FoodIllustrationResolver.resolve("Butter Unsalted Anchor", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_coconut_milk, FoodIllustrationResolver.resolve("Santan Kelapa Murni", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_coconut_milk, FoodIllustrationResolver.resolve("Santan Kara Cair", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_canned_food, FoodIllustrationResolver.resolve("Makanan Kaleng Siap Saji", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_canned_food, FoodIllustrationResolver.resolve("Ikan Sarden Kaleng", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_meatball, FoodIllustrationResolver.resolve("Bakso Sapi Urat", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_meatball, FoodIllustrationResolver.resolve("Bakso Ayam Kuah", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_stir_fry, FoodIllustrationResolver.resolve("Tumisan Sayur Hijau", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_stir_fry, FoodIllustrationResolver.resolve("Oseng Tempe Pedas", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_fried_snack, FoodIllustrationResolver.resolve("Bakwan Jagung Manis", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_fried_snack, FoodIllustrationResolver.resolve("Tahu Isi Goreng", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_takeout_box, FoodIllustrationResolver.resolve("Kotak Bekal Makan Siang", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_takeout_box, FoodIllustrationResolver.resolve("Meal Prep Mingguan", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_takeout_box, FoodIllustrationResolver.resolve("Wadah Makanan Kulkas", FoodCategory.COOKED_LEFTOVER))
    }

    @Test
    fun `resolves aliases and colloquial names`() {
        // Tofu / tempe aliases
        assertEquals(R.drawable.ic_food_tofu, FoodIllustrationResolver.resolve("tofu", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_tempe, FoodIllustrationResolver.resolve("tempeh", FoodCategory.FRESH_PROTEIN))

        // Chili aliases
        assertEquals(R.drawable.ic_food_chili, FoodIllustrationResolver.resolve("cabe keriting", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_chili, FoodIllustrationResolver.resolve("lombok ijo", FoodCategory.VEGETABLES))

        // Fish aliases
        assertEquals(R.drawable.ic_food_fish, FoodIllustrationResolver.resolve("ikan lele segar", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_fish, FoodIllustrationResolver.resolve("ikan tongkol balado", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_fish, FoodIllustrationResolver.resolve("salmon sashimi", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_fish, FoodIllustrationResolver.resolve("gurame bakar", FoodCategory.COOKED_LEFTOVER))

        // Leafy green aliases
        assertEquals(R.drawable.ic_food_spinach, FoodIllustrationResolver.resolve("kangkung", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_spinach, FoodIllustrationResolver.resolve("sawi sendok", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_spinach, FoodIllustrationResolver.resolve("pakcoy segar", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_spinach, FoodIllustrationResolver.resolve("selada", FoodCategory.VEGETABLES))

        // Rice / staple aliases
        assertEquals(R.drawable.ic_food_rice, FoodIllustrationResolver.resolve("beras pulen", FoodCategory.STAPLE_SEASONING))

        // Egg alias
        assertEquals(R.drawable.ic_sticker_egg, FoodIllustrationResolver.resolve("telor ayam", FoodCategory.FRESH_PROTEIN))

        // Phase 2 aliases
        assertEquals(R.drawable.ic_food_noodles, FoodIllustrationResolver.resolve("bihun", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_noodles, FoodIllustrationResolver.resolve("kwetiau", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_cheese, FoodIllustrationResolver.resolve("cheddar", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_cheese, FoodIllustrationResolver.resolve("mozzarella", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_pot_soup, FoodIllustrationResolver.resolve("rawon daging", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_pot_soup, FoodIllustrationResolver.resolve("sup", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_pot_soup, FoodIllustrationResolver.resolve("soto", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_orange, FoodIllustrationResolver.resolve("lemon segar", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_shallot, FoodIllustrationResolver.resolve("bombay", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_shrimp, FoodIllustrationResolver.resolve("ebi kering", FoodCategory.STAPLE_SEASONING))

        // Phase 3 aliases (Indonesian and English)
        assertEquals(R.drawable.ic_food_mushroom, FoodIllustrationResolver.resolve("mushroom", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_mushroom, FoodIllustrationResolver.resolve("enoki", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_avocado, FoodIllustrationResolver.resolve("avocado", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_watermelon, FoodIllustrationResolver.resolve("watermelon", FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_food_butter, FoodIllustrationResolver.resolve("butter", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_butter, FoodIllustrationResolver.resolve("margarin", FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_meatball, FoodIllustrationResolver.resolve("meatball", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_meatball, FoodIllustrationResolver.resolve("baso", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_stir_fry, FoodIllustrationResolver.resolve("tumis", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_stir_fry, FoodIllustrationResolver.resolve("oseng", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_fried_snack, FoodIllustrationResolver.resolve("bakwan", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_fried_snack, FoodIllustrationResolver.resolve("mendoan", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_takeout_box, FoodIllustrationResolver.resolve("bekal", FoodCategory.COOKED_LEFTOVER))
    }

    @Test
    fun `disambiguates tricky Indonesian food combinations without false positives`() {
        // "bayam" must NEVER match "ayam" (substring collision)
        assertEquals(R.drawable.ic_food_spinach, FoodIllustrationResolver.resolve("Sayur Bayam Jagung", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_spinach, FoodIllustrationResolver.resolve("bayam", FoodCategory.VEGETABLES))

        // "telur mata sapi" must resolve to egg, not beef!
        assertEquals(R.drawable.ic_sticker_egg, FoodIllustrationResolver.resolve("Telur Mata Sapi", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_sticker_egg, FoodIllustrationResolver.resolve("Telor Ceplok", FoodCategory.COOKED_LEFTOVER))

        // "minyak goreng" must map to cooking oil, NOT fried snacks
        assertEquals(R.drawable.ic_food_cooking_oil, FoodIllustrationResolver.resolve("Minyak Goreng Sawit", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_cooking_oil, FoodIllustrationResolver.resolve("Minyak Sayur", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_cooking_oil, FoodIllustrationResolver.resolve("Minyak Goreng", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_fried_snack, FoodIllustrationResolver.resolve("Gorengan", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_banana, FoodIllustrationResolver.resolve("Pisang Goreng", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_tempe, FoodIllustrationResolver.resolve("Tempe Goreng Tepung", FoodCategory.COOKED_LEFTOVER))

        // "tahu isi" versus plain "tahu"
        assertEquals(R.drawable.ic_food_fried_snack, FoodIllustrationResolver.resolve("Tahu Isi", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_tofu, FoodIllustrationResolver.resolve("Tahu", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_tofu, FoodIllustrationResolver.resolve("Tahu Putih", FoodCategory.FRESH_PROTEIN))

        // "kornet sapi" (beef) versus general canned food ("kornet", "sarden", "makanan kaleng")
        assertEquals(R.drawable.ic_food_beef, FoodIllustrationResolver.resolve("Kornet Sapi", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_canned_food, FoodIllustrationResolver.resolve("Kornet", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_canned_food, FoodIllustrationResolver.resolve("Kornet Ayam", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_canned_food, FoodIllustrationResolver.resolve("Sarden Kaleng", FoodCategory.PROCESSED_FOOD))
        assertEquals(R.drawable.ic_food_canned_food, FoodIllustrationResolver.resolve("Makanan Kaleng", FoodCategory.PROCESSED_FOOD))

        // "bakso sapi" & "bakso ayam" must map to meatball, not plain beef or chicken!
        assertEquals(R.drawable.ic_food_meatball, FoodIllustrationResolver.resolve("Bakso Sapi", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_meatball, FoodIllustrationResolver.resolve("Bakso Ayam", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_meatball, FoodIllustrationResolver.resolve("Bakso", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_beef, FoodIllustrationResolver.resolve("Daging Sapi", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_chicken, FoodIllustrationResolver.resolve("Daging Ayam", FoodCategory.FRESH_PROTEIN))

        // "tumis buncis" (green beans) versus general stir-fry
        assertEquals(R.drawable.ic_food_green_beans, FoodIllustrationResolver.resolve("Tumis Buncis", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_stir_fry, FoodIllustrationResolver.resolve("Tumisan Sayur", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_stir_fry, FoodIllustrationResolver.resolve("Oseng-Oseng", FoodCategory.COOKED_LEFTOVER))

        // "udang" must map to shrimp, NOT fish!
        assertEquals(R.drawable.ic_food_shrimp, FoodIllustrationResolver.resolve("Udang Windu", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_fish, FoodIllustrationResolver.resolve("Ikan Gurame", FoodCategory.FRESH_PROTEIN))

        // "bawang merah" vs "bawang putih"
        assertEquals(R.drawable.ic_food_shallot, FoodIllustrationResolver.resolve("Bawang Merah", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_garlic, FoodIllustrationResolver.resolve("Bawang Putih", FoodCategory.STAPLE_SEASONING))

        // "kacang panjang" vs generic vegetables
        assertEquals(R.drawable.ic_food_green_beans, FoodIllustrationResolver.resolve("Kacang Panjang", FoodCategory.VEGETABLES))

        // "sayur sop" must map to pot soup, NOT leafy greens or carrot
        assertEquals(R.drawable.ic_food_pot_soup, FoodIllustrationResolver.resolve("Sayur Sop", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_pot_soup, FoodIllustrationResolver.resolve("Sup Ayam", FoodCategory.COOKED_LEFTOVER))
    }

    @Test
    fun `handles normalization, punctuation, and extra whitespace`() {
        assertEquals(R.drawable.ic_food_chicken, FoodIllustrationResolver.resolve("  --- AYAM (Fillet) !!! ", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_beef, FoodIllustrationResolver.resolve("DAGING   SAPI\nCINCANG", FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_chili, FoodIllustrationResolver.resolve("Cabe-Rawit...", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_food_shallot, FoodIllustrationResolver.resolve("  bawang-merah! ", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_cooking_oil, FoodIllustrationResolver.resolve("Minyak_Goreng (2 Liter)", FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_food_meatball, FoodIllustrationResolver.resolve("   --- Bakso-Sapi (Super) !!! ", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_fried_snack, FoodIllustrationResolver.resolve("Tahu_Isi / Gorengan", FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_food_mushroom, FoodIllustrationResolver.resolve("Jamur - Tiram (Fresh)", FoodCategory.VEGETABLES))
    }

    @Test
    fun `falls back to category when name is null or blank or unmatched`() {
        assertEquals(R.drawable.ic_sticker_carrot, FoodIllustrationResolver.resolve(null, FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_sticker_carrot, FoodIllustrationResolver.resolve("", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_sticker_carrot, FoodIllustrationResolver.resolve("   ", FoodCategory.VEGETABLES))

        assertEquals(R.drawable.ic_sticker_tomato, FoodIllustrationResolver.resolve(null, FoodCategory.FRUITS))
        assertEquals(R.drawable.ic_sticker_egg, FoodIllustrationResolver.resolve(null, FoodCategory.FRESH_PROTEIN))
        assertEquals(R.drawable.ic_food_milk, FoodIllustrationResolver.resolve(null, FoodCategory.DAIRY))
        assertEquals(R.drawable.ic_food_rice, FoodIllustrationResolver.resolve(null, FoodCategory.STAPLE_SEASONING))
        assertEquals(R.drawable.ic_sticker_pot, FoodIllustrationResolver.resolve(null, FoodCategory.COOKED_LEFTOVER))
        assertEquals(R.drawable.ic_sticker_fridge, FoodIllustrationResolver.resolve(null, FoodCategory.PROCESSED_FOOD))

        // Unmatched name falls back to its category
        assertEquals(R.drawable.ic_sticker_carrot, FoodIllustrationResolver.resolve("rebung", FoodCategory.VEGETABLES))
        assertEquals(R.drawable.ic_sticker_tomato, FoodIllustrationResolver.resolve("mangga", FoodCategory.FRUITS))
    }
}
