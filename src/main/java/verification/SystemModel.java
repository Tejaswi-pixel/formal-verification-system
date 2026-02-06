package verification;

import java.util.*;

public class SystemModel {
    private final Set<State> states;
    private final Map<State, List<Transition>> transitions;
    private State initialState;
    
    public SystemModel() {
        this.states = new HashSet<>();
        this.transitions = new HashMap<>();
        this.initialState = null;
    }
    
    public void addState(State state) {
        states.add(state);
        transitions.putIfAbsent(state, new ArrayList<>());
    }
    
    public void addTransition(Transition transition) {
        State source = transition.getSource();
        State target = transition.getTarget();
        
        if (!states.contains(source) || !states.contains(target)) {
            throw new IllegalArgumentException(
                "Both source and target states must be added to the model first");
        }
        
        transitions.get(source).add(transition);
    }
    
    public void setInitialState(State state) {
        if (!states.contains(state)) {
            throw new IllegalArgumentException("Initial state must be in the model");
        }
        this.initialState = state;
    }
    
    public State getInitialState() {
        return initialState;
    }
    
    public Set<State> getStates() {
        return Collections.unmodifiableSet(states);
    }
    
    public List<Transition> getTransitionsFrom(State state) {
        return transitions.getOrDefault(state, Collections.emptyList());
    }
    
    public List<State> getSuccessors(State state) {
        List<State> successors = new ArrayList<>();
        for (Transition t : getTransitionsFrom(state)) {
            successors.add(t.getTarget());
        }
        return successors;
    }
    
    public boolean hasCycle() {
        if (initialState == null) return false;
        
        Set<State> visited = new HashSet<>();
        Set<State> recursionStack = new HashSet<>();
        
        return hasCycleDFS(initialState, visited, recursionStack);
    }
    
    private boolean hasCycleDFS(State current, Set<State> visited, Set<State> recursionStack) {
        visited.add(current);
        recursionStack.add(current);
        
        for (State successor : getSuccessors(current)) {
            if (!visited.contains(successor)) {
                if (hasCycleDFS(successor, visited, recursionStack)) {
                    return true;
                }
            } else if (recursionStack.contains(successor)) {
                // Found a back edge - cycle detected
                return true;
            }
        }
        
        recursionStack.remove(current);
        return false;
    }
    
    public Set<State> getReachableStates() {
        if (initialState == null) {
            return Collections.emptySet();
        }
        
        Set<State> reachable = new HashSet<>();
        Queue<State> queue = new LinkedList<>();
        
        queue.add(initialState);
        reachable.add(initialState);
        
        while (!queue.isEmpty()) {
            State current = queue.poll();
            
            for (State successor : getSuccessors(current)) {
                if (!reachable.contains(successor)) {
                    reachable.add(successor);
                    queue.add(successor);
                }
            }
        }
        
        return reachable;
    }
    
    public int getStateCount() {
        return states.size();
    }
    
    public int getTransitionCount() {
        return transitions.values().stream()
            .mapToInt(List::size)
            .sum();
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("SystemModel{\n");
        sb.append("  States: ").append(states.size()).append("\n");
        sb.append("  Transitions: ").append(getTransitionCount()).append("\n");
        sb.append("  Initial: ").append(initialState != null ? initialState.getName() : "not set").append("\n");
        sb.append("}");
        return sb.toString();
    }
}
