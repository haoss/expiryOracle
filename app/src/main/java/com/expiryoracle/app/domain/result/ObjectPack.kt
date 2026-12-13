package com.expiryoracle.app.domain.result

/**
 * What the user says they are scanning. Chosen by hand: nothing is recognised
 * in the frame. A pack only swaps the explanation and conclusion texts.
 */
enum class ObjectPack(val isFree: Boolean) {
    NONE(isFree = true),
    CAT(isFree = false),
    KETTLE(isFree = true),
    CHAIR(isFree = false),
    SANDWICH(isFree = false),
    REMOTE(isFree = false)
}
