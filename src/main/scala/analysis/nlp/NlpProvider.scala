package analysis.nlp

import analysis.text.TextRules
import models.TextFeatures

trait NlpProvider { def build(text: String): TextFeatures }
object RuleNlp extends NlpProvider {
  override def build(text: String): TextFeatures = TextRules.build(text)
}
