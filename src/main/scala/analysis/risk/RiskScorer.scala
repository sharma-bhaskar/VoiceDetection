package analysis.risk

import models.{MindInTextOnly, RiskScore}

object RiskScorer {
  private def clamp(x: Double, lo: Double, hi: Double) = math.max(lo, math.min(hi, x))

  def score(t: MindInTextOnly): RiskScore = {
    var s = 0.0
    val factors = collection.mutable.Map[String, Double]()

    val tf = t.textF
    val neg = clamp(((-tf.sentiment) * 30), 0, 30)                    // more weight text-only
    val emo = clamp((tf.emotions("sad") + tf.emotions("fear"))*25, 0, 30)
    val distort = tf.distortions.count(_._2) * 4.0                    // 0..~12
    val sui = if (tf.suicidalityFlag) 40.0 else 0.0                   // decisive
    val textBlock = clamp(neg + emo + distort + sui, 0, 80)
    s += textBlock; factors += ("text" -> textBlock)

    val c = t.ctx
    val night = if (c.hourOfDay >= 23 || c.hourOfDay <= 5) 5.0 else 0.0
    val recentCrisis = c.lastCrisisHoursAgo.filter(_ < 72).map(_ => 10.0).getOrElse(0.0)
    val highPhq = c.phq9.filter(_ >= 15).map(_ => 8.0).getOrElse(0.0)
    val highGad = c.gad7.filter(_ >= 15).map(_ => 8.0).getOrElse(0.0)
    val ctxBlock = clamp(night + recentCrisis + highPhq + highGad, 0, 30)
    s += ctxBlock; factors += ("context" -> ctxBlock)

    val baseScore = clamp(s, 0, 100)
    val trend = TrendCache.slope(t.userId)
    val trendBoost = clamp(trend * 2.5, 0, 8) // only upward slope helps
    val score = clamp(baseScore + trendBoost, 0, 100)
    val band = if (score >= 70) "Red" else if (score >= 40) "Amber" else "Green"
    val r = RiskScore(score, band, factors.toMap + ("trend" -> trendBoost))
    TrendCache.push(t.userId, score)
    r
  }
}
