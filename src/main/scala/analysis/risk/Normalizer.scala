package analysis.risk

// ===== Normalization for Indian English / Hinglish =====
object Normalizer {
  def normalizeIndian(text: String): String = {
    text.toLowerCase
      .replaceAll("\\bi m\\b", "i am")
      .replaceAll("\\bim\\b", "i am")
      .replaceAll("\\bthoda\\b", "little")
      .replaceAll("\\bdar\\b", "fear")
      .replaceAll("\\bdar lag\\b", "afraid")
      .replaceAll("\\btension\\b", "anxious")
      .replaceAll("\\btheek\\b", "okay")
      .replaceAll("\\btheeka?\\b", "okay")
      .replaceAll("\\bacha\\b", "good")
      .replaceAll("\\bbura\\b", "bad")
  }
}
