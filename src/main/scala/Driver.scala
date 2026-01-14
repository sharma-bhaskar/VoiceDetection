import analysis.nlp.{NlpProvider, RuleNlp}
import analysis.risk.{Normalizer, RiskScorer}
import models.{ContextFeatures, MindInTextOnly, RiskScore}
import util.AnalysisHelper.{calibrateBands, readCsv, toJson}

object Driver {
  def main(args: Array[String]): Unit = {
    val resourcePath = "/transcripts.csv" // place file under src/main/resources
    val rows = readCsv(resourcePath)

    val nlp: NlpProvider = RuleNlp

    val samples: Vector[MindInTextOnly] = rows.map { m =>
      def iOpt(k: String): Option[Int] = m.getOrElse(k,"") match {
        case "" => None
        case s  => Some(s.toInt)
      }
      val raw  = m("text")
      val text = Normalizer.normalizeIndian(raw)
      val tf   = nlp.build(text)
      val ctx  = ContextFeatures(
        hourOfDay = m("hourOfDay").toInt,
        dayOfWeek = m("dayOfWeek").toInt,
        userStreakDays = m("userStreakDays").toInt,
        lastCrisisHoursAgo = iOpt("lastCrisisHoursAgo"),
        phq9 = iOpt("phq9"),
        gad7 = iOpt("gad7")
      )
      MindInTextOnly(
        userId = m("userId"),
        ts = m("ts").toLong,
        text = text,
        textF = tf,
        ctx = ctx
      )
    }

    val scored: Vector[(MindInTextOnly, RiskScore)] = samples.map(s => s -> RiskScorer.score(s))

    // Percentile-based band calibration (for nicer demo bands)
    val thresholds = calibrateBands(scored.map(_._2.score))
    val (amberT, redT) = thresholds

    // Print table
    println(f"${"userId"}%-6s  ${"score"}%6s  ${"band"}%-6s  ${"text"}%6s ${"ctx"}%6s ${"trend"}%6s  topics")
    scored.foreach { case (m, r) =>
      val tb = r.factors.getOrElse("text", 0.0)
      val cb = r.factors.getOrElse("context", 0.0)
      val tr = r.factors.getOrElse("trend", 0.0)
      val dispBand = if (r.score >= redT) "Red" else if (r.score >= amberT) "Amber" else "Green"
      val topics = if (m.textF.topics.nonEmpty) m.textF.topics.mkString(",") else "-"
      println(f"${m.userId}%-6s  ${r.score}%-6.1f  ${dispBand}%-6s  ${tb}%-6.1f ${cb}%-6.1f ${tr}%-6.1f  $topics")
    }

    // Optional: demo single input → UI-ish JSON line
    val demoText = "I feel very anxious at night before exams, but trying to stay hopeful."
    val demoTf = RuleNlp.build(Normalizer.normalizeIndian(demoText))
    val demoCtx = ContextFeatures(hourOfDay = 22, dayOfWeek = 2, userStreakDays = 3, None, Some(7), Some(8))
    val demoSample = MindInTextOnly("demo", System.currentTimeMillis, demoText, demoTf, demoCtx)
    val demoScore = RiskScorer.score(demoSample)
    val demoBand = if (demoScore.score >= redT) "Red" else if (demoScore.score >= amberT) "Amber" else "Green"
    val uiJson = toJson(
      Map(
        "userId" -> "demo",
        "score" -> f"${demoScore.score}%.1f",
        "band" -> demoBand,
        "factors" -> demoScore.factors.map{ case (k,v) => k -> f"$v%.1f" },
        "topics" -> demoSample.textF.topics.toList
      )
    )
    println(s"\nUI:$uiJson")
  }
}
