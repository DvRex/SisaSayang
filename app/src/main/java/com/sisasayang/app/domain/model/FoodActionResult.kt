package com.sisasayang.app.domain.model

/**
 * Result wrapper for food action operations (consumption, waste, donation, rescue).
 * Provides explicit, type-safe failure reasons for validation errors, missing records,
 * and database transaction issues.
 */
sealed class FoodActionResult {

    data class Success(
        val action: FoodAction,
        val updatedFood: FoodItem
    ) : FoodActionResult()

    sealed class Failure(val message: String) : FoodActionResult() {

        data class FoodNotFound(val foodId: Long) :
            Failure("Bahan makanan dengan ID $foodId tidak ditemukan.")

        data class FoodAlreadyArchived(val foodId: Long) :
            Failure("Bahan makanan dengan ID $foodId sudah diarsip atau stoknya telah habis.")

        data class InvalidQuantity(
            val requestedQuantity: Double,
            val availableQuantity: Double,
            val reason: String
        ) : Failure(reason)

        data class DatabaseError(val causeException: Throwable) :
            Failure("Gagal memproses transaksi aksi makanan: ${causeException.localizedMessage ?: causeException.javaClass.simpleName}")
    }

    val isSuccess: Boolean
        get() = this is Success

    val isFailure: Boolean
        get() = this is Failure

    fun getOrNull(): FoodAction? = (this as? Success)?.action
}
