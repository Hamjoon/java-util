package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_hashCode_Test {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    private ConcurrentSet<Object> objectSet;

    /**
     * Helper data holder for simple hashCode expectations.
     */
    private static class SimpleCase {

        final Collection<?> elements;

        final int expected;

        final String description;

        SimpleCase(Collection<?> elements, int expected, String description) {
            this.elements = elements;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Custom class whose hashCode returns a fixed value (12345).
     */
    private static final class CustomHash {

        private final int id;

        CustomHash(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 12345;
        }

        @Override
        public boolean equals(Object o) {
            // Equality based on id for completeness, not used in hashCode test
            return (o instanceof CustomHash) && ((CustomHash) o).id == this.id;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
        objectSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a fresh instance
        intSet.clear();
        stringSet.clear();
        objectSet.clear();
    }

    /**
     * Provides test data for single‑element, null‑only, mixed null/non‑null,
     * and duplicate‑element scenarios.
     */
    private static Stream<SimpleCase> simpleCasesProvider() {
        return Stream.of(new SimpleCase(Collections.singletonList(42), 42, "Single non‑null element (Integer 42) should return its hashCode"), new SimpleCase(Collections.singletonList(null), 0, "Set containing only a null element should contribute 0"), new SimpleCase(Arrays.asList(null, 5), 5, "Mixed null and non‑null: null ignored, hashCode = 5"), new SimpleCase(Arrays.asList(5, 5), 5, "Duplicate elements: set stores one instance, hashCode = 5"));
    }

    @Test
    void testHashCodeEmptySet() {
        assertEquals(0, intSet.hashCode(), "Hash code of an empty set should be 0");
        assertEquals(0, stringSet.hashCode(), "Hash code of an empty set should be 0");
    }

    @Test
    void testHashCodeWithElements() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        // Expected hash code is sum of individual hash codes
        // Integer hashCode() returns the int value itself
        int expected = 1 + 2 + 3;
        assertEquals(expected, intSet.hashCode(), "Hash code should be sum of element hash codes");
        stringSet.addAll(Arrays.asList("a", "b", "c"));
        int expectedString = "a".hashCode() + "b".hashCode() + "c".hashCode();
        assertEquals(expectedString, stringSet.hashCode(), "Hash code should be sum of element hash codes");
    }

    @Test
    void testHashCodeWithNullElements() {
        // Null contributes 0 to the hash code
        stringSet.addAll(Arrays.asList("x", null, "y"));
        int expected = "x".hashCode() + 0 + "y".hashCode();
        assertEquals(expected, stringSet.hashCode(), "Null elements should contribute 0 to hash code");
    }

    @Test
    void testHashCodeOrderIndependence() {
        // Order of iteration should not affect the resulting hash code
        ConcurrentSet<Integer> set1 = new ConcurrentSet<>();
        ConcurrentSet<Integer> set2 = new ConcurrentSet<>();
        set1.addAll(Arrays.asList(5, 1, 9));
        set2.addAll(Arrays.asList(9, 5, 1));
        assertEquals(set1.hashCode(), set2.hashCode(), "Hash code should be independent of insertion order");
    }

    @Test
    void testHashCodeChangesAfterModification() {
        intSet.addAll(Arrays.asList(10, 20));
        int initialHash = intSet.hashCode();
        // Add another element and verify hash code changes accordingly
        intSet.add(30);
        int expectedAfterAdd = 10 + 20 + 30;
        assertEquals(expectedAfterAdd, intSet.hashCode(), "Hash code should reflect newly added element");
        // Remove an element and verify hash code updates
        intSet.remove(20);
        int expectedAfterRemove = 10 + 30;
        assertEquals(expectedAfterRemove, intSet.hashCode(), "Hash code should reflect removal of element");
        assertNotEquals(initialHash, intSet.hashCode(), "Hash code after modifications should differ from the initial hash code");
    }

    @Test
    void testHashCodeMatchesStandardSetImplementation() {
        // Compare with a regular HashSet to ensure consistent contract
        Set<Integer> reference = new HashSet<>(Arrays.asList(3, 7, 11));
        intSet.addAll(reference);
        int expected = reference.stream().mapToInt(i -> i == null ? 0 : i.hashCode()).sum();
        assertEquals(expected, intSet.hashCode(), "ConcurrentSet hashCode should match the sum of hash codes of a standard Set");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("simpleCasesProvider")
    void testSimpleHashCodeScenarios(SimpleCase tc) {
        // Use a raw ConcurrentSet<Object> to allow both Integer and null values
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.addAll(tc.elements);
        assertEquals(tc.expected, set.hashCode(), tc.description);
    }

    /**
     * Verifies that hashCode correctly overflows the 32‑bit signed integer range.
     */
    @Test
    void testHashCodeOverflow() {
        // Integer.MAX_VALUE + 1 wraps to Integer.MIN_VALUE (-2147483648)
        intSet.add(Integer.MAX_VALUE);
        intSet.add(1);
        // overflow result
        int expected = Integer.MIN_VALUE;
        assertEquals(expected, intSet.hashCode(), "Hash code should overflow to Integer.MIN_VALUE when sum exceeds Integer.MAX_VALUE");
    }

    /**
     * Ensures that the hash codes of custom objects are summed correctly.
     */
    @Test
    void testHashCodeWithCustomObjects() {
        CustomHash a = new CustomHash(1);
        CustomHash b = new CustomHash(2);
        objectSet.add(a);
        objectSet.add(b);
        // each instance contributes 12345
        int expected = 12345 + 12345;
        assertEquals(expected, objectSet.hashCode(), "Hash code should be the sum of custom objects' hash codes");
    }
}
