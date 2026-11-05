package com.example.tiltiq.domain.model.enums

/**
 * Phone rests screen-out on the guesser's forehead. Four physical tilts drive the round:
 * tilt up = correct, tilt down = wrong, tilt left = skip/pass, tilt right = near-hit.
 */
enum class TiltGesture {
    CORRECT,
    WRONG,
    SKIP,
    NEAR_HIT
}
