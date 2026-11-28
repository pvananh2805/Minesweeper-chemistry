package com.example.domain.model

enum class ChemistryDifficulty(
  val displayName: String,
  val description: String,
  val basePoints: Int,
) {
  EASY("Easy", "Nền tảng THCS & lớp 10 cơ bản", 10),
  NORMAL("Normal", "Cân bằng lý thuyết & tính toán lớp 8–12", 15),
  HARD("Hard", "Ưu tiên suy luận, thí nghiệm & nhiều bước", 20),
  EXPERT("Expert", "Vận dụng cao & bài toán tổng hợp", 25),
  MIXED("Mixed", "Trộn ngẫu nhiên đa dạng mọi cấp độ", 15),
}

enum class ChemistryGradeScope(
  val displayName: String,
  val grades: Set<Int>,
) {
  ALL_THCS_THPT("THCS & THPT (8–12)", setOf(8, 9, 10, 11, 12)),
  THCS("Cấp THCS (8–9)", setOf(8, 9)),
  THPT("Cấp THPT (10–12)", setOf(10, 11, 12)),
  GRADE_8("Lớp 8", setOf(8)),
  GRADE_9("Lớp 9", setOf(9)),
  GRADE_10("Lớp 10", setOf(10)),
  GRADE_11("Lớp 11", setOf(11)),
  GRADE_12("Lớp 12", setOf(12));

  companion object {
    fun fromStorage(raw: String?): ChemistryGradeScope =
      when (raw) {
        "ALL_10_12" -> THPT
        null -> ALL_THCS_THPT
        else -> entries.firstOrNull { it.name == raw } ?: ALL_THCS_THPT
      }
  }
}

enum class ChemistryQuestionType(
  val displayName: String,
  val assetValue: String,
) {
  ALL("Tất cả dạng bài", ""),
  THEORY("Trắc nghiệm lý thuyết", "Trắc nghiệm lý thuyết"),
  EQUATION("Phương trình hóa học", "Phương trình hóa học"),
  CALCULATION("Tính toán số mol, nồng độ", "Tính toán số mol, nồng độ"),
  IDENTIFICATION("Nhận biết chất", "Nhận biết chất"),
  EXPERIMENT("Phân tích thí nghiệm", "Phân tích thí nghiệm"),
  STRUCTURE("Cấu tạo phân tử", "Cấu tạo phân tử"),
  REACTION_CHAIN("Chuỗi phản ứng", "Chuỗi phản ứng");

  companion object {
    fun fromAssetValue(value: String): ChemistryQuestionType =
      entries.firstOrNull { it.assetValue.equals(value, ignoreCase = true) } ?: THEORY
  }
}

enum class GameMode(
  val displayName: String,
  val shortTag: String,
  val description: String,
) {
  CLASSIC_CHEMISTRY(
    displayName = "Classic Chemistry",
    shortTag = "Chính",
    description = "Dò mìn truyền thống kết hợp giải mã các ô số 1–8",
  ),
  TIME_ATTACK(
    displayName = "Time Attack",
    shortTag = "Tính giờ",
    description = "Hoàn thành bàn cờ trước khi hết thời gian giới hạn (+5s mỗi câu đúng)",
  ),
  CHEMISTRY_CHALLENGE(
    displayName = "Chemistry Challenge",
    shortTag = "Chuỗi câu hỏi",
    description = "Chuỗi câu hỏi Hóa học liên tục, độ khó tăng dần theo combo",
  ),
  DAILY_CHALLENGE(
    displayName = "Daily Challenge",
    shortTag = "Hằng ngày",
    description = "Mỗi ngày một bàn cờ và bộ câu hỏi riêng biệt",
  ),
  PRACTICE_NO_MINES(
    displayName = "Luyện tập",
    shortTag = "Không mìn",
    description = "Tự chọn lớp, chuyên đề, dạng bài và câu hỏi yêu thích",
  ),
}

data class ChemistryQuestion(
  val id: String,
  val grade: Int,
  val topic: String,
  val difficulty: String,
  val targetNumber: Int = 1,
  val question: String,
  val options: Map<String, String>,
  val correctAnswer: String,
  val explanation: String,
  val questionType: String,
)

enum class ChallengePhase {
  QUESTION,
  NUMBER_SELECT,
}

data class ActiveChemistryChallenge(
  val row: Int,
  val col: Int,
  val questionNumber: Int,
  val questionId: String,
  val targetNumber: Int = 1,
  val phase: ChallengePhase = ChallengePhase.QUESTION,
  val selectedOption: String? = null,
  val isAnswerCorrect: Boolean? = null,
  val answerRecorded: Boolean = false,
)

data class ChemistryChallengeSession(
  val isActive: Boolean = false,
  val currentQuestion: ChemistryQuestion? = null,
  val questionIndex: Int = 0,
  val streak: Int = 0,
  val bestStreak: Int = 0,
  val score: Int = 0,
  val livesRemaining: Int = 3,
  val maxLives: Int = 3,
  val correctCount: Int = 0,
  val answeredCount: Int = 0,
  val elapsedSeconds: Int = 0,
  val currentTier: ChemistryDifficulty = ChemistryDifficulty.EASY,
  val selectedOption: String? = null,
  val isAnswerCorrect: Boolean? = null,
  val lastPointsEarned: Int = 0,
  val isFinished: Boolean = false,
  val usedQuestionIds: Set<String> = emptySet(),
)

data class PracticeSessionState(
  val currentQuestion: ChemistryQuestion? = null,
  val selectedGradeScope: ChemistryGradeScope = ChemistryGradeScope.ALL_THCS_THPT,
  val selectedDifficulty: ChemistryDifficulty = ChemistryDifficulty.MIXED,
  val selectedType: ChemistryQuestionType = ChemistryQuestionType.ALL,
  val favoritesOnly: Boolean = false,
  val selectedOption: String? = null,
  val isAnswerCorrect: Boolean? = null,
  val answeredCount: Int = 0,
  val correctCount: Int = 0,
  val streak: Int = 0,
  val usedQuestionIds: Set<String> = emptySet(),
  val noMatchingQuestions: Boolean = false,
)

data class AchievementDefinition(
  val id: String,
  val title: String,
  val description: String,
  val badgeSymbol: String,
  val targetCount: Int,
)

data class AchievementStatus(
  val definition: AchievementDefinition,
  val currentProgress: Int,
  val unlocked: Boolean,
  val unlockedAt: Long? = null,
)
