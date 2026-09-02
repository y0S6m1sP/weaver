package com.rocky.weaver.core.network.model

import java.time.Instant

data class NvdCveItem(
    val id: String,
    val published: Instant?,
    val lastModified: Instant?
)
