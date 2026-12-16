package com.example.data.model

/**
 * Single source of truth for XP level thresholds and progress math.
 * Thresholds match LegalRepository.calculateLevel:
 * Level 1: 0..99
 * Level 2: 100..249
 * Level 3: 250..449
 * Level 4: 450..699
 * Level 5: 700..999
 * Level 6 (Max): 1000+
 */
object LevelCurve {

  val thresholds: IntArray = intArrayOf(0, 100, 250, 450, 700, 1000)
  const val MAX_LEVEL: Int = 6

  fun levelFor(points: Int): Int {
    val safe = points.coerceAtLeast(0)
    return when {
      safe < thresholds[1] -> 1
      safe < thresholds[2] -> 2
      safe < thresholds[3] -> 3
      safe < thresholds[4] -> 4
      safe < thresholds[5] -> 5
      else -> MAX_LEVEL
    }
  }

  fun isMax(points: Int): Boolean = points.coerceAtLeast(0) >= thresholds[MAX_LEVEL - 1]

  fun xpIntoLevel(points: Int): Int {
    val safe = points.coerceAtLeast(0)
    val level = levelFor(safe)
    val floor = thresholds[level - 1]
    return (safe - floor).coerceAtLeast(0)
  }

  fun xpForLevel(points: Int): Int {
    val level = levelFor(points)
    if (level >= MAX_LEVEL) return 0
    return thresholds[level] - thresholds[level - 1]
  }

  fun xpToNext(points: Int): Int {
    val safe = points.coerceAtLeast(0)
    val level = levelFor(safe)
    if (level >= MAX_LEVEL) return 0
    return (thresholds[level] - safe).coerceAtLeast(0)
  }

  fun progress(points: Int): Float {
    val safe = points.coerceAtLeast(0)
    if (isMax(safe)) return 1f
    val span = xpForLevel(safe)
    if (span <= 0) return 1f
    return (xpIntoLevel(safe).toFloat() / span.toFloat()).coerceIn(0f, 1f)
  }
}
