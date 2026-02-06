package verification;

import java.util.function.Predicate;

public class LTLProperty {
    
    public enum Operator {
        GLOBALLY,
        FINALLY,     
        NEXT,      
        UNTIL
    }
    
    private final Operator operator;
    private final Predicate<State> predicate;
    private final Predicate<State> secondPredicate; // Used for UNTIL operator
    
    public LTLProperty(Operator operator, Predicate<State> predicate) {
        if (operator == Operator.UNTIL) {
            throw new IllegalArgumentException("UNTIL operator requires two predicates");
        }
        this.operator = operator;
        this.predicate = predicate;
        this.secondPredicate = null;
    }
    
    public LTLProperty(Operator operator, Predicate<State> predicate, Predicate<State> secondPredicate) {
        if (operator != Operator.UNTIL) {
            throw new IllegalArgumentException("Two predicates only valid for UNTIL operator");
        }
        this.operator = operator;
        this.predicate = predicate;
        this.secondPredicate = secondPredicate;
    }
    
    public Operator getOperator() {
        return operator;
    }
    
    public Predicate<State> getPredicate() {
        return predicate;
    }
    
    public Predicate<State> getSecondPredicate() {
        return secondPredicate;
    }
    
    public boolean test(State state) {
        return predicate.test(state);
    }
    
    public boolean testSecond(State state) {
        if (secondPredicate == null) {
            throw new IllegalStateException("Property does not have a second predicate");
        }
        return secondPredicate.test(state);
    }
    
    @Override
    public String toString() {
        String opSymbol;
        switch (operator) {
            case GLOBALLY:
                opSymbol = "G";
                break;
            case FINALLY:
                opSymbol = "F";
                break;
            case NEXT:
                opSymbol = "X";
                break;
            case UNTIL:
                opSymbol = "U";
                break;
            default:
                opSymbol = "?";
        }
        
        if (operator == Operator.UNTIL) {
            return opSymbol + "(p U q)";
        }
        return opSymbol + "(p)";
    }
}
