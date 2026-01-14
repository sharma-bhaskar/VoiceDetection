package util

import analysis.text.TextRules
import models.{ContextFeatures, MindInTextOnly}

import scala.io.Source

object AnalysisHelper {
  // — Helpers: CSV from resources (robust split) —
  def readCsv(resourcePath: String): Vector[Map[String,String]] = {
    val is = getClass.getResourceAsStream(resourcePath)
    require(is != null, s"Resource not found: $resourcePath (ensure it is under src/main/resources)")
    val src = Source.fromInputStream(is)
    val it = src.getLines()
    val header = splitCsv(it.next()).map(_.trim).toVector
    val rows = it.toVector.map { line =>
      val cols = splitCsv(line).map(_.trim).toVector
      header.zipAll(cols, "", "").toMap
    }
    src.close()
    rows
  }

  // robust CSV splitter: handles quoted fields, commas inside quotes, and "" escapes
  def splitCsv(line: String): Vector[String] = {
    val out = collection.mutable.ArrayBuffer[String]()
    val sb  = new StringBuilder
    var inQuotes = false
    var i = 0
    while (i < line.length) {
      val ch = line.charAt(i)
      ch match {
        case '"' =>
          if (inQuotes && i + 1 < line.length && line.charAt(i + 1) == '"') {
            sb += '"'
            i += 1
          } else inQuotes = !inQuotes
        case ',' if !inQuotes =>
          out += sb.toString
          sb.clear()
        case _ =>
          sb += ch
      }
      i += 1
    }
    out += sb.toString
    out.iterator.map(_.trim).map { s =>
      if (s.length >= 2 && s.head == '"' && s.last == '"') s.substring(1, s.length - 1) else s
    }.toVector
  }

  // percentile thresholds for bands
  def calibrateBands(all: Seq[Double]): (Double, Double) = {
    if (all.isEmpty) return (40.0, 70.0)
    val sorted = all.sorted
    def p(q: Double) = {
      val idx = math.round(q * (sorted.length - 1)).toInt
      sorted(math.max(0, math.min(sorted.length - 1, idx)))
    }
    val amber = p(0.55)  // 55th percentile
    val red   = p(0.80)  // 80th percentile
    (amber, red)
  }

  // tiny JSON builder for demo printing
  def toJson(v: Any): String = v match {
    case m: Map[_, _] =>
      m.map { case (k, v2) => "\"" + escape(k.toString) + "\":" + toJson(v2) }.mkString("{", ",", "}")
    case l: Iterable[_] =>
      l.map(toJson).mkString("[", ",", "]")
    case s: String => "\"" + escape(s) + "\""
    case d: Double => if (d.isValidInt) d.toInt.toString else f"$d%.3f"
    case i: Int => i.toString
    case b: Boolean => b.toString
    case other => "\"" + escape(other.toString) + "\""
  }
  def escape(s: String): String = s.flatMap {
    case '"'  => "\\\""
    case '\\' => "\\\\"
    case c    => c.toString
  }
}
