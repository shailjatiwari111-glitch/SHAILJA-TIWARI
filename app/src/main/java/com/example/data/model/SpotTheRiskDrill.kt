package com.example.data.model

/**
 * Data model for a "Spot the Risk" contract review drill.
 *
 * To add new drills easily, append another [SpotTheRiskDrill] entry to
 * [com.example.data.datasource.SpotTheRiskSeed.contractDrills].
 */
data class SpotTheRiskDrill(
  val id: String,
  val title: String,
  val topic: LegalCategory = LegalCategory.CONTRACT_LAW,
  val scenario: String,
  /**
   * Short contract clause split into 3-4 tappable phrases.
   * Joining these segments with spaces forms the complete clause.
   */
  val clauseSegments: List<String>,
  /**
   * 0-based index in [clauseSegments] identifying the risky phrase.
   */
  val riskySegmentIndex: Int,
  /**
   * Exactly 3 rewrite choices for the risky clause.
   */
  val rewriteOptions: List<String>,
  /**
   * 0-based index in [rewriteOptions] for the safest, legally balanced rewrite.
   */
  val saferRewriteIndex: Int,
  /**
   * Concise 2-line legal explanation shown after selecting a rewrite.
   */
  val explanation: String
)
