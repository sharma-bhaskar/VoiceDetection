# VoiceDetection

**Mental-health risk scoring from conversational text, written in Scala.**

VoiceDetection analyzes short user check-ins (transcribed speech or typed text) and produces an explainable **0–100 risk score** with a **Green / Amber / Red** band. It combines linguistic signals from the text with contextual signals such as time of day, recent crisis history and standard clinical questionnaires (PHQ-9, GAD-7).

> ⚠️ **Disclaimer:** This is a research prototype. It is not a medical device and must not be used for diagnosis or as a substitute for professional care. Any real deployment needs clinical validation and human review of flagged cases.

---

## Features

- **Rule-based NLP pipeline**: lexicon sentiment with negation and intensifier handling, plus emotion scoring for sadness and fear.
- **Cognitive distortion detection**: all-or-nothing thinking, catastrophizing and mind-reading.
- **Suicidality flag**: matches high-risk phrases and ignores negated forms such as "I don't want to die".
- **Topic tagging**: student stress, work stress, relationships and sleep.
- **Indian English / Hinglish normalization**: maps common terms (`tension`, `theek`, `acha`, `dar`, …) to standard English before analysis.
- **Contextual risk factors**: late-night activity, a crisis in the last 72 hours, and high PHQ-9 / GAD-7 scores.
- **Trend awareness**: an upward slope across a user's last three scores raises the risk.
- **Explainable output**: every score is broken down into `text`, `context` and `trend` contributions.
- **Percentile-based band calibration**: adapts the Amber and Red thresholds to the score distribution.

## How Scoring Works

| Component | Signals | Max contribution |
|-----------|---------|------------------|
| **Text** | Negative sentiment, sad/fear emotions, cognitive distortions, suicidality flag (+40) | 80 |
| **Context** | Night hours (23:00–05:00), crisis within 72h, PHQ-9 ≥ 15, GAD-7 ≥ 15 | 30 |
| **Trend** | Rising score across the user's last 3 entries | 8 |

The final score is clamped to 0–100. Default bands: **Green** < 40 ≤ **Amber** < 70 ≤ **Red**.

## Project Structure

```
src/main/scala/
├── Driver.scala                  # Entry point: loads CSV, scores samples, prints report + JSON
├── models/TextFeatures.scala     # Data models (TextFeatures, ContextFeatures, RiskScore, ...)
├── analysis/
│   ├── nlp/NlpProvider.scala     # Pluggable NLP interface (RuleNlp default)
│   ├── text/TextRules.scala      # Sentiment, emotions, distortions, suicidality, topics
│   └── risk/
│       ├── Normalizer.scala      # Indian English / Hinglish normalization
│       ├── RiskScorer.scala      # Weighted risk model
│       └── TrendCache.scala      # Per-user score history (in-memory)
└── util/AnalysisHelper.scala     # CSV parsing, band calibration, JSON output
src/main/resources/
└── transcripts.csv               # Sample input data
```

## Getting Started

### Prerequisites

- JDK 11+
- [sbt](https://www.scala-sbt.org/) 1.11+
- Scala 2.13 (resolved automatically by sbt)

### Run

```bash
git clone https://github.com/sharma-bhaskar/VoiceDetection.git
cd VoiceDetection
sbt run
```

The program scores every row in `transcripts.csv` and prints a table of scores, bands, factor breakdown and topics. It then prints a JSON object for a single demo input:

```json
{"userId":"demo","score":"…","band":"Amber","factors":{"text":"…","context":"…","trend":"…"},"topics":["student_stress"]}
```

### Input Format

`src/main/resources/transcripts.csv`:

| Column | Description |
|--------|-------------|
| `userId` | User identifier |
| `ts` | Epoch timestamp (ms) |
| `text` | Transcript or message text |
| `hourOfDay` | 0–23 |
| `dayOfWeek` | 1–7 |
| `userStreakDays` | Consecutive days of app usage |
| `lastCrisisHoursAgo` | *(optional)* Hours since the last crisis event |
| `phq9` | *(optional)* PHQ-9 depression score (0–27) |
| `gad7` | *(optional)* GAD-7 anxiety score (0–21) |

## Extending

The NLP layer sits behind the `NlpProvider` trait, so the rule-based engine can be replaced with an ML or transformer-based model without changing the scoring logic:

```scala
object MyModelNlp extends NlpProvider {
  override def build(text: String): TextFeatures = ???
}
```

## Roadmap

- [ ] Speech-to-text and acoustic features (pitch, energy, speech rate) via TarsosDSP
- [ ] REST API with Akka HTTP
- [ ] Persistent trend storage with MongoDB
- [ ] ML-based classifiers (Smile) trained on labeled data
- [ ] Unit tests and evaluation metrics

## Tech Stack

Scala 2.13 · sbt · Akka (Typed, Streams, HTTP) · MongoDB Scala Driver · Smile ML
