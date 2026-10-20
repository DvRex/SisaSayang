package com.sisasayang.app.domain.model

/**
 * Deduction payload for a single ingredient when executing a Rescue Meal recipe.
 */
data class RecipeExecutionDeduction(
    val foodId: Long,
    val quantity: Double
)

/**
 * Result of a recipe execution transaction.
 * Follows atomic transaction principles: either all ingredient deductions succeed
 * and get recorded as RESCUED actions, or the transaction is rolled back completely.
 */
sealed class RecipeExecutionResult {

    data class Success(
        val recipeName: String,
        val executedActions: List<FoodAction>,
        val updatedFoods: List<FoodItem>,
        val totalSavedValue: Long
    ) : RecipeExecutionResult()

    sealed class Failure(val message: String) : RecipeExecutionResult() {

        data class EmptyDeductions(
            val reason: String = "Tidak ada bahan makanan yang dipilih untuk dimasak."
        ) : Failure(reason)

        data class FoodNotFound(val foodId: Long) :
            Failure("Bahan makanan dengan ID $foodId tidak ditemukan.")

        data class FoodAlreadyArchived(val foodId: Long, val foodName: String) :
            Failure("Bahan makanan '$foodName' sudah diarsip atau stoknya telah habis.")

        data class InvalidQuantity(
            val foodName: String,
            val requestedQuantity: Double,
            val availableQuantity: Double,
            val reason: String
        ) : Failure(reason)

        data class DatabaseError(val causeException: Throwable) :
            Failure("Gagal memproses transaksi penyelamatan resep: ${causeException.localizedMessage ?: causeException.javaClass.simpleName}")
    }

    val isSuccess: Boolean
        get() = this is Success

    val isFailure: Boolean
        get() = this is Failure
}
