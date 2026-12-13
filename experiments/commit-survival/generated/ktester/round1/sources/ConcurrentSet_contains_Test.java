package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_contains_Test {

    /**
     * A shared instance used by the tests.
     */
    private static ConcurrentSet<String> sharedStringSet;

    private static ConcurrentSet<Integer> sharedIntegerSet;

    private static ConcurrentSet<Number> sharedNumberSet;

    private static ConcurrentSet<CustomKey> sharedCustomKeySet;

    /**
     * Simple key class with proper {@code equals} and {@code hashCode}
     * implementations so that two instances with the same logical value are
     * considered equal by the set.
     */
    private static final class CustomKey {

        private final String value;

        CustomKey(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomKey))
                return false;
            CustomKey that = (CustomKey) o;
            return Objects.equals(value, that.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }

        @Override
        public String toString() {
            return "CustomKey{" + "value='" + value + '\'' + '}';
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        sharedStringSet = new ConcurrentSet<>();
        sharedIntegerSet = new ConcurrentSet<>();
        sharedNumberSet = new ConcurrentSet<>();
        sharedCustomKeySet = new ConcurrentSet<>();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with an empty set.
        sharedStringSet.clear();
        sharedIntegerSet.clear();
        sharedNumberSet.clear();
        sharedCustomKeySet.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedStringSet = null;
        sharedIntegerSet = null;
        sharedNumberSet = null;
        sharedCustomKeySet = null;
    }

    /**
     * Supplies arguments for {@link #containsBranchCoverage}.
     */
    private static Stream<Arguments> branchCoverageProvider() {
        // 1. happy path – element present
        ConcurrentSet<String> setApple = new ConcurrentSet<>();
        setApple.add("apple");
        // 2. element absent
        ConcurrentSet<String> setNoBanana = new ConcurrentSet<>();
        setNoBanana.add("apple");
        // 3. null present
        ConcurrentSet<String> setWithNull = new ConcurrentSet<>();
        setWithNull.add(null);
        // 4. null absent
        ConcurrentSet<String> setWithoutNull = new ConcurrentSet<>();
        setWithoutNull.add("apple");
        // 5. ClassCastException – wrong generic type
        ConcurrentSet<Integer> intSet = new ConcurrentSet<>();
        intSet.add(1);
        // 6. empty set – any query returns false
        ConcurrentSet<String> emptySet = new ConcurrentSet<>();
        return Stream.of(Arguments.of(setApple, "apple", true, "The underlying set contains the element \"apple\" – should return true."), Arguments.of(setNoBanana, "banana", false, "The underlying set does not contain \"banana\" – should return false."), Arguments.of(setWithNull, null, true, "The set has a null entry – contains(null) must return true."), Arguments.of(setWithoutNull, null, false, "The set does not contain null – contains(null) must return false."), Arguments.of(intSet, "string", ClassCastException.class, "ConcurrentSet<Integer> receives a String – should throw ClassCastException."), Arguments.of(emptySet, "any", false, "The underlying set is empty – any call to contains must return false."));
    }

    private static Stream<Arguments> additionalTypeHandlingProvider() {
        // Integer set with value 42
        ConcurrentSet<Integer> intSet = new ConcurrentSet<>();
        intSet.add(42);
        // Number set with Double(3.14)
        ConcurrentSet<Number> numberSet = new ConcurrentSet<>();
        // autoboxed Double
        numberSet.add(3.14);
        // CustomKey set with one entry
        ConcurrentSet<CustomKey> customKeySet = new ConcurrentSet<>();
        customKeySet.add(new CustomKey("key1"));
        return Stream.of(Arguments.of(intSet, new Integer(42), true, "ConcurrentSet<Integer> contains 42 – another Integer(42) should be found."), Arguments.of(intSet, new Integer(99), false, "ConcurrentSet<Integer> does not contain 99 – should return false."), Arguments.of(numberSet, new Double(3.14), true, "ConcurrentSet<Number> contains Double(3.14) – another Double with same value should be found."), Arguments.of(numberSet, new Float(2.71f), false, "ConcurrentSet<Number> contains only Double(3.14) – Float(2.71) should not be found."), Arguments.of(customKeySet, new CustomKey("key1"), true, "ConcurrentSet<CustomKey> contains a key with logical value \"key1\" – another instance should be equal."), Arguments.of(customKeySet, new CustomKey("different"), false, "ConcurrentSet<CustomKey> does not contain a key with value \"different\" – should return false."));
    }

    @Test
    void containsShouldReturnTrueForExistingElement() {
        sharedStringSet.add("alpha");
        assertTrue(sharedStringSet.contains("alpha"), "contains should return true for an element that was added");
    }

    @Test
    void containsShouldReturnFalseForMissingElement() {
        sharedStringSet.add("beta");
        assertFalse(sharedStringSet.contains("gamma"), "contains should return false for an element that was never added");
    }

    @Test
    void containsShouldReflectRemoval() {
        sharedStringSet.add("delta");
        assertTrue(sharedStringSet.contains("delta"));
        sharedStringSet.remove("delta");
        assertFalse(sharedStringSet.contains("delta"), "contains should return false after the element has been removed");
    }

    @Test
    void containsShouldHandleNullElements() {
        // The ConcurrentSet implementation supports null via a sentinel.
        sharedStringSet.add(null);
        assertTrue(sharedStringSet.contains(null), "contains should return true for a null element that was added");
        assertFalse(sharedStringSet.contains("not-null"), "contains should return false for a non‑null element when only null is present");
    }

    @Test
    void containsShouldWorkWithDifferentObjectTypes() {
        sharedIntegerSet.add(42);
        // Passing a String to a Set<Integer> should not cause a ClassCastException;
        // the method should simply return false.
        assertFalse(sharedIntegerSet.contains("42"), "contains should return false when the object type differs from the set's generic type");
    }

    @Test
    void containsAllReliesOnContains() {
        // Verify that containsAll (which internally uses contains) behaves correctly.
        sharedStringSet.addAll(Arrays.asList("one", "two", "three"));
        assertTrue(sharedStringSet.containsAll(Arrays.asList("one", "two")), "containsAll should be true when all queried elements are present");
        assertFalse(sharedStringSet.containsAll(Arrays.asList("one", "four")), "containsAll should be false when at least one queried element is missing");
    }

    @Test
    void containsWorksCorrectlyWhenSetIsEmpty() {
        assertFalse(sharedStringSet.contains("anything"), "contains should return false on an empty set");
        assertFalse(sharedStringSet.contains(null), "contains should return false for null on an empty set");
    }

    @Test
    void containsWorksWithConcurrentHashMapBackedSet() {
        // The internal set is a ConcurrentHashMap key set; we verify that
        // contains works after a mixture of add and remove operations.
        for (int i = 0; i < 100; i++) {
            sharedIntegerSet.add(i);
        }
        for (int i = 0; i < 50; i++) {
            sharedIntegerSet.remove(i);
        }
        for (int i = 0; i < 50; i++) {
            assertFalse(sharedIntegerSet.contains(i), "Element " + i + " should have been removed");
        }
        for (int i = 50; i < 100; i++) {
            assertTrue(sharedIntegerSet.contains(i), "Element " + i + " should still be present");
        }
    }

    @Test
    void containsShouldReturnTrueForDuplicateAdds() {
        // Adding the same element twice does not change the set; contains must stay true.
        assertTrue(sharedStringSet.add("repeat"));
        // duplicate add returns false
        assertFalse(sharedStringSet.add("repeat"));
        assertTrue(sharedStringSet.contains("repeat"), "contains should still be true after attempting to add a duplicate");
    }

    @Test
    void containsShouldBeConsistentAfterClear() {
        sharedStringSet.addAll(Arrays.asList("x", "y", null));
        sharedStringSet.clear();
        assertFalse(sharedStringSet.contains("x"));
        assertFalse(sharedStringSet.contains(null));
        assertTrue(sharedStringSet.isEmpty(), "Set should be empty after clear operation");
    }

    /**
     * Parameterized test that covers the branch‑coverage group.
     *
     * @param set          the set instance to use (pre‑populated according to the case)
     * @param query        the argument passed to {@code contains}
     * @param expected     the expected outcome (true/false or exception class name)
     * @param description  human‑readable description of the scenario
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("branchCoverageProvider")
    void containsBranchCoverage(ConcurrentSet<?> set, Object query, Object expected, String description) {
        if (expected instanceof Class) {
            // Expect an exception
            assertThrows((Class<? extends Throwable>) expected, () -> set.contains(query), description);
        } else {
            boolean result = set.contains(query);
            assertEquals(expected, result, description);
        }
    }

    /**
     * Parameterized test for the “additional type handling” group.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("additionalTypeHandlingProvider")
    void containsAdditionalTypeHandling(ConcurrentSet<?> set, Object query, Object expected, String description) {
        boolean result = set.contains(query);
        assertEquals(expected, result, description);
    }

    /**
     * Test that exercising the exception scenario where the internal backing set is {@code null}
     * results in a {@link NullPointerException}.
     *
     * This uses reflection to set the private {@code set} field to {@code null}.
     */
    @Test
    void containsThrowsNullPointerExceptionWhenBackingSetIsNull() throws Exception {
        // Create a fresh instance (generic type does not matter for this test)
        ConcurrentSet<String> brokenSet = new ConcurrentSet<>();
        // Use reflection to nullify the private 'set' field
        Field setField = ConcurrentSet.class.getDeclaredField("set");
        setField.setAccessible(true);
        setField.set(brokenSet, null);
        // The call should now throw NPE because 'set' is null
        assertThrows(NullPointerException.class, () -> brokenSet.contains("any"), "When internal backing set is null, contains should throw NullPointerException");
    }
}
