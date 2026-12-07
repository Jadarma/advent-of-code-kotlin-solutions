package aockt.util.validation

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

/**
 * Some puzzles cannot be solved on the general case, but rather depend on reverse engineering specially crafted inputs.
 * This exception is thrown when validation of those assumptions fails.
 *
 * *NOTE: This does not mean the input is necessarily invalid, or the solution is necessarily wrong, just that they are
 * incompatible with one another.*
 */
class AssumptionFailedException(assumption: String) : IllegalStateException("Assumption failed: $assumption")

/** Throws an [AssumptionFailedException] with the result of calling [lazyMessage] if the [value] is false. */
@OptIn(ExperimentalContracts::class)
inline fun assume(value: Boolean, lazyMessage: () -> String) {
    contract {
        returns() implies value
    }
    if (!value) throw AssumptionFailedException(lazyMessage())
}
