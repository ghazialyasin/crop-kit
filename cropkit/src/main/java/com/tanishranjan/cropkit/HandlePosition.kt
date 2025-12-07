package com.tanishranjan.cropkit

/**
 * Represents the position of a drag handle on the crop rectangle.
 * Used for identifying which handle the user is interacting with
 * when building custom crop views.
 */
enum class HandlePosition {
    /**
     * The top-left corner handle.
     */
    TOP_LEFT,

    /**
     * The top-right corner handle.
     */
    TOP_RIGHT,

    /**
     * The bottom-left corner handle.
     */
    BOTTOM_LEFT,

    /**
     * The bottom-right corner handle.
     */
    BOTTOM_RIGHT,

    /**
     * The top edge handle (center of top edge).
     */
    TOP,

    /**
     * The bottom edge handle (center of bottom edge).
     */
    BOTTOM,

    /**
     * The left edge handle (center of left edge).
     */
    LEFT,

    /**
     * The right edge handle (center of right edge).
     */
    RIGHT;

    /**
     * Whether this handle is a corner handle.
     */
    val isCorner: Boolean
        get() = this in listOf(TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT)

    /**
     * Whether this handle is an edge handle.
     */
    val isEdge: Boolean
        get() = this in listOf(TOP, BOTTOM, LEFT, RIGHT)

    /**
     * Whether this handle affects the horizontal position/size of the crop rectangle.
     */
    val affectsHorizontal: Boolean
        get() = this in listOf(TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, LEFT, RIGHT)

    /**
     * Whether this handle affects the vertical position/size of the crop rectangle.
     */
    val affectsVertical: Boolean
        get() = this in listOf(TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, TOP, BOTTOM)
}
