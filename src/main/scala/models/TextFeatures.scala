package models

// ===== Data Models =====
case class TextFeatures(
                         sentiment: Double,                 // -1..+1
                         emotions: Map[String, Double],     // sad, fear -> 0..1
                         distortions: Map[String, Boolean], // allOrNothing, catastrophizing, mindReading
                         suicidalityFlag: Boolean,
                         tokens: Int,
                         topics: Set[String] = Set.empty
                       )
case class ContextFeatures(
                            hourOfDay: Int, dayOfWeek: Int, userStreakDays: Int,
                            lastCrisisHoursAgo: Option[Int], phq9: Option[Int], gad7: Option[Int]
                          )
case class MindInTextOnly(
                           userId: String, ts: Long, text: String,
                           textF: TextFeatures, ctx: ContextFeatures
                         )
case class RiskScore(score: Double, band: String, factors: Map[String, Double])