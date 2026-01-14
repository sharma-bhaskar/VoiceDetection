package analysis.risk

// ===== Trend Cache (demo in-memory) =====
object TrendCache {
  private val lastScores = scala.collection.mutable.Map[String, List[Double]]()
  def push(uid: String, s: Double): Unit =
    lastScores.update(uid, (s :: lastScores.getOrElse(uid, Nil)).take(3))
  def slope(uid: String): Double = {
    val xs = lastScores.getOrElse(uid, Nil)
    if (xs.size < 3) 0.0
    else (xs.head - xs.last) / 2.0 // two steps apart
  }
}