package io.github.mobdev

enum class SpecialAction(
    val symbol: Char
) {
    DOT('.'),
    CLEAR('C'),
    BACKSPACE('<'),
    SIGN('~'),
    EQUALS('=')
}
