package de.uni_passau.fim.se2.sa.sign;

/**
 * Enum representing the possible results of the sign analysis.
 */
public enum AnalysisResult {
  DIVISION_BY_ZERO("ERROR: Division by Zero detected"),
  MAYBE_DIVISION_BY_ZERO("WARNING: Division by Zero detected"),
  NEGATIVE_ARRAY_INDEX("ERROR: Negative Array Index detected"),
  MAYBE_NEGATIVE_ARRAY_INDEX("WARNING: Negative Array Index detected");

  private final String value;

  AnalysisResult(String value) {
    this.value = value;
  }

  /**
   * Returns the message to be displayed for this analysis result.
   *
   * @return the message
   */
  public String getValue() {
    return value;
  }
}
