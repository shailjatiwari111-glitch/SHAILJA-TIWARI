package com.example.data.model

/**
 * Free Study Packs (100% Free & Open Access)
 * All real-money checkout, payment methods, transaction receipts,
 * and subscription models have been completely removed.
 */
data class ExamPack(
  val id: String,
  val title: String,
  val description: String,
  val iconEmoji: String,
  val questionCount: Int,
  val isUnlocked: Boolean = true
)
