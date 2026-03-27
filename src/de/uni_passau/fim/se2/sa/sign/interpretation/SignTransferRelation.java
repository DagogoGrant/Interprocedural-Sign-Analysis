package de.uni_passau.fim.se2.sa.sign.interpretation;

import com.google.common.base.Preconditions;

public class SignTransferRelation implements TransferRelation {

  @Override
  public SignValue evaluate(final int pValue) {
    if (pValue < 0) {
      return SignValue.MINUS;
    } else if (pValue == 0) {
      return SignValue.ZERO;
    } else {
      return SignValue.PLUS;
    }
  }

  @Override
  public SignValue evaluate(final Operation pOperation, final SignValue pValue) {
    Preconditions.checkState(pOperation == Operation.NEG);
    Preconditions.checkNotNull(pValue);

    return switch (pValue) {
      case PLUS -> SignValue.MINUS;
      case MINUS -> SignValue.PLUS;
      case ZERO -> SignValue.ZERO;
      case ZERO_PLUS -> SignValue.ZERO_MINUS;
      case ZERO_MINUS -> SignValue.ZERO_PLUS;
      case PLUS_MINUS -> SignValue.PLUS_MINUS;
      case TOP -> SignValue.TOP;
      case BOTTOM -> SignValue.BOTTOM;
      case UNINITIALIZED_VALUE -> SignValue.UNINITIALIZED_VALUE;
      default -> throw new UnsupportedOperationException("Unsupported value: " + pValue);
    };
  }

  @Override
  public SignValue evaluate(final Operation pOperation, final SignValue pLHS, final SignValue pRHS) {
    Preconditions.checkState(
        pOperation == Operation.ADD || pOperation == Operation.SUB || 
        pOperation == Operation.MUL || pOperation == Operation.DIV);
    Preconditions.checkNotNull(pLHS);
    Preconditions.checkNotNull(pRHS);

    return switch (pOperation) {
      case ADD -> evaluateAddition(pLHS, pRHS);
      case SUB -> evaluateSubtraction(pLHS, pRHS);
      case MUL -> evaluateMultiplication(pLHS, pRHS);
      case DIV -> evaluateDivision(pLHS, pRHS);
      default -> throw new UnsupportedOperationException("Unsupported operation: " + pOperation);
    };
  }

  private SignValue evaluateAddition(final SignValue pLHS, final SignValue pRHS) {
    // Handle bottom cases
    if (pLHS == SignValue.BOTTOM || pRHS == SignValue.BOTTOM) {
      return SignValue.BOTTOM;
    }

    // Handle uninitialized value cases
    if ((pLHS == SignValue.UNINITIALIZED_VALUE && pRHS == SignValue.ZERO) ||
        (pLHS == SignValue.ZERO && pRHS == SignValue.UNINITIALIZED_VALUE)) {
      return SignValue.TOP;
    }

    // Handle zero identity cases
    if (pLHS == SignValue.ZERO) return pRHS;
    if (pRHS == SignValue.ZERO) return pLHS;

    // Handle specific combinations
    return switch (pLHS) {
      case PLUS -> switch (pRHS) {
        case PLUS, ZERO_PLUS -> SignValue.PLUS;
        case MINUS, TOP, UNINITIALIZED_VALUE -> SignValue.TOP;
        default -> SignValue.TOP;
      };
      case MINUS -> switch (pRHS) {
        case MINUS -> SignValue.MINUS;
        case ZERO_MINUS -> SignValue.MINUS;
        case PLUS_MINUS -> SignValue.TOP;
        case PLUS, ZERO_PLUS, TOP, UNINITIALIZED_VALUE -> SignValue.TOP;
        default -> SignValue.TOP;
      };
      case ZERO_PLUS -> switch (pRHS) {
        case ZERO_PLUS -> SignValue.ZERO_PLUS;
        case PLUS -> SignValue.PLUS;
        case PLUS_MINUS -> SignValue.TOP;
        default -> SignValue.TOP;
      };
      case ZERO_MINUS -> switch (pRHS) {
        case ZERO_MINUS -> SignValue.ZERO_MINUS;
        case MINUS -> SignValue.MINUS;
        case PLUS, PLUS_MINUS, ZERO_PLUS -> SignValue.TOP;
        default -> SignValue.TOP;
      };
      case PLUS_MINUS -> switch (pRHS) {
        case MINUS -> SignValue.TOP;
        case PLUS_MINUS -> SignValue.TOP;
        case PLUS -> SignValue.TOP;
        default -> SignValue.TOP;
      };
      default -> SignValue.TOP;
    };
  }

  private SignValue evaluateSubtraction(final SignValue pLHS, final SignValue pRHS) {
    // Handle bottom cases
    if (pLHS == SignValue.BOTTOM || pRHS == SignValue.BOTTOM) {
      return SignValue.BOTTOM;
    }

    // Handle uninitialized value cases
    if (pLHS == SignValue.UNINITIALIZED_VALUE && pRHS == SignValue.ZERO) {
      return SignValue.TOP;
    }

    // Handle zero cases
    if (pLHS == SignValue.ZERO) {
      return switch (pRHS) {
        case ZERO -> SignValue.ZERO;
        case PLUS -> SignValue.MINUS;
        case MINUS -> SignValue.PLUS;
        case ZERO_PLUS -> SignValue.ZERO_MINUS;
        case ZERO_MINUS -> SignValue.ZERO_PLUS;
        case PLUS_MINUS -> SignValue.PLUS_MINUS;
        case TOP, UNINITIALIZED_VALUE -> SignValue.TOP;
        default -> SignValue.TOP;
      };
    }

    // Handle other combinations
    return switch (pLHS) {
      case PLUS -> switch (pRHS) {
        case PLUS -> SignValue.TOP;
        case MINUS, ZERO -> SignValue.PLUS;
        case ZERO_MINUS -> SignValue.PLUS;
        default -> SignValue.TOP;
      };
      case MINUS -> switch (pRHS) {
        case PLUS, ZERO_PLUS -> SignValue.MINUS;
        case MINUS -> SignValue.TOP;
        case ZERO -> SignValue.MINUS;
        default -> SignValue.TOP;
      };
      case ZERO_PLUS -> switch (pRHS) {
        case MINUS -> SignValue.PLUS;
        case ZERO_MINUS -> SignValue.ZERO_PLUS;
        case ZERO -> SignValue.ZERO_PLUS;
        default -> SignValue.TOP;
      };
      case ZERO_MINUS -> switch (pRHS) {
        case PLUS -> SignValue.MINUS;
        case ZERO_PLUS -> SignValue.ZERO_MINUS;
        case ZERO -> SignValue.ZERO_MINUS;
        default -> SignValue.TOP;
      };
      case PLUS_MINUS -> switch (pRHS) {
        case ZERO -> SignValue.PLUS_MINUS;
        default -> SignValue.TOP;
      };
      default -> SignValue.TOP;
    };
  }

  private SignValue evaluateMultiplication(final SignValue pLHS, final SignValue pRHS) {
    // Handle bottom cases
    if (pLHS == SignValue.BOTTOM || pRHS == SignValue.BOTTOM) {
      return SignValue.BOTTOM;
    }

    // Handle zero cases (multiplication by zero always gives zero)
    if (pLHS == SignValue.ZERO || pRHS == SignValue.ZERO) {
      return SignValue.ZERO;
    }

    // Handle special cases with TOP and UNINITIALIZED_VALUE
    if ((pLHS == SignValue.TOP || pLHS == SignValue.UNINITIALIZED_VALUE) && pRHS == SignValue.ZERO) {
      return SignValue.ZERO;
    }
    if ((pRHS == SignValue.TOP || pRHS == SignValue.UNINITIALIZED_VALUE) && pLHS == SignValue.ZERO) {
      return SignValue.ZERO;
    }

    // Handle sign combinations
    return switch (pLHS) {
      case PLUS -> switch (pRHS) {
        case PLUS -> SignValue.PLUS;
        case MINUS -> SignValue.MINUS;
        case ZERO_PLUS -> SignValue.ZERO_PLUS;
        case ZERO_MINUS -> SignValue.ZERO_MINUS;
        case PLUS_MINUS -> SignValue.PLUS_MINUS;
        default -> SignValue.TOP;
      };
      case MINUS -> switch (pRHS) {
        case PLUS -> SignValue.MINUS;
        case MINUS -> SignValue.PLUS;
        case ZERO_PLUS -> SignValue.ZERO_MINUS;
        case ZERO_MINUS -> SignValue.ZERO_PLUS;
        case PLUS_MINUS -> SignValue.PLUS_MINUS;
        default -> SignValue.TOP;
      };
      case ZERO_PLUS -> switch (pRHS) {
        case PLUS, ZERO_PLUS -> SignValue.ZERO_PLUS;
        case MINUS, ZERO_MINUS -> SignValue.ZERO_MINUS;
        default -> SignValue.TOP;
      };
      case ZERO_MINUS -> switch (pRHS) {
        case PLUS, ZERO_PLUS -> SignValue.ZERO_MINUS;
        case MINUS, ZERO_MINUS -> SignValue.ZERO_PLUS;
        default -> SignValue.TOP;
      };
      case PLUS_MINUS -> switch (pRHS) {
        case PLUS_MINUS, MINUS, PLUS -> SignValue.PLUS_MINUS;
        default -> SignValue.TOP;
      };
      default -> SignValue.TOP;
    };
  }

  private SignValue evaluateDivision(final SignValue pLHS, final SignValue pRHS) {
    // Handle bottom cases
    if (pLHS == SignValue.BOTTOM || pRHS == SignValue.BOTTOM) {
      return SignValue.BOTTOM;
    }

    // Division by zero cases
    if (pRHS == SignValue.ZERO) {
      return SignValue.BOTTOM;
    }

    // Handle zero dividend
    if (pLHS == SignValue.ZERO) {
      if (pRHS == SignValue.TOP || pRHS == SignValue.UNINITIALIZED_VALUE) {
        return SignValue.TOP;
      }
      return SignValue.ZERO;
    }

    // Handle special cases
    if ((pLHS == SignValue.TOP || pLHS == SignValue.UNINITIALIZED_VALUE) && pRHS == SignValue.ZERO) {
      return SignValue.BOTTOM;
    }

    // Handle sign combinations for division
    return switch (pLHS) {
      case PLUS -> switch (pRHS) {
        case PLUS, ZERO_PLUS -> SignValue.ZERO_PLUS;
        case MINUS, ZERO_MINUS -> SignValue.ZERO_MINUS;
        default -> SignValue.TOP;
      };
      case MINUS -> switch (pRHS) {
        case PLUS, ZERO_PLUS -> SignValue.ZERO_MINUS;
        case MINUS, ZERO_MINUS -> SignValue.ZERO_PLUS;
        default -> SignValue.TOP;
      };
      case ZERO_PLUS -> switch (pRHS) {
        case PLUS, ZERO_PLUS -> SignValue.ZERO_PLUS;
        case MINUS, ZERO_MINUS -> SignValue.ZERO_MINUS;
        default -> SignValue.TOP;
      };
      case ZERO_MINUS -> switch (pRHS) {
        case PLUS, ZERO_PLUS -> SignValue.ZERO_MINUS;
        case MINUS, ZERO_MINUS -> SignValue.ZERO_PLUS;
        default -> SignValue.TOP;
      };
      case PLUS_MINUS -> SignValue.TOP;
      default -> SignValue.TOP;
    };
  }
}
