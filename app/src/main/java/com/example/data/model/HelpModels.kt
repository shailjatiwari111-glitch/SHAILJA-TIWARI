package com.example.data.model

import com.example.ui.theme.AppLanguage

enum class HelpGroup(val title: String, val titleHi: String) {
  EMERGENCY("Emergency", "आपातकाल"),
  CRIME_AND_SAFETY("Crime & safety", "अपराध और सुरक्षा"),
  LEGAL_AND_CONSUMER("Legal & consumer", "निःशुल्क विधिक सहायता और उपभोक्ता"),
  SUPPORT("Support", "सहायता और परामर्श");

  fun localizedTitle(language: AppLanguage): String =
    if (language == AppLanguage.HINDI) titleHi else title
}

enum class HelpCategory(val title: String, val titleHi: String, val group: HelpGroup) {
  EMERGENCY("Emergency", "आपातकाल", HelpGroup.EMERGENCY),
  CYBER("Cyber crime", "साइबर अपराध", HelpGroup.CRIME_AND_SAFETY),
  WOMEN("Women", "महिला सुरक्षा", HelpGroup.CRIME_AND_SAFETY),
  CHILDREN("Children", "बाल सुरक्षा", HelpGroup.CRIME_AND_SAFETY),
  NARCOTICS("Narcotics", "नशा निरोधक", HelpGroup.CRIME_AND_SAFETY),
  LEGAL_AID("Legal aid", "निःशुल्क विधिक सहायता", HelpGroup.LEGAL_AND_CONSUMER),
  CONSUMER("Consumer", "उपभोक्ता सहायता", HelpGroup.LEGAL_AND_CONSUMER),
  MENTAL_HEALTH("Mental health", "मानसिक स्वास्थ्य", HelpGroup.SUPPORT),
  SENIORS("Senior citizens", "वरिष्ठ नागरिक", HelpGroup.SUPPORT);

  fun localizedTitle(language: AppLanguage): String =
    if (language == AppLanguage.HINDI) titleHi else title
}

data class Helpline(
  val id: String,
  val category: HelpCategory,
  val name: String,
  val iconEmoji: String,
  val number: String,
  val altNumber: String? = null,
  val hours: String,
  val whenToCall: String,
  val keywords: List<String>,
  val officialUrl: String,
  val sourceUrl: String,
  val verifiedDate: String,
  val sortOrder: Int,
  val nameHi: String = "",
  val hoursHi: String = "",
  val whenToCallHi: String = ""
) {
  fun localizedName(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && nameHi.isNotBlank()) nameHi else name

  fun localizedHours(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && hoursHi.isNotBlank()) hoursHi else hours

  fun localizedWhenToCall(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && whenToCallHi.isNotBlank()) whenToCallHi else whenToCall
}

data class HelpSituation(
  val id: String,
  val label: String,
  val helplineIds: List<String>,
  val firstSteps: List<String>,
  val labelHi: String = "",
  val firstStepsHi: List<String> = emptyList()
) {
  fun localizedLabel(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && labelHi.isNotBlank()) labelHi else label

  fun localizedFirstSteps(language: AppLanguage): List<String> =
    if (language == AppLanguage.HINDI && firstStepsHi.isNotEmpty()) firstStepsHi else firstSteps
}
