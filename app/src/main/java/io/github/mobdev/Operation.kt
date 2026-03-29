package io.github.mobdev

enum class Operation(
    val symbol: Char
) {
    ADD('+'),
    SUBTRACT('-'),
    MULTIPLY('*'),
    DIVIDE('/');

    companion object {
        fun fromChar(symbol: Char): Operation? =
            entries.find { it.symbol == symbol }
    }
}
