package analysis.text

import models.TextFeatures

object TextRules {
  private val posLex = Set(
    "good","okay","fine","great","relieved","hope","hopeful","calm","better","progress","improve","improved","proud","relax","relaxed"
  )
  private val negLex = Set(
    "bad","sad","angry","anxious","tired","hopeless","useless","panic","panicking","guilty","ashamed","empty","lost","lonely","worthless","disaster","ruined","fail","failing"
  )

  private val sadWords  = Set("sad","down","empty","cry","lonely","worthless","lost","tearful","depressed","misery")
  private val fearWords = Set("scared","afraid","fear","panic","panicking","terrified","worry","worried","anxious","anxiety")

  private val reAllOrNothing   = ("(?i)\\b(always|never|completely|totally|entirely|nothing|everything)\\b").r
  private val reCatastrophize  = ("(?i)\\b(ruined|disaster|catastroph.*|worst(\\s+\\w+){0,2}ever|nothing\\s+works)\\b").r
  private val reMindReading    = ("(?i)\\b(they|everyone|people)\\s+(must\\s+)?think\\b").r

  private val suiPhrases = List("kill myself","end my life","want to die","suicide","end it all")
  private val negGuard   = ("(?i)\\b(don't|do not|never|no intention to)\\b.{0,12}\\b(die|suicide|kill myself|end my life)\\b").r

  private val intensifiers = Set("very","really","so","too","extremely","super")
  private val negators     = Set("not","don't","didn't","never","no","hardly","barely","isn't","wasn't","won't","can't")

  def build(text: String): TextFeatures = {
    val toks = tokenize(text)
    val sent = sentiment(toks)
    val emo  = Map("sad" -> emotionScore(toks, sadWords), "fear" -> emotionScore(toks, fearWords))
    val dists = Map(
      "allOrNothing"    -> reAllOrNothing.findFirstIn(text).isDefined,
      "catastrophizing" -> reCatastrophize.findFirstIn(text).isDefined,
      "mindReading"     -> reMindReading.findFirstIn(text).isDefined
    )
    val suiHit = suiPhrases.exists(p => text.toLowerCase.contains(p))
    val neg = negGuard.findFirstIn(text).isDefined
    val sui = suiHit && !neg

    val topics = detectTopics(text)

    TextFeatures(sent, emo, dists, sui, toks.length, topics)
  }

  private def tokenize(t: String): Array[String] =
    t.toLowerCase.split("\\W+").filter(_.nonEmpty)

  private def sentiment(toks: Array[String]): Double = {
    if (toks.isEmpty) 0.0
    else {
      var s = 0.0
      var i = 0
      while (i < toks.length) {
        val w = toks(i)
        val base =
          if (posLex(w)) 1.0
          else if (negLex(w)) -1.0
          else 0.0

        // look back 1–2 tokens for negator and intensifier
        val windowStart = (i - 2).max(0)
        val win = toks.slice(windowStart, i)
        val hasNeg = win.exists(negators.contains)
        val boost  = 1.0 + (win.count(intensifiers.contains) * 0.35)

        val contrib = (if (hasNeg) -base else base) * boost
        s += contrib
        i += 1
      }
      (s / toks.length).max(-1.0).min(1.0)
    }
  }

  private def emotionScore(toks: Array[String], lex: Set[String]): Double = {
    val hits = toks.count(lex.contains)
    1.0 / (1.0 + math.exp(-(hits.toDouble - 1.5))) // logistic to [0,1]
  }

  private def detectTopics(text: String): Set[String] = {
    val t = text.toLowerCase
    val b = collection.mutable.Set[String]()
    if (t.matches("(?s).*\\b(exam|study|college|assignment|marks)\\b.*")) b += "student_stress"
    if (t.matches("(?s).*\\b(manager|boss|deadline|office|workload)\\b.*")) b += "work_stress"
    if (t.matches("(?s).*\\b(relationship|breakup|partner|husband|wife|girlfriend|boyfriend)\\b.*")) b += "relationship"
    if (t.matches("(?s).*\\b(sleep|insomnia|nightmares)\\b.*")) b += "sleep"
    b.toSet
  }
}
