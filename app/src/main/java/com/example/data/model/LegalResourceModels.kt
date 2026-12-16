package com.example.data.model

/**
 * Authentic Legal Knowledge & Courtroom Practice Models
 * Real statutory references, landmark Supreme Court precedent digests,
 * and professional legal drafting templates.
 */

data class LandmarkJudgment(
  val id: String,
  val caseTitle: String,
  val citation: String,
  val year: Int,
  val bench: String,
  val coreSubject: String,
  val factsSummary: String,
  val ratioDecidendi: String,
  val keyStatutes: List<String>,
  val significance: String
)

data class BnsIpcMapping(
  val subject: String,
  val bnsSection: String,
  val bnsTitle: String,
  val ipcSection: String,
  val ipcTitle: String,
  val punishment: String,
  val keyChangeNote: String
)

data class DraftingTemplate(
  val id: String,
  val title: String,
  val category: String,
  val statutoryProvision: String,
  val courtLevel: String,
  val description: String,
  val fullDraftContent: String
)

data class RapidFireSessionResult(
  val totalAnswered: Int,
  val correctCount: Int,
  val pointsEarned: Int,
  val accuracyPercent: Int,
  val timeSeconds: Int = 60
)
