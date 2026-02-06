package verification;

import java.util.*;

public class ModelChecker {
    private final SystemModel model;
    
    public ModelChecker(SystemModel model) {
        this.model = model;
    }
    
    public boolean verify(LTLProperty property) {
        if (model.getInitialState() == null) {
            throw new IllegalStateException("Model must have an initial state");
        }
        
        // Use appropriate verification algorithm based on operator
        switch (property.getOperator()) {
            case GLOBALLY:
                return verifyGlobally(property);
            case FINALLY:
                return verifyFinally(property);
            case NEXT:
                return verifyNext(property);
            case UNTIL:
                return verifyUntil(property);
            default:
                throw new IllegalArgumentException("Unknown operator: " + property.getOperator());
        }
    }
    
    private boolean verifyGlobally(LTLProperty property) {
        Set<State> visited = new HashSet<>();
        return checkGloballyDFS(model.getInitialState(), property, visited);
    }
    
    private boolean checkGloballyDFS(State current, LTLProperty property, Set<State> visited) {
        // If already visited, no need to check again (cycle handling)
        if (visited.contains(current)) {
            return true;
        }
        
        visited.add(current);
        
        // Property must hold in current state
        if (!property.test(current)) {
            return false;
        }
        
        // Recursively check all successor states
        for (State successor : model.getSuccessors(current)) {
            if (!checkGloballyDFS(successor, property, visited)) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean verifyFinally(LTLProperty property) {
        Set<State> visited = new HashSet<>();
        return checkFinallyDFS(model.getInitialState(), property, visited);
    }
    
    private boolean checkFinallyDFS(State current, LTLProperty property, Set<State> visited) {
        // If already visited, we're in a cycle and haven't found the property yet
        if (visited.contains(current)) {
            return false;
        }
        
        visited.add(current);
        
        // Property holds in current state - success!
        if (property.test(current)) {
            return true;
        }
        
        // Try to find property in successor states
        for (State successor : model.getSuccessors(current)) {
            if (checkFinallyDFS(successor, property, visited)) {
                return true;
            }
        }
        
        return false;
    }
    
    private boolean verifyNext(LTLProperty property) {
        List<State> successors = model.getSuccessors(model.getInitialState());
        
        // If no successors, X(p) is vacuously true
        if (successors.isEmpty()) {
            return true;
        }
        
        // Property must hold in all successor states
        for (State successor : successors) {
            if (!property.test(successor)) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean verifyUntil(LTLProperty property) {
        Set<State> visited = new HashSet<>();
        Map<State, Boolean> memo = new HashMap<>();
        return checkUntilDFS(model.getInitialState(), property, visited, memo);
    }
    
    private boolean checkUntilDFS(State current, LTLProperty property, 
                                   Set<State> visited, Map<State, Boolean> memo) {
        // Check memoization cache
        if (memo.containsKey(current)) {
            return memo.get(current);
        }
        
        // If q holds, until property is satisfied
        if (property.testSecond(current)) {
            memo.put(current, true);
            return true;
        }
        
        // If p doesn't hold and q doesn't hold, until property fails
        if (!property.test(current)) {
            memo.put(current, false);
            return false;
        }
        
        // Cycle detection - if we're in a cycle and haven't found q yet, fail
        if (visited.contains(current)) {
            memo.put(current, false);
            return false;
        }
        
        visited.add(current);
        
        // Check if property holds in at least one path through successors
        boolean result = false;
        for (State successor : model.getSuccessors(current)) {
            if (checkUntilDFS(successor, property, new HashSet<>(visited), memo)) {
                result = true;
                break;
            }
        }
        
        memo.put(current, result);
        return result;
    }
    
    public SystemModel getModel() {
        return model;
    }
}
