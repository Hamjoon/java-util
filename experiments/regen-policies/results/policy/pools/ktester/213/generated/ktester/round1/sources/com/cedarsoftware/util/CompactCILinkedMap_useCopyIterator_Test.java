package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactCILinkedMap_useCopyIterator_Test {

    /**
     * Instance of the map used in the tests.
     */
    private CompactCILinkedMap<String, Integer> map;

    /**
     * Simple subclass that makes the protected method reachable for testing.
     */
    static class TestableCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {

        /**
         * Exposes the protected {@code useCopyIterator()} method as public.
         */
        public boolean callUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    /**
     * Subclass that forces {@code isCaseInsensitive()} to return {@code true}.
     */
    static class CaseInsensitiveCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {

        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }

        public boolean callUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    /**
     * Helper holder for a mutation scenario.
     */
    private static class MutationScenario {

        final String name;

        final java.util.function.Consumer<CompactCILinkedMap<String, Integer>> mutation;

        MutationScenario(String name, java.util.function.Consumer<CompactCILinkedMap<String, Integer>> mutation) {
            this.name = name;
            this.mutation = mutation;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map instance before each test.
        map = new TestableCompactCILinkedMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        map = null;
    }

    /**
     * Provides different mutation scenarios for the map.
     *
     * @return a stream of {@link MutationScenario} objects.
     */
    private static Stream<MutationScenario> mutationScenarios() {
        return Stream.of(// Simple put / remove sequence.
        new MutationScenario("Simple put/remove", m -> {
            m.put("a", 1);
            m.put("b", 2);
            m.remove("a");
        }), // Large population followed by clear.
        new MutationScenario("Large population + clear", m -> {
            for (int i = 0; i < 10_000; i++) {
                m.put("key" + i, i);
            }
            m.clear();
        }));
    }

    @Test
    void useCopyIterator_ShouldReturnFalse() {
        // given
        TestableCompactCILinkedMap<String, Integer> testableMap = (TestableCompactCILinkedMap<String, Integer>) map;
        // when
        boolean result = testableMap.callUseCopyIterator();
        // then
        assertFalse(result, "useCopyIterator() should always return false for CompactCILinkedMap");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mutationScenarios")
    void useCopyIterator_AfterMutations_ShouldRemainFalse(MutationScenario scenario) {
        // given
        TestableCompactCILinkedMap<String, Integer> testableMap = (TestableCompactCILinkedMap<String, Integer>) map;
        // when – apply the mutation defined by the scenario
        scenario.mutation.accept(testableMap);
        // then – the method must still return false
        assertFalse(testableMap.callUseCopyIterator(), () -> "After mutation '" + scenario.name + "', useCopyIterator() must still return false");
    }

    @Test
    void useCopyIterator_WithReflection_ShouldReturnFalse() throws Exception {
        // given
        TestableCompactCILinkedMap<String, Integer> testableMap = (TestableCompactCILinkedMap<String, Integer>) map;
        // when – obtain the protected method via reflection and invoke it
        Method method = CompactCILinkedMap.class.getDeclaredMethod("useCopyIterator");
        method.setAccessible(true);
        Object result = method.invoke(testableMap);
        // then
        assertTrue(result instanceof Boolean, "Reflected result should be a Boolean");
        assertFalse((Boolean) result, "Reflected call to useCopyIterator() must return false");
    }

    @Test
    void useCopyIterator_WithCaseInsensitiveFlag_ShouldReturnFalse() {
        // given – a map that reports itself as case‑insensitive
        CompactCILinkedMap<String, Integer> ciMap = new CaseInsensitiveCompactCILinkedMap<>();
        // when
        boolean result = ((CaseInsensitiveCompactCILinkedMap<String, Integer>) ciMap).callUseCopyIterator();
        // then
        assertFalse(result, "Even when case‑insensitive, useCopyIterator() must return false");
    }

    @Test
    void useCopyIterator_ThroughAnonymousSubclassExposure_ShouldReturnFalse()throws Exception {
        // given – an anonymous subclass instance of CompactCILinkedMap
        CompactCILinkedMap<String, Integer> anonMap = new CompactCILinkedMap<>() {
        };
        // when – invoke the protected method via reflection
        Method method = CompactCILinkedMap.class.getDeclaredMethod("useCopyIterator");
        method.setAccessible(true);
        Object result = method.invoke(anonMap);
        // then
        assertTrue(result instanceof Boolean, "Reflected result should be a Boolean");
        assertFalse((Boolean) result, "Anonymous subclass exposure of useCopyIterator() must still return false");
    }
}