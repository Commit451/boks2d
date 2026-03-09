package io.github.joaomcl.boks2d.collision

import io.github.joaomcl.boks2d.B2_DEFAULT_CATEGORY_BITS
import io.github.joaomcl.boks2d.B2_DEFAULT_MASK_BITS

/**
 * Filter for world queries (raycasts, overlap tests, etc.).
 *
 * Works similarly to shape filters: a query will only detect shapes
 * where (query.maskBits & shape.categoryBits) != 0.
 *
 * @param categoryBits The collision category bits of this query
 * @param maskBits The collision mask bits (which categories to detect)
 */
data class QueryFilter(
    val categoryBits: ULong = B2_DEFAULT_CATEGORY_BITS,
    val maskBits: ULong = B2_DEFAULT_MASK_BITS
) {
    companion object {
        /** Default filter that detects all shapes */
        val Default = QueryFilter()
    }
}
