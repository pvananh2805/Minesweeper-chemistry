package com.example.domain.model

enum class GlossaryCategory(val displayName: String) {
  ALL("Tất cả"),
  FOUNDATION_THCS("Cơ bản THCS"),
  GENERAL_CHEMISTRY("Hóa đại cương"),
  INORGANIC("Hóa vô cơ"),
  ORGANIC("Hóa hữu cơ"),
  CALCULATION_LAB("Tính toán & TN"),
}

data class GlossaryTerm(
  val id: String,
  val term: String,
  val symbolOrFormula: String? = null,
  val category: GlossaryCategory,
  val gradeRange: String,
  val definition: String,
  val chemicalContext: String,
  val example: String,
  val relatedTopics: List<String>,
  val keywords: List<String> = emptyList(),
)
