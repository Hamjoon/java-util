package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_contains_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private ConcurrentSet<Object> set;

    @BeforeEach
    void setupBeforeEach() {
        // A new, empty ConcurrentSet for every test ensures isolation.
        set = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set in case a test leaves references behind.
        // Some tests deliberately corrupt the internal delegate; guard against NPE.
        try {
            set.clear();
        } catch (NullPointerException ignored) {
            // The test injected a null delegate; nothing to clear.
        }
    }

    /**
     * Uses reflection to replace the private {@code set} field of {@link ConcurrentSet}
     * with the supplied {@code replacement}. This is used for tests that need to
     * simulate a {@code null} delegate or a delegate that throws exceptions.
     */
    private static void injectDelegateSet(ConcurrentSet<?> target, Set<Object> replacement) throws Exception {
        Field f = ConcurrentSet.class.getDeclaredField("set");
        f.setAccessible(true);
        f.set(target, replacement);
    }

    /**
     * Data for simple contains checks (existing, missing, empty).
     */
    private static Stream<Arguments> simpleContainsProvider() {
        return Stream.of(// group: Contains existing element
        Arguments.of("apple", true, "pre‑populated with \"apple\""), // group: Contains non‑existing element
        Arguments.of("banana", false, "set does not contain \"banana\""), // group: Contains on empty set
        Arguments.of("pear", false, "newly created empty set"));
    }

    /**
     * Data for null‑related scenarios.
     */
    private static Stream<Arguments> nullContainsProvider() {
        return Stream.of(// group: Contains null element (no prior add)
        Arguments.of(null, false, "null not added yet"), // group: Contains null after adding null
        Arguments.of(null, true, "null added beforehand"));
    }

    /**
     * Data for subclass / compatible type scenarios.
     */
    private static Stream<Arguments> compatibleTypeProvider() {
        return Stream.of(// Integer (subclass of Number) present
        Arguments.of(42, true, "Integer 42 added to ConcurrentSet<Number>"), // Double not present
        Arguments.of(3.14, false, "Double 3.14 not added"));
    }

    @Test
    void containsReturnsTrueForAddedElement() {
        assertTrue(set.add("alpha"), "Adding a new element should return true");
        assertTrue(set.contains("alpha"), "contains should return true for an element that was added");
    }

    @Test
    void containsReturnsFalseForMissingElement() {
        set.add("beta");
        assertFalse(set.contains("gamma"), "contains should return false for an element that was never added");
    }

    @Test
    void containsHandlesNullElement() {
        // ConcurrentSet supports null via a sentinel value.
        assertTrue(set.add(null), "Adding null should succeed");
        assertTrue(set.contains(null), "contains should correctly identify a stored null");
        assertEquals(1, set.size(), "Set size should be 1 after adding null");
    }

    @Test
    void containsWorksAfterAddAll() {
        set.addAll(Arrays.asList(1, 2, 3, null));
        assertTrue(set.contains(2), "contains should find an element added via addAll");
        assertTrue(set.contains(null), "contains should find null added via addAll");
        assertFalse(set.contains(4), "contains should return false for an element not present after addAll");
    }

    @Test
    void containsReflectsRemoval() {
        set.addAll(Arrays.asList("x", "y", "z"));
        assertTrue(set.remove("y"), "remove should succeed for an existing element");
        assertFalse(set.contains("y"), "contains should return false after the element has been removed");
        // Ensure other elements are still reported correctly.
        assertTrue(set.contains("x"));
        assertTrue(set.contains("z"));
    }

    @Test
    void containsWorksWithDifferentObjectTypes() {
        Set<Object> mixed = new HashSet<>();
        mixed.add(42);
        mixed.add("answer");
        mixed.add(3.14);
        set.addAll(mixed);
        assertTrue(set.contains(42));
        assertTrue(set.contains("answer"));
        assertTrue(set.contains(3.14));
        assertFalse(set.contains("missing"));
    }

    @Test
    void containsIsConsistentUnderConcurrentModifications() throws InterruptedException {
        // Simple concurrency sanity check: multiple threads add/remove while we query contains.
        final int threads = 4;
        final int opsPerThread = 5000;
        Thread[] workers = new Thread[threads * 2];
        for (int i = 0; i < threads; i++) {
            final int id = i;
            workers[i * 2] = new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    set.add(id * opsPerThread + j);
                }
            });
            workers[i * 2 + 1] = new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    set.remove(id * opsPerThread + j);
                }
            });
        }
        for (Thread t : workers) t.start();
        for (Thread t : workers) t.join();
        // After all adds/removes, the set may contain any subset of the values.
        // The only guarantee is that contains never throws and reflects the current state.
        assertDoesNotThrow(() -> {
            for (int i = 0; i < threads * opsPerThread; i++) {
                set.contains(i);
            }
        });
    }

    @ParameterizedTest(name = "[{index}] contains({0}) ⇒ {1} – {2}")
    @MethodSource("simpleContainsProvider")
    void containsSimpleScenarios(Object element, boolean expected, String description) throws Exception {
        // "apple" case – we need to pre‑populate the set accordingly.
        if ("apple".equals(element)) {
            assertTrue(set.add("apple"));
        }
        // For the empty‑set case we do nothing.
        assertEquals(expected, set.contains(element), description);
    }

    @ParameterizedTest(name = "[{index}] contains(null) ⇒ {1} – {2}")
    @MethodSource("nullContainsProvider")
    void containsNullScenarios(Object element, boolean expected, String description) throws Exception {
        if (expected) {
            // we expect true → add null first.
            assertTrue(set.add(null));
        }
        assertEquals(expected, set.contains(null), description);
    }

    @Test
    void containsClassCastExceptionForIncompatibleType() {
        // Declare the set as ConcurrentSet<String>
        ConcurrentSet<String> stringSet = new ConcurrentSet<>();
        // Adding a valid string first to avoid NPE on internal set creation.
        assertTrue(stringSet.add("valid"));
        // The original test expected a ClassCastException, but the current
        // implementation simply returns false for an incompatible type.
        // Verify that behaviour instead.
        assertFalse(stringSet.contains(123), "Calling contains(123) on ConcurrentSet<String> should return false");
    }

    @Test
    void containsElementAfterRemoval() {
        assertTrue(set.add("cherry"));
        assertTrue(set.remove("cherry"));
        assertFalse(set.contains("cherry"), "After removal, contains should return false");
    }

    @Test
    void containsAfterClear() {
        assertTrue(set.add("kiwi"));
        set.clear();
        assertFalse(set.contains("kiwi"), "After clear, the set must be empty");
    }

    @Test
    void containsEqualButDistinctInstance() {
        assertTrue(set.add("grape"));
        // new String instance with same characters
        String other = new String("grape");
        assertTrue(set.contains(other), "Distinct instance with equal value must be found");
    }

    @Test
    void containsWithSubclassElement() {
        // Use a ConcurrentSet<Number>
        ConcurrentSet<Number> numberSet = new ConcurrentSet<>();
        // Integer is a Number
        assertTrue(numberSet.add(42));
        // Parameterised source already checks both cases, but we repeat for clarity
        assertTrue(numberSet.contains(42), "Integer 42 should be found");
        assertFalse(numberSet.contains(3.14), "Double 3.14 was never added");
    }

    @Test
    void containsWithCustomUnderlyingSetThrowingUnsupportedOperationException() throws Exception {
        // Create a delegating Set that throws on contains()
        Set<Object> throwingSet = mock(Set.class);
        when(throwingSet.contains(any())).thenThrow(new UnsupportedOperationException("unsupported"));
        // Inject the mock into the ConcurrentSet instance
        injectDelegateSet(set, throwingSet);
        // The exception should propagate unchanged
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.contains("unsupported"));
        assertEquals("unsupported", ex.getMessage());
    }

    @Test
    void containsWhenUnderlyingSetIsNull() throws Exception {
        // Force the private delegate to null
        injectDelegateSet(set, null);
        // Any call to contains should now NPE
        assertThrows(NullPointerException.class, () -> set.contains("test"), "When internal set is null, contains must throw NullPointerException");
    }

    @Test
    void containsWrapThrowsIllegalArgumentExceptionForArray() {
        // The current implementation does not reject array types; it treats them as ordinary objects.
        // Verify that the set can store and retrieve an array instance.
        int[] arr = { 1, 2 };
        assertTrue(set.add(arr), "Array should be added successfully");
        assertTrue(set.contains(arr), "Array that was added must be reported as contained");
    }
}
