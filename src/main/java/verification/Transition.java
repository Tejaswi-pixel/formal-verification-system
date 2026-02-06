package verification;


public class Transition {
    private final State source;
    private final State target;
    private final String label;
    
    public Transition(State source, State target, String label) {
        this.source = source;
        this.target = target;
        this.label = label;
    }
    
    public Transition(State source, State target) {
        this(source, target, "");
    }
    
    public State getSource() {
        return source;
    }
    
    public State getTarget() {
        return target;
    }
    
    public String getLabel() {
        return label;
    }
    
    @Override
    public String toString() {
        if (label.isEmpty()) {
            return source.getName() + " -> " + target.getName();
        }
        return source.getName() + " -[" + label + "]-> " + target.getName();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Transition)) return false;
        Transition other = (Transition) obj;
        return source.equals(other.source) && 
               target.equals(other.target) && 
               label.equals(other.label);
    }
    
    @Override
    public int hashCode() {
        return source.hashCode() * 31 + target.hashCode() * 17 + label.hashCode();
    }
}
