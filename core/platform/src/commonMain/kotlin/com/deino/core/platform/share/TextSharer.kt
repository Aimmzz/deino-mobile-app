package com.deino.core.platform.share

/** Salin teks ke clipboard dan buka lembar bagikan milik sistem. */
interface TextSharer {
    fun copy(text: String)

    fun share(text: String)
}
