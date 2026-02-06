package verification.examples;

import verification.*;
import java.util.Map;

public class MutualExclusionExample {
    
    public static void main(String[] args) {
        System.out.println("=== Mutual Exclusion Protocol Verification ===\n");
        
        // Create the mutual exclusion system model
        SystemModel mutex = createMutexModel();
        
        System.out.println("Model created:");
        System.out.println(mutex);
        System.out.println("\nReachable states: " + mutex.getReachableStates().size());
        System.out.println();
        
        // Create model checker
        ModelChecker checker = new ModelChecker(mutex);
        
        // Property 1: Safety - Never both in critical section
        System.out.println("Property 1: G(¬(p1=critical ∧ p2=critical)) - Mutual Exclusion");
        LTLProperty mutualExclusion = new LTLProperty(
            LTLProperty.Operator.GLOBALLY,
            state -> {
                boolean p1Critical = "critical".equals(state.getProperty("p1"));
                boolean p2Critical = "critical".equals(state.getProperty("p2"));
                return !(p1Critical && p2Critical); // NOT both critical
            }
        );
        boolean result1 = checker.verify(mutualExclusion);
        System.out.println("Result: " + (result1 ? "✓ HOLDS" : "✗ VIOLATED"));
        System.out.println("Explanation: Safety property - at most one process in critical section.\n");
        
        // Property 2: Process 1 eventually enters critical section
        System.out.println("Property 2: F(p1 = critical) - Process 1 eventually enters critical");
        LTLProperty p1EventuallyCritical = new LTLProperty(
            LTLProperty.Operator.FINALLY,
            state -> "critical".equals(state.getProperty("p1"))
        );
        boolean result2 = checker.verify(p1EventuallyCritical);
        System.out.println("Result: " + (result2 ? "✓ HOLDS" : "✗ VIOLATED"));
        System.out.println("Explanation: Liveness property - process 1 can eventually access critical section.\n");
        
        // Property 3: At least one process eventually enters critical section
        System.out.println("Property 3: F(p1=critical ∨ p2=critical) - Someone eventually critical");
        LTLProperty someoneCritical = new LTLProperty(
            LTLProperty.Operator.FINALLY,
            state -> {
                boolean p1Critical = "critical".equals(state.getProperty("p1"));
                boolean p2Critical = "critical".equals(state.getProperty("p2"));
                return p1Critical || p2Critical;
            }
        );
        boolean result3 = checker.verify(someoneCritical);
        System.out.println("Result: " + (result3 ? "✓ HOLDS" : "✗ VIOLATED"));
        System.out.println("Explanation: System makes progress - someone accesses critical section.\n");
        
        // Property 4: Both processes are idle until someone becomes critical
        System.out.println("Property 4: (both idle) U (someone critical) - Idle until progress");
        LTLProperty idleUntilCritical = new LTLProperty(
            LTLProperty.Operator.UNTIL,
            state -> "idle".equals(state.getProperty("p1")) && "idle".equals(state.getProperty("p2")),
            state -> "critical".equals(state.getProperty("p1")) || "critical".equals(state.getProperty("p2"))
        );
        boolean result4 = checker.verify(idleUntilCritical);
        System.out.println("Result: " + (result4 ? "✓ HOLDS" : "✗ VIOLATED"));
        System.out.println("Explanation: Starting from idle, system remains idle until progress is made.\n");
        
        // Property 5: Globally at least one process is idle
        System.out.println("Property 5: G(p1=idle ∨ p2=idle) - Always someone idle");
        LTLProperty alwaysSomeoneIdle = new LTLProperty(
            LTLProperty.Operator.GLOBALLY,
            state -> {
                boolean p1Idle = "idle".equals(state.getProperty("p1"));
                boolean p2Idle = "idle".equals(state.getProperty("p2"));
                return p1Idle || p2Idle;
            }
        );
        boolean result5 = checker.verify(alwaysSomeoneIdle);
        System.out.println("Result: " + (result5 ? "✓ HOLDS" : "✗ VIOLATED"));
        System.out.println("Explanation: In this simple model, at least one process is always idle.\n");
        
        System.out.println("=== Verification Complete ===");
    }
    
   
    private static SystemModel createMutexModel() {
        SystemModel model = new SystemModel();
        
        // Create states representing (P1 status, P2 status)
        State idle_idle = new State("Idle_Idle", 
            Map.of("p1", "idle", "p2", "idle"));
        
        State waiting1_idle = new State("Waiting1_Idle", 
            Map.of("p1", "waiting", "p2", "idle"));
        
        State critical1_idle = new State("Critical1_Idle", 
            Map.of("p1", "critical", "p2", "idle"));
        
        State idle_waiting2 = new State("Idle_Waiting2", 
            Map.of("p1", "idle", "p2", "waiting"));
        
        State idle_critical2 = new State("Idle_Critical2", 
            Map.of("p1", "idle", "p2", "critical"));
        
        // Add all states
        model.addState(idle_idle);
        model.addState(waiting1_idle);
        model.addState(critical1_idle);
        model.addState(idle_waiting2);
        model.addState(idle_critical2);
        
        // Add transitions
        // Process 1 requests access
        model.addTransition(new Transition(idle_idle, waiting1_idle, "p1_request"));
        model.addTransition(new Transition(waiting1_idle, critical1_idle, "p1_enter"));
        model.addTransition(new Transition(critical1_idle, idle_idle, "p1_exit"));
        
        // Process 2 requests access
        model.addTransition(new Transition(idle_idle, idle_waiting2, "p2_request"));
        model.addTransition(new Transition(idle_waiting2, idle_critical2, "p2_enter"));
        model.addTransition(new Transition(idle_critical2, idle_idle, "p2_exit"));
        
        // Set initial state (both processes idle)
        model.setInitialState(idle_idle);
        
        return model;
    }
}
