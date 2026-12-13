package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.stream.Stream;

class CompactCIHashMap_useCopyIterator_Test {

    private TestableCompactCIHashMap<String, Integer> map;

    /**
     * Concrete subclass exposing the protected {@code useCopyIterator()} method as public.
     */
    private static class TestableCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {

        @Override
        public boolean useCopyIterator() {
            return super.useCopyIterator();
        }
    }

    /**
     * Subclass that overrides {@code useCopyIterator()} to return {@code true}.
     */
    private static class OverriddenTrueCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {

        @Override
        public boolean useCopyIterator() {
            return true;
        }

        /**
         * Public wrapper for the overridden method.
         */
        public boolean callUseCopyIterator() {
            return useCopyIterator();
        }
    }

    /**
     * Subclass exposing a method that explicitly calls {@code super.useCopyIterator()}.
     * Useful when the instance is referenced via a superclass type.
     */
    private static class SuperCallerCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {

        @Override
        public boolean useCopyIterator() {
            // still the base implementation
            return super.useCopyIterator();
        }

        /**
         * Public wrapper that forwards to the protected method in the immediate superclass.
         */
        public boolean callSuperUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    /**
     * Simple holder for a parameterized test scenario.
     */
    private static class UseCopyIteratorScenario {

        final String description;

        final java.util.function.Function<TestableCompactCIHashMap<String, Integer>, Boolean> action;

        final boolean expected;

        UseCopyIteratorScenario(String description, java.util.function.Function<TestableCompactCIHashMap<String, Integer>, Boolean> action, boolean expected) {
            this.description = description;
            this.action = action;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        map = new TestableCompactCIHashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        map = null;
    }

    private static Stream<UseCopyIteratorScenario> provideScenariosForBaseBehavior() {
        return Stream.of(new UseCopyIteratorScenario("direct call", (m) -> m.useCopyIterator(), false), new UseCopyIteratorScenario("reflection", (m) -> {
            try {
                Method meth = CompactCIHashMap.class.getDeclaredMethod("useCopyIterator");
                meth.setAccessible(true);
                return (boolean) meth.invoke(m);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, false), new UseCopyIteratorScenario("after population", (m) -> {
            m.put("k1", 1);
            m.put("k2", 2);
            return m.useCopyIterator();
        }, false));
    }

    @Test
    @DisplayName("useCopyIterator() should always return false")
    void testUseCopyIteratorReturnsFalse() {
        // GIVEN: a freshly constructed CompactCIHashMap (via the testable subclass)
        // WHEN: the protected method is invoked through the public wrapper
        boolean result = map.useCopyIterator();
        // THEN: the result must be false as per the implementation contract
        assertFalse(result, "CompactCIHashMap.useCopyIterator() is expected to return false");
    }

    @Test
    @DisplayName("useCopyIterator() should always return false (direct call)")
    void testUseCopyIteratorReturnsFalse_direct() {
        // GIVEN a freshly constructed map (via the testable subclass)
        // WHEN the protected method is invoked through the public wrapper
        boolean result = map.useCopyIterator();
        // THEN the result must be false
        assertFalse(result, "CompactCIHashMap.useCopyIterator() is expected to return false");
    }

    @Test
    @DisplayName("useCopyIterator() invoked reflectively should return false")
    void testUseCopyIteratorReturnsFalse_reflection() throws Exception {
        // GIVEN an instance of the concrete subclass
        Method m = CompactCIHashMap.class.getDeclaredMethod("useCopyIterator");
        // bypass protected visibility
        m.setAccessible(true);
        // WHEN invoking via reflection
        boolean result = (boolean) m.invoke(map);
        // THEN the result must still be false
        assertFalse(result, "Reflective call to useCopyIterator() should return false");
    }

    @Test
    @DisplayName("useCopyIterator() returns false after map is populated")
    void testUseCopyIteratorReturnsFalse_afterPopulation() {
        // GIVEN a map filled with some entries (inherited put method)
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);
        // WHEN the method is called
        boolean result = map.useCopyIterator();
        // THEN it must still be false
        assertFalse(result, "useCopyIterator() must remain false regardless of map contents");
    }

    @Test
    @DisplayName("Overridden useCopyIterator() returning true works via public wrapper")
    void testOverriddenUseCopyIterator_returnsTrue_direct() {
        // GIVEN a subclass that overrides the method to return true
        OverriddenTrueCompactCIHashMap<String, Integer> overridden = new OverriddenTrueCompactCIHashMap<>();
        // WHEN invoking the overridden method through its public wrapper
        boolean result = overridden.callUseCopyIterator();
        // THEN the result must be true
        assertTrue(result, "Overridden useCopyIterator() should return true");
    }

    @Test
    @DisplayName("Overridden useCopyIterator() returning !super.useCopyIterator() yields true")
    void testOverriddenUseCopyIterator_negatedSuper() {
        // GIVEN a subclass that returns !super.useCopyIterator()
        CompactCIHashMap<String, Integer> negated = new CompactCIHashMap<String, Integer>() {

            @Override
            public boolean useCopyIterator() {
                // base returns false → this returns true
                return !super.useCopyIterator();
            }

            public boolean call() {
                return useCopyIterator();
            }
        };
        // WHEN invoking the method
        boolean result = ((CompactCIHashMap<String, Integer>) negated).useCopyIterator();
        // THEN the result must be true
        assertTrue(result, "Negated override should return true because base is false");
    }

    @Test
    @DisplayName("Reflective call to overridden useCopyIterator() returns true")
    void testOverriddenUseCopyIterator_reflection() throws Exception {
        // GIVEN an instance of the subclass that overrides to true
        OverriddenTrueCompactCIHashMap<String, Integer> overridden = new OverriddenTrueCompactCIHashMap<>();
        // Obtain the overridden method via reflection (declared in the subclass)
        Method m = OverriddenTrueCompactCIHashMap.class.getDeclaredMethod("useCopyIterator");
        m.setAccessible(true);
        // WHEN invoking reflectively
        boolean result = (boolean) m.invoke(overridden);
        // THEN it must be true
        assertTrue(result, "Reflective invocation of overridden method should return true");
    }

    @Test
    @DisplayName("Calling useCopyIterator() via CompactMap reference returns false")
    void testUseCopyIterator_viaCompactMapReference() {
        // GIVEN a reference typed as the direct superclass CompactMap
        CompactMap<String, Integer> superRef = new SuperCallerCompactCIHashMap<>();
        // WHEN invoking the public wrapper that forwards to super.useCopyIterator()
        boolean result = ((SuperCallerCompactCIHashMap<String, Integer>) superRef).callSuperUseCopyIterator();
        // THEN the result must be false
        assertFalse(result, "Calling via CompactMap reference should still return false");
    }

    @Test
    @DisplayName("Calling useCopyIterator() via raw Map reference returns false")
    void testUseCopyIterator_viaRawMapReference() {
        // GIVEN a raw Map reference
        @SuppressWarnings("rawtypes")
        Map rawMap = new SuperCallerCompactCIHashMap<>();
        // WHEN invoking the public wrapper (cast back to the concrete subclass)
        boolean result = ((SuperCallerCompactCIHashMap<?, ?>) rawMap).callSuperUseCopyIterator();
        // THEN the result must be false
        assertFalse(result, "Calling via raw Map reference should still return false");
    }

    @Test
    @DisplayName("useCopyIterator() after clear() still returns false")
    void testUseCopyIterator_afterClear() {
        // GIVEN a populated map
        map.put("A", 10);
        map.put("B", 20);
        map.put("C", 30);
        // WHEN the map is cleared
        map.clear();
        // THEN useCopyIterator() must still be false
        assertFalse(map.useCopyIterator(), "useCopyIterator() must remain false after map.clear()");
    }

    @Test
    @DisplayName("useCopyIterator() after incremental removals still returns false")
    void testUseCopyIterator_afterRemovals() {
        // GIVEN a map with entries
        map.put("X", 1);
        map.put("Y", 2);
        map.put("Z", 3);
        // WHEN entries are removed one by one
        map.remove("X");
        map.remove("Y");
        map.remove("Z");
        // THEN the method still returns false
        assertFalse(map.useCopyIterator(), "useCopyIterator() must remain false after removing all entries");
    }

    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("provideScenariosForBaseBehavior")
    @DisplayName("Parameterized base‑behavior scenarios")
    void testBaseBehaviorParameterized(UseCopyIteratorScenario scenario) {
        // GIVEN a fresh map
        TestableCompactCIHashMap<String, Integer> instance = new TestableCompactCIHashMap<>();
        // WHEN executing the scenario-specific action
        boolean result = scenario.action.apply(instance);
        // THEN verify the expected outcome
        if (scenario.expected) {
            assertTrue(result, scenario.description);
        } else {
            assertFalse(result, scenario.description);
        }
    }
}
