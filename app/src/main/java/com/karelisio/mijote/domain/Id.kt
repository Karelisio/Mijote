package com.karelisio.mijote.domain

import java.util.UUID

/** A random v4 UUID in lower case, the id format of v1 (`crypto.randomUUID()`). */
fun newId(): String = UUID.randomUUID().toString()
