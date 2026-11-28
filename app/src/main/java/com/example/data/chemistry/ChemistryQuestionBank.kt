package com.example.data.chemistry

import android.content.Context
import com.example.domain.model.ChemistryDifficulty
import com.example.domain.model.ChemistryGradeScope
import com.example.domain.model.ChemistryQuestion
import com.example.domain.model.ChemistryQuestionType
import kotlin.random.Random

/**
 * External JSON-backed Chemistry Question Bank supporting THCS/THPT grades,
 * 7 question types, favorites filtering, non-ascending option presentation,
 * deterministic Daily Challenge selection, and non-repeating selection within a match.
 */
class ChemistryQuestionBank(
  rawQuestions: List<ChemistryQuestion>,
  private val random: Random = Random.Default,
) {
  val questions: List<ChemistryQuestion> = rawQuestions.map(::ensureNonAscendingOptions)

  fun getById(id: String): ChemistryQuestion? = questions.firstOrNull { it.id == id }

  /**
   * Reverse-queries ("truy ngược") a Chemistry question whose correct numeric answer matches [targetNumber] (1..8),
   * respecting [gradeScope], [difficulty], and non-repetition within the match when possible.
   */
  fun selectNextQuestionForNumber(
    targetNumber: Int,
    difficulty: ChemistryDifficulty,
    gradeScope: ChemistryGradeScope,
    usedIds: Set<String>,
    lastQuestionId: String?,
    questionType: ChemistryQuestionType = ChemistryQuestionType.ALL,
  ): ChemistryQuestion? {
    val numberPool = questions.filter { it.targetNumber == targetNumber }
    if (numberPool.isEmpty()) return null

    val typePool = filterByType(numberPool, questionType).ifEmpty { numberPool }
    val gradePool = typePool.filter { it.grade in gradeScope.grades }.ifEmpty {
      numberPool.filter { it.grade in gradeScope.grades }.ifEmpty { typePool }
    }
    val difficultyPool = filterByDifficulty(gradePool, difficulty).ifEmpty { gradePool }

    val unusedInTargetDiff = difficultyPool.filter { it.id !in usedIds && it.id != lastQuestionId }
    if (unusedInTargetDiff.isNotEmpty()) {
      return unusedInTargetDiff.random(random)
    }

    val unusedInGrade = gradePool.filter { it.id !in usedIds && it.id != lastQuestionId }
    if (unusedInGrade.isNotEmpty()) {
      return unusedInGrade.random(random)
    }

    val unusedInNumber = numberPool.filter { it.id !in usedIds && it.id != lastQuestionId }
    if (unusedInNumber.isNotEmpty()) {
      return unusedInNumber.random(random)
    }

    val nonConsecutive = difficultyPool.filter { it.id != lastQuestionId }
    if (nonConsecutive.isNotEmpty()) {
      return nonConsecutive.random(random)
    }

    return difficultyPool.random(random)
  }

  /**
   * Deterministic Daily Challenge question picker keyed by [dateKey] + [targetNumber] + step index.
   */
  fun selectDailyQuestionForNumber(
    targetNumber: Int,
    dateKey: String,
    gradeScope: ChemistryGradeScope,
    usedIds: Set<String>,
    lastQuestionId: String?,
  ): ChemistryQuestion? {
    val numberPool = questions.filter { it.targetNumber == targetNumber }
    if (numberPool.isEmpty()) return null
    val gradePool = numberPool.filter { it.grade in gradeScope.grades }.ifEmpty { numberPool }
    val candidates =
      gradePool.filter { it.id !in usedIds && it.id != lastQuestionId }
        .ifEmpty { numberPool.filter { it.id !in usedIds && it.id != lastQuestionId } }
        .ifEmpty { gradePool.filter { it.id != lastQuestionId } }
        .ifEmpty { gradePool }
    val sorted = candidates.sortedBy { it.id }
    val seeded = Random("$dateKey:$targetNumber:${usedIds.size}".hashCode())
    return sorted[seeded.nextInt(sorted.size)]
  }

  fun selectNextQuestion(
    difficulty: ChemistryDifficulty,
    gradeScope: ChemistryGradeScope,
    usedIds: Set<String>,
    lastQuestionId: String?,
    questionType: ChemistryQuestionType = ChemistryQuestionType.ALL,
    favoriteIds: Set<String>? = null,
  ): ChemistryQuestion? {
    var basePool = questions
    if (favoriteIds != null) {
      basePool = basePool.filter { it.id in favoriteIds }
      if (basePool.isEmpty()) return null
    }

    val gradePool = basePool.filter { it.grade in gradeScope.grades }
    if (gradePool.isEmpty() && favoriteIds != null) return null
    val effectiveGradePool = gradePool.ifEmpty { basePool }

    val typePool = filterByType(effectiveGradePool, questionType)
    if (typePool.isEmpty() && favoriteIds != null) return null
    val effectiveTypePool = typePool.ifEmpty { effectiveGradePool }

    val difficultyPool = filterByDifficulty(effectiveTypePool, difficulty).ifEmpty { effectiveTypePool }

    val unusedInDifficulty = difficultyPool.filter { it.id !in usedIds && it.id != lastQuestionId }
    if (unusedInDifficulty.isNotEmpty()) {
      return unusedInDifficulty.random(random)
    }

    val unusedInType = effectiveTypePool.filter { it.id !in usedIds && it.id != lastQuestionId }
    if (unusedInType.isNotEmpty()) {
      return unusedInType.random(random)
    }

    val nonConsecutive = difficultyPool.filter { it.id != lastQuestionId }
    if (nonConsecutive.isNotEmpty()) {
      return nonConsecutive.random(random)
    }

    return difficultyPool.randomOrNull(random)
  }

  private fun filterByDifficulty(
    pool: List<ChemistryQuestion>,
    difficulty: ChemistryDifficulty,
  ): List<ChemistryQuestion> =
    when (difficulty) {
      ChemistryDifficulty.EASY -> pool.filter { it.difficulty.equals("Easy", ignoreCase = true) }
      ChemistryDifficulty.NORMAL -> pool.filter { it.difficulty.equals("Normal", ignoreCase = true) }
      ChemistryDifficulty.HARD -> pool.filter { it.difficulty.equals("Hard", ignoreCase = true) }
      ChemistryDifficulty.EXPERT -> pool.filter { it.difficulty.equals("Expert", ignoreCase = true) }
      ChemistryDifficulty.MIXED -> pool
    }

  private fun filterByType(
    pool: List<ChemistryQuestion>,
    type: ChemistryQuestionType,
  ): List<ChemistryQuestion> =
    if (type == ChemistryQuestionType.ALL) pool
    else pool.filter { it.questionType.equals(type.assetValue, ignoreCase = true) }

  companion object {
    fun fromAssets(context: Context, assetName: String = "chemistry_questions.json"): ChemistryQuestionBank {
      val jsonText = context.assets.open(assetName).bufferedReader().use { it.readText() }
      return fromJsonString(jsonText)
    }

    fun fromJsonString(jsonText: String, random: Random = Random.Default): ChemistryQuestionBank {
      val parsed = SimpleJsonParser(jsonText).parseQuestionList()
      return ChemistryQuestionBank(parsed, random)
    }

    /**
     * Ensures options A-D are never displayed in strictly ascending numerical order,
     * deterministically rearranging option labels while keeping [ChemistryQuestion.correctAnswer] exact.
     */
    fun ensureNonAscendingOptions(question: ChemistryQuestion): ChemistryQuestion {
      val keys = listOf("A", "B", "C", "D")
      val values = keys.mapNotNull { question.options[it] }
      if (values.size != 4) return question
      val nums = values.mapNotNull { it.trim().toIntOrNull() }
      val isStrictlyAscending =
        if (nums.size == 4) {
          nums[0] < nums[1] && nums[1] < nums[2] && nums[2] < nums[3]
        } else {
          values[0] < values[1] && values[1] < values[2] && values[2] < values[3]
        }
      if (!isStrictlyAscending) return question

      val correctValue = question.options[question.correctAnswer] ?: return question
      val seeded = Random(question.id.hashCode())
      var shuffled = values
      var attempts = 0
      while (attempts < 12) {
        shuffled = values.shuffled(seeded)
        val sNums = shuffled.mapNotNull { it.trim().toIntOrNull() }
        val stillAsc =
          if (sNums.size == 4) {
            sNums[0] < sNums[1] && sNums[1] < sNums[2] && sNums[2] < sNums[3]
          } else {
            shuffled[0] < shuffled[1] && shuffled[1] < shuffled[2] && shuffled[2] < shuffled[3]
          }
        if (!stillAsc) break
        attempts++
      }
      if (shuffled == values) {
        shuffled = listOf(values[2], values[0], values[3], values[1])
      }
      val newOptions = linkedMapOf<String, String>()
      var newCorrectKey = question.correctAnswer
      keys.forEachIndexed { idx, key ->
        val v = shuffled[idx]
        newOptions[key] = v
        if (v == correctValue) {
          newCorrectKey = key
        }
      }
      return question.copy(options = newOptions, correctAnswer = newCorrectKey)
    }
  }
}

/**
 * Lightweight zero-dependency JSON parser for ChemistryQuestion arrays so question loading
 * runs identically on both Android and pure JVM unit tests.
 */
private class SimpleJsonParser(private val src: String) {
  private var pos = 0

  fun parseQuestionList(): List<ChemistryQuestion> {
    val list = mutableListOf<ChemistryQuestion>()
    skipWhitespace()
    expect('[')
    skipWhitespace()
    if (peek() == ']') {
      pos++
      return list
    }
    while (pos < src.length) {
      val obj = parseObject()
      val optionsRaw = obj["options"] as? Map<*, *> ?: emptyMap<String, String>()
      val options =
        optionsRaw.entries.associate { (k, v) -> k.toString() to v.toString() }
      val correctKey = obj["correctAnswer"].toString()
      val parsedTarget =
        (obj["targetNumber"] as? Number)?.toInt()
          ?: options[correctKey]?.toIntOrNull()
          ?: 1
      list.add(
        ChemistryQuestion(
          id = obj["id"].toString(),
          grade = (obj["grade"] as Number).toInt(),
          topic = obj["topic"].toString(),
          difficulty = obj["difficulty"].toString(),
          targetNumber = parsedTarget.coerceIn(1, 8),
          question = obj["question"].toString(),
          options = options,
          correctAnswer = correctKey,
          explanation = obj["explanation"].toString(),
          questionType = obj["questionType"].toString(),
        )
      )
      skipWhitespace()
      if (peek() == ',') {
        pos++
        skipWhitespace()
      } else if (peek() == ']') {
        pos++
        break
      }
    }
    return list
  }

  private fun parseObject(): Map<String, Any> {
    val map = LinkedHashMap<String, Any>()
    skipWhitespace()
    expect('{')
    skipWhitespace()
    if (peek() == '}') {
      pos++
      return map
    }
    while (pos < src.length) {
      skipWhitespace()
      val key = parseString()
      skipWhitespace()
      expect(':')
      skipWhitespace()
      val value = parseValue()
      map[key] = value
      skipWhitespace()
      if (peek() == ',') {
        pos++
      } else if (peek() == '}') {
        pos++
        break
      }
    }
    return map
  }

  private fun parseValue(): Any {
    skipWhitespace()
    return when (val ch = peek()) {
      '"' -> parseString()
      '{' -> parseObject()
      in '0'..'9', '-' -> parseNumber()
      else -> throw IllegalArgumentException("Unexpected token '$ch' at $pos")
    }
  }

  private fun parseString(): String {
    expect('"')
    val sb = StringBuilder()
    while (pos < src.length) {
      val ch = src[pos++]
      when (ch) {
        '"' -> return sb.toString()
        '\\' -> {
          val esc = src[pos++]
          when (esc) {
            '"' -> sb.append('"')
            '\\' -> sb.append('\\')
            '/' -> sb.append('/')
            'n' -> sb.append('\n')
            'r' -> sb.append('\r')
            't' -> sb.append('\t')
            'u' -> {
              val hex = src.substring(pos, pos + 4)
              pos += 4
              sb.append(hex.toInt(16).toChar())
            }
            else -> sb.append(esc)
          }
        }
        else -> sb.append(ch)
      }
    }
    throw IllegalArgumentException("Unterminated string")
  }

  private fun parseNumber(): Number {
    val start = pos
    if (peek() == '-') pos++
    while (pos < src.length && src[pos].isDigit()) pos++
    return src.substring(start, pos).toInt()
  }

  private fun skipWhitespace() {
    while (pos < src.length && src[pos].isWhitespace()) pos++
  }

  private fun peek(): Char = src[pos]

  private fun expect(expected: Char) {
    if (src[pos] != expected) {
      throw IllegalArgumentException("Expected '$expected' at $pos, got '${src[pos]}'")
    }
    pos++
  }
}
