package io.github.mobdev.util

import io.github.mobdev.constants.ApiConstants

object ImageUrlFactory {
    fun fullImageUrl(path: String) = "${ApiConstants.BASE_URL}img/$path"

    fun thumbUrl(path: String) = "${ApiConstants.BASE_URL}thumb/$path"
}
