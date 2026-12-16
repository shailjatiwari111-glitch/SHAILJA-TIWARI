package com.example.data.model

import com.example.ui.theme.AppLanguage

data class CaseNote(
  val name: String,
  val year: Int,
  val bench: String? = null,
  val citation: String? = null,
  val ratio: String,
  val ratioHi: String? = null
) {
  fun localizedRatio(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !ratioHi.isNullOrBlank()) ratioHi else ratio
}

data class SourceRef(
  val label: String,
  val reference: String,
  val url: String? = null,
  val labelHi: String? = null,
  val referenceHi: String? = null
) {
  fun localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !labelHi.isNullOrBlank()) labelHi else label

  fun localizedReference(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !referenceHi.isNullOrBlank()) referenceHi else reference
}

data class LessonBrief(
  val lessonId: String,
  val headline: String,
  val keyPoints: List<String>,
  val example: String? = null,
  val docPeek: String? = null,
  val whatItMeansForYou: String? = null,
  val keyWord: String? = null,
  val provisions: List<String> = emptyList(),
  val cases: List<CaseNote> = emptyList(),
  val commonTraps: List<String> = emptyList(),
  val memoryHook: String? = null,
  val sources: List<SourceRef>,
  val verifiedDate: String,
  val headlineHi: String? = null,
  val keyPointsHi: List<String>? = null,
  val exampleHi: String? = null,
  val docPeekHi: String? = null,
  val whatItMeansForYouHi: String? = null,
  val keyWordHi: String? = null,
  val provisionsHi: List<String>? = null,
  val commonTrapsHi: List<String>? = null,
  val memoryHookHi: String? = null
) {
  fun hasHindiTranslation(): Boolean = !headlineHi.isNullOrBlank()

  fun localizedHeadline(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && !headlineHi.isNullOrBlank()) headlineHi else headline

  fun localizedKeyPoints(language: AppLanguage): List<String> =
    if (language == AppLanguage.HINDI && !keyPointsHi.isNullOrEmpty()) keyPointsHi else keyPoints

  fun localizedExample(language: AppLanguage): String? =
    if (language == AppLanguage.HINDI && !exampleHi.isNullOrBlank()) exampleHi else example

  fun localizedDocPeek(language: AppLanguage): String? =
    if (language == AppLanguage.HINDI && !docPeekHi.isNullOrBlank()) docPeekHi else docPeek

  fun localizedWhatItMeansForYou(language: AppLanguage): String? =
    if (language == AppLanguage.HINDI && !whatItMeansForYouHi.isNullOrBlank()) {
      whatItMeansForYouHi
    } else {
      whatItMeansForYou
    }

  fun localizedKeyWord(language: AppLanguage): String? =
    if (language == AppLanguage.HINDI && !keyWordHi.isNullOrBlank()) keyWordHi else keyWord

  fun localizedProvisions(language: AppLanguage): List<String> =
    if (language == AppLanguage.HINDI && !provisionsHi.isNullOrEmpty()) provisionsHi else provisions

  fun localizedCommonTraps(language: AppLanguage): List<String> =
    if (language == AppLanguage.HINDI && !commonTrapsHi.isNullOrEmpty()) commonTrapsHi else commonTraps

  fun localizedMemoryHook(language: AppLanguage): String? =
    if (language == AppLanguage.HINDI && !memoryHookHi.isNullOrBlank()) memoryHookHi else memoryHook
}
