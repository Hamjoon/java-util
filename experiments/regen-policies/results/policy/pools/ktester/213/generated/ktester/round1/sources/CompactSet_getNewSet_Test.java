package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactSet_getNewSet_Test {

    private ExposedCompactSet<String> compactSet;

    /**
     * Simple concrete subclass that makes the protected method publicly accessible.
     */
    private static class ExposedCompactSet<E> extends CompactSet<E> {

        /**
         * Expose the protected method for testing.
         */
        @Override
        public Set<E> getNewSet() {
            return super.getNewSet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        compactSet = new ExposedCompactSet<>();
        compactSet = new ExposedCompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC – not strictly required.
        compactSet = null;
        compactSet = null;
    }

    /* Helper to build a map from var‑args (key, value, key, value, …).       */
    private static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put((String) kv[i], kv[i + 1]);
        }
        return m;
    }

    /**
     * Ordering & case‑sensitivity handling.
     */
    static Stream<Arguments> orderingAndCaseSensitivityProvider() {
        return Stream.of(// null config → default HashSet
        Arguments.of(null, HashSet.class, "When no configuration is supplied the method should fall back to the default implementation (HashSet)."), // insertion ordering → LinkedHashSet
        Arguments.of(map("ordering", "insertion"), LinkedHashSet.class, "When the config contains ordering = \"insertion\" the method must create a LinkedHashSet to preserve insertion order."), // sorted ordering, no comparator → TreeSet (natural order)
        Arguments.of(map("ordering", "sorted"), TreeSet.class, "When ordering = \"sorted\" and no explicit comparator is supplied the method must return a TreeSet that uses the natural ordering of the elements."), // sorted ordering with comparator → TreeSet with that comparator
        Arguments.of(map("ordering", "sorted", "comparator", "java.lang.String.CASE_INSENSITIVE_ORDER"), TreeSet.class, "When ordering = \"sorted\" and a comparator is supplied the method must create a TreeSet that uses the supplied comparator (case‑insensitive for Strings)."), // caseSensitive = false (ordering defaults to sorted) → TreeSet with CASE_INSENSITIVE_ORDER
        Arguments.of(map("caseSensitive", false), TreeSet.class, "When caseSensitive = false (and ordering defaults to \"sorted\") the method must produce a case‑insensitive set, i.e. a TreeSet with String.CASE_INSENSITIVE_ORDER."));
    }

    /**
     * Additional scenarios (empty config, mixed flags, invalid comparator, etc.).
     */
    static Stream<Arguments> additionalScenariosProvider() {
        return Stream.of(// empty config → default HashSet
        Arguments.of(map(), HashSet.class, "An empty configuration map should be treated the same as a null config and fall back to the default HashSet implementation."), // insertion ordering + caseSensitive false → LinkedHashSet (case flag ignored)
        Arguments.of(map("ordering", "insertion", "caseSensitive", false), LinkedHashSet.class, "When ordering is explicitly set to \"insertion\", the case‑sensitivity flag must be ignored and a LinkedHashSet should be created to preserve insertion order."), // sorted ordering + caseSensitive true → TreeSet natural ordering
        Arguments.of(map("ordering", "sorted", "caseSensitive", true), TreeSet.class, "With ordering \"sorted\" and caseSensitive true, the method must produce a TreeSet that uses the natural ordering of the elements (no special comparator)."), // sorted ordering + non‑existent comparator class → IllegalArgumentException
        Arguments.of(map("ordering", "sorted", "comparator", "non.existent.Class"), IllegalArgumentException.class, "If the comparator class name cannot be resolved, getNewSet should throw an IllegalArgumentException indicating the configuration is invalid."), // sorted ordering + comparator that does not implement Comparator → IllegalArgumentException
        Arguments.of(map("ordering", "sorted", "comparator", "java.lang.Integer"), IllegalArgumentException.class, "When the supplied comparator class does not implement java.util.Comparator, the method must reject the configuration with an IllegalArgumentException."), // ordering = null → IllegalArgumentException
        Arguments.of(map("ordering", null), IllegalArgumentException.class, "A null value for the ordering key is not a valid option and should cause an IllegalArgumentException."), // only caseSensitive = true (ordering omitted) → default sorted → TreeSet natural
        Arguments.of(map("caseSensitive", true), TreeSet.class, "When only caseSensitive is true and ordering is omitted, the default ordering (\"sorted\") is used, resulting in a TreeSet with natural ordering."));
    }

    /**
     * Invalid config value types (wrong data types, nulls, empty strings).
     */
    static Stream<Arguments> invalidValueTypesProvider() {
        return Stream.of(Arguments.of(map("caseSensitive", "yes"), IllegalArgumentException.class, "When caseSensitive is not a boolean (e.g., a string), getNewSet should throw IllegalArgumentException."), Arguments.of(map("ordering", 123), IllegalArgumentException.class, "When ordering value is not a string (e.g., an integer), getNewSet should throw IllegalArgumentException."), Arguments.of(map("comparator", null), IllegalArgumentException.class, "A null comparator value is invalid and should cause IllegalArgumentException."), Arguments.of(map("ordering", ""), IllegalArgumentException.class, "An empty string for ordering is not a recognized option, leading to IllegalArgumentException."), Arguments.of(map("caseSensitive", null), IllegalArgumentException.class, "A null value for caseSensitive is invalid and should result in IllegalArgumentException."));
    }

    /**
     * Comparator class issues (interface, no‑arg‑constructor missing).
     */
    static Stream<Arguments> comparatorClassIssuesProvider() {
        return Stream.of(// comparator = interface
        Arguments.of(map("ordering", "sorted", "comparator", "java.util.Comparator"), IllegalArgumentException.class, "Comparator specified as an interface (java.util.Comparator) cannot be instantiated; getNewSet should throw IllegalArgumentException."), // comparator class exists but has no accessible no‑arg constructor
        Arguments.of(map("ordering", "sorted", "comparator", "java.util.Collections$ReverseOrderComparator"), IllegalArgumentException.class, "Comparator class exists but has no accessible no‑arg constructor (package‑private); getNewSet should throw IllegalArgumentException."));
    }

    @Test
    void getNewSet_returnsNonNullEmptySet() {
        Set<String> newSet = compactSet.getNewSet();
        assertNotNull(newSet, "getNewSet() should never return null");
        assertTrue(newSet.isEmpty(), "The newly created set must be empty");
    }

    @Test
    void getNewSet_returnsDistinctInstances() {
        Set<String> first = compactSet.getNewSet();
        Set<String> second = compactSet.getNewSet();
        assertNotSame(first, second, "Each call to getNewSet() should produce a new Set instance");
        assertTrue(first.isEmpty() && second.isEmpty(), "Both sets should be empty initially");
    }

    @Test
    void modificationsToReturnedSetDoNotAffectCompactSet() {
        // Populate the CompactSet with a few values.
        compactSet.add("alpha");
        compactSet.add("beta");
        // Obtain a fresh Set from the protected method.
        Set<String> newSet = compactSet.getNewSet();
        // Mutate the returned set.
        newSet.add("gamma");
        newSet.add("delta");
        // Verify that the CompactSet's contents are unchanged.
        assertEquals(2, compactSet.size(), "Original CompactSet size must remain unchanged");
        assertTrue(compactSet.contains("alpha"));
        assertTrue(compactSet.contains("beta"));
        assertFalse(compactSet.contains("gamma"));
        assertFalse(compactSet.contains("delta"));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("orderingAndCaseSensitivityProvider")
    void testOrderingAndCaseSensitivity(Object config, Class<?> expectedClass, String description) {
        // Apply configuration (if any) and invoke getNewSet()
        Set<String> result = invokeGetNewSet(config);
        assertNotNull(result, "Resulting set must not be null");
        assertEquals(expectedClass, result.getClass(), "Expected set implementation: " + expectedClass.getSimpleName());
        // Additional checks for TreeSet with a comparator
        if (result instanceof TreeSet) {
            Comparator<?> cmp = ((TreeSet<?>) result).comparator();
            if (config instanceof Map) {
                Map<?, ?> cfg = (Map<?, ?>) config;
                // Cases where a comparator is explicitly supplied
                if ("java.lang.String.CASE_INSENSITIVE_ORDER".equals(cfg.get("comparator")) || Boolean.FALSE.equals(cfg.get("caseSensitive"))) {
                    assertEquals(String.CASE_INSENSITIVE_ORDER, cmp, "TreeSet should use String.CASE_INSENSITIVE_ORDER comparator");
                } else {
                    // When no comparator is defined, natural ordering (comparator == null)
                    assertNull(cmp, "TreeSet without explicit comparator must have null comparator (natural ordering)");
                }
            }
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalScenariosProvider")
    void testAdditionalScenarios(Object config, Class<?> expectedOrException, String description) {
        if (expectedOrException == IllegalArgumentException.class) {
            assertThrows(IllegalArgumentException.class, () -> invokeGetNewSet(config), "Expected IllegalArgumentException for config: " + config);
        } else {
            Set<String> result = invokeGetNewSet(config);
            assertNotNull(result);
            assertEquals(expectedOrException, result.getClass(), "Unexpected Set implementation for config: " + config);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidValueTypesProvider")
    void testInvalidValueTypes(Object config, Class<?> expectedException, String description) {
        assertThrows(expectedException.asSubclass(Throwable.class), () -> invokeGetNewSet(config), "Invalid config should trigger exception");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("comparatorClassIssuesProvider")
    void testComparatorClassIssues(Object config, Class<?> expectedException, String description) {
        assertThrows(expectedException.asSubclass(Throwable.class), () -> invokeGetNewSet(config), "Comparator class issue should trigger exception");
    }

    /**
     * Applies the supplied configuration (if any) to {@link #compactSet},
     * then calls the exposed {@code getNewSet()} method and returns the result.
     *
     * @param config either {@code null} or a {@link Map} with configuration entries
     * @return the newly created {@link Set}
     */
    @SuppressWarnings("unchecked")
    private Set<String> invokeGetNewSet(Object config) {
        CompactSet<String> cs = compactSet;
        if (config != null) {
            // The API expects a Map<String,Object>
            cs = cs.withConfig((Map<String, Object>) config);
        }
        // Cast back to the exposed subclass to call the public wrapper.
        return ((ExposedCompactSet<String>) cs).getNewSet();
    }
}
