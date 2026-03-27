package de.uni_passau.fim.se2.sa.sign.interpretation;

import com.google.common.base.Preconditions;
import org.objectweb.asm.tree.analysis.Value;

/** An enum representing the possible abstract values of the sign analysis. */
public enum SignValue implements Value {
  // Important! This implementation is kind of fragile. Don't change the order of enum values!
  // Otherwise, code will break 🤡:)
  BOTTOM("⊥"), // 0
  MINUS("{–}"), // 1
  ZERO("{0}"), // 2
  ZERO_MINUS("{0,–}"), // 3 == ZERO | MINUS
  PLUS("{+}"), // 4 == 4
  PLUS_MINUS("{+,–}"), // 5 == PLUS | MINUS
  ZERO_PLUS("{0,+}"), // 6 == ZERO | PLUS
  TOP("⊤"), // 7 == MINUS | ZERO | PLUS
  UNINITIALIZED_VALUE("∅"); // 8

  private final String repr;

  SignValue(final String pRepr) {
    repr = pRepr;
  }

  @Override
  public int getSize() {
    return 1;
  }

  @Override
  public String toString() {
    return repr;
  }

  public SignValue join(final SignValue pOther) {
    Preconditions.checkState(
        this != UNINITIALIZED_VALUE && pOther != UNINITIALIZED_VALUE,
        "Dummy shall not be used as a value.");

    // Use bitwise OR based on the ordinal values to compute join (least upper bound)
    int thisOrdinal = this.ordinal();
    int otherOrdinal = pOther.ordinal();
    int joinOrdinal = thisOrdinal | otherOrdinal;
    
    // Handle special case for BOTTOM (identity element for join)
    if (this == BOTTOM) return pOther;
    if (pOther == BOTTOM) return this;
    
    return SignValue.values()[joinOrdinal];
  }

  public boolean isLessOrEqual(final SignValue pOther) {
    Preconditions.checkState(
        this != UNINITIALIZED_VALUE && pOther != UNINITIALIZED_VALUE,
        "Dummy shall not be used as a value.");

    // BOTTOM is less than or equal to everything
    if (this == BOTTOM) return true;
    
    // Nothing is less than or equal to BOTTOM except BOTTOM itself
    if (pOther == BOTTOM) return this == BOTTOM;
    
    // Use bitwise operations: this <= other iff (this | other) == other
    int thisOrdinal = this.ordinal();
    int otherOrdinal = pOther.ordinal();
    return (thisOrdinal | otherOrdinal) == otherOrdinal;
  }

  public static boolean isZero(final SignValue pValue) {
    // Returns true if the value is definitely zero
    return pValue == ZERO;
  }

  public static boolean isMaybeZero(final SignValue pValue) {
    // Returns true if the value might be zero (contains zero in its set)
    return pValue == ZERO || pValue == ZERO_MINUS || pValue == ZERO_PLUS || pValue == TOP;
  }

  public static boolean isNegative(final SignValue pValue) {
    // Returns true if the value is definitely negative
    return pValue == MINUS;
  }

  public static boolean isMaybeNegative(final SignValue pValue) {
    // Returns true if the value might be negative (contains negative in its set)
    return pValue == MINUS || pValue == ZERO_MINUS || pValue == PLUS_MINUS || pValue == TOP;
  }
}
