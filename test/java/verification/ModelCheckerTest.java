package verification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;

public class ModelCheckerTest {
    
    private SystemModel simpleModel;
    private SystemModel cyclicModel;
    
    @BeforeEach
    public void setUp() {
        // Create a simple linear model: S0 -> S1 -> S2
        simpleModel = new SystemModel();
        State s0 = new State("S0", Map.of("flag", "false", "counter", "0"));
        State s1 = new State("S1", Map.of("flag", "true", "counter", "1"));
        State s2 = new State("S2", Map.of("flag", "true", "counter", "2"));
        
        simpleModel.addState(s0);
        simpleModel.addState(s1);
        simpleModel.addState(s2);
        simpleModel.addTransition(new Transition(s0, s1));
        simpleModel.addTransition(new Transition(s1, s2));
        simpleModel.setInitialState(s0);
        
        // Create a cyclic model: A -> B -> C -> A
        cyclicModel = new SystemModel();
        State a = new State("A", Map.of("value", "low"));
        State b = new State("B", Map.of("value", "medium"));
        State c = new State("C", Map.of("value", "high"));
        
        cyclicModel.addState(a);
        cyclicModel.addState(b);
        cyclicModel.addState(c);
        cyclicModel.addTransition(new Transition(a, b));
        cyclicModel.addTransition(new Transition(b, c));
        cyclicModel.addTransition(new Transition(c, a));
        cyclicModel.setInitialState(a);
    }
        
    @Test
    public void testGloballyHolds() {
        ModelChecker checker = new ModelChecker(simpleModel);
        
        // Property: counter >= 0 (holds in all states)
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.GLOBALLY,
            state -> {
                int counter = Integer.parseInt(state.getProperty("counter"));
                return counter >= 0;
            }
        );
        
        assertTrue(checker.verify(property), "Counter should be non-negative globally");
    }
    
    @Test
    public void testGloballyViolated() {
        ModelChecker checker = new ModelChecker(simpleModel);
        
        // Property: flag is always false (violated in S1 and S2)
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.GLOBALLY,
            state -> "false".equals(state.getProperty("flag"))
        );
        
        assertFalse(checker.verify(property), "Flag becomes true, so globally false should fail");
    }
    
    @Test
    public void testGloballyWithCycle() {
        ModelChecker checker = new ModelChecker(cyclicModel);
        
        // Property: value is one of {low, medium, high} (holds globally)
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.GLOBALLY,
            state -> {
                String value = state.getProperty("value");
                return "low".equals(value) || "medium".equals(value) || "high".equals(value);
            }
        );
        
        assertTrue(checker.verify(property), "Value should always be valid in cyclic model");
    }
    
    
    @Test
    public void testFinallyHolds() {
        ModelChecker checker = new ModelChecker(simpleModel);
        
        // Property: eventually counter reaches 2
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.FINALLY,
            state -> "2".equals(state.getProperty("counter"))
        );
        
        assertTrue(checker.verify(property), "Counter should eventually reach 2");
    }
    
    @Test
    public void testFinallyViolated() {
        ModelChecker checker = new ModelChecker(simpleModel);
        
        // Property: eventually counter reaches 10 (never happens)
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.FINALLY,
            state -> "10".equals(state.getProperty("counter"))
        );
        
        assertFalse(checker.verify(property), "Counter never reaches 10");
    }
    
    @Test
    public void testFinallyInCycle() {
        ModelChecker checker = new ModelChecker(cyclicModel);
        
        // Property: eventually value becomes high
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.FINALLY,
            state -> "high".equals(state.getProperty("value"))
        );
        
        assertTrue(checker.verify(property), "Value should eventually become high in cycle");
    }
        
    @Test
    public void testNextHolds() {
        ModelChecker checker = new ModelChecker(simpleModel);
        
        // Property: next state has flag=true
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.NEXT,
            state -> "true".equals(state.getProperty("flag"))
        );
        
        assertTrue(checker.verify(property), "Next state (S1) should have flag=true");
    }
    
    @Test
    public void testNextViolated() {
        ModelChecker checker = new ModelChecker(simpleModel);
        
        // Property: next state has counter=0 (it's actually 1)
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.NEXT,
            state -> "0".equals(state.getProperty("counter"))
        );
        
        assertFalse(checker.verify(property), "Next state has counter=1, not 0");
    }
    
    @Test
    public void testNextWithNoSuccessors() {
        SystemModel deadEndModel = new SystemModel();
        State alone = new State("Alone", Map.of("status", "isolated"));
        deadEndModel.addState(alone);
        deadEndModel.setInitialState(alone);
        
        ModelChecker checker = new ModelChecker(deadEndModel);
        
        // Property: next state has any property (vacuously true with no successors)
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.NEXT,
            state -> false  // Even a false predicate is vacuously true with no next states
        );
        
        assertTrue(checker.verify(property), "Next property should be vacuously true with no successors");
    }
        
    @Test
    public void testUntilHolds() {
        ModelChecker checker = new ModelChecker(simpleModel);
        
        // Property: flag=false until counter=2
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.UNTIL,
            state -> "false".equals(state.getProperty("flag")),
            state -> "2".equals(state.getProperty("counter"))
        );
        
        assertTrue(checker.verify(property), "Flag is false in S0 until counter reaches 2 in S2");
    }
    
    @Test
    public void testUntilViolated() {
        ModelChecker checker = new ModelChecker(simpleModel);
        
        // Property: flag=true until counter=10 (counter never reaches 10)
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.UNTIL,
            state -> "true".equals(state.getProperty("flag")),
            state -> "10".equals(state.getProperty("counter"))
        );
        
        assertFalse(checker.verify(property), "Second condition never becomes true");
    }
    
    @Test
    public void testUntilImmediateSatisfaction() {
        ModelChecker checker = new ModelChecker(simpleModel);
        
        // Property: anything until counter=0 (immediately satisfied)
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.UNTIL,
            state -> true,
            state -> "0".equals(state.getProperty("counter"))
        );
        
        assertTrue(checker.verify(property), "Until satisfied immediately in initial state");
    }
        
    @Test
    public void testVerifyWithoutInitialState() {
        SystemModel emptyModel = new SystemModel();
        State s = new State("S", Map.of());
        emptyModel.addState(s);
        // Don't set initial state
        
        ModelChecker checker = new ModelChecker(emptyModel);
        LTLProperty property = new LTLProperty(
            LTLProperty.Operator.GLOBALLY,
            state -> true
        );
        
        assertThrows(IllegalStateException.class, () -> {
            checker.verify(property);
        }, "Should throw exception when initial state not set");
    }
        
    @Test
    public void testTrafficLightScenario() {
        // Create simple traffic light: Green -> Yellow -> Red
        SystemModel traffic = new SystemModel();
        State green = new State("Green", Map.of("light", "green"));
        State yellow = new State("Yellow", Map.of("light", "yellow"));
        State red = new State("Red", Map.of("light", "red"));
        
        traffic.addState(green);
        traffic.addState(yellow);
        traffic.addState(red);
        traffic.addTransition(new Transition(green, yellow));
        traffic.addTransition(new Transition(yellow, red));
        traffic.setInitialState(green);
        
        ModelChecker checker = new ModelChecker(traffic);
        
        // Test: eventually reaches red
        LTLProperty eventuallyRed = new LTLProperty(
            LTLProperty.Operator.FINALLY,
            state -> "red".equals(state.getProperty("light"))
        );
        assertTrue(checker.verify(eventuallyRed), "Traffic light should eventually reach red");
        
        // Test: next state is yellow
        LTLProperty nextYellow = new LTLProperty(
            LTLProperty.Operator.NEXT,
            state -> "yellow".equals(state.getProperty("light"))
        );
        assertTrue(checker.verify(nextYellow), "Next state after green should be yellow");
        
        // Test: valid colors globally
        LTLProperty validColors = new LTLProperty(
            LTLProperty.Operator.GLOBALLY,
            state -> {
                String light = state.getProperty("light");
                return "green".equals(light) || "yellow".equals(light) || "red".equals(light);
            }
        );
        assertTrue(checker.verify(validColors), "All states should have valid traffic light colors");
    }
}
