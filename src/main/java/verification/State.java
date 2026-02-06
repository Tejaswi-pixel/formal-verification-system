package verification;

import java.util.*;

public class State {
    private final String name;
    private final Map<String, String> properties;
    
    public State(String name, Map<String, String> properties) {
        this.name = name;
        // Create immutable copy of properties to prevent external modification
        this.properties = new HashMap<>(properties);
    }
    
    public State(String name) {
        this(name, new HashMap<>());
    }
    
    public String getProperty(String key) {
        return properties.get(key);
    }
    
    public boolean hasProperty(String key, String value) {
        return value.equals(properties.get(key));
    }
    
    public Map<String, String> getProperties() {
        return Collections.unmodifiableMap(properties);
    }
    
    public String getName() {
        return name;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof State)) return false;
        State other = (State) obj;
        return name.equals(other.name);
    }
    
    @Override
    public int hashCode() {
        return name.hashCode();
    }
    
    @Override
    public String toString() {
        return "State{name='" + name + "', properties=" + properties + "}";
    }
}
