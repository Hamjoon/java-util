package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_ceiling_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh set for each test to guarantee isolation
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to aid garbage collection; not strictly required
        set.clear();
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// maskNull(null) → sentinel, sentinel present → returns null
        Arguments.of(null, null), // maskNull(null) → sentinel, sentinel absent, smallest element "alpha"
        Arguments.of(null, "alpha"), // maskNull non‑null, element present
        Arguments.of("beta", "beta"), // maskNull non‑null, next higher element "beta"
        Arguments.of("b", "beta"), // maskNull non‑null, no higher element
        Arguments.of("zulu", null), // case‑insensitive comparator, "APPLE" → "apple"
        Arguments.of("APPLE", "apple"));
    }

    /**
     * Populates the given set with the elements required for the corresponding
     * test case. The logic mirrors the description of each case in the JSON.
     */
    private static void populateSetForBranchCoverage(ConcurrentNavigableSetNullSafe<Object> set, Object input) {
        // All cases share a common baseline of elements unless overridden.
        // We clear any previous content (the set is freshly constructed anyway).
        if (input == null) {
            // Two sub‑cases: one where sentinel is present, one where it is not.
            // The provider supplies both; we distinguish by checking expected value later.
            // To keep the method simple, we always add "alpha" and null.
            // sentinel for null
            set.add(null);
            set.add("alpha");
        } else if ("beta".equals(input) || "b".equals(input) || "zulu".equals(input)) {
            set.add("alpha");
            set.add("beta");
            set.add("gamma");
        } else if (input instanceof String && ((String) input).equalsIgnoreCase("APPLE")) {
            // lower‑case stored element
            set.add("apple");
            set.add("banana");
        } else {
            // Fallback – no special population needed.
        }
    }

    private static Stream<Arguments> additionalCoverageProvider() {
        return Stream.of(// Empty set, null input
        Arguments.of(null, null), // Empty set, non‑null input
        Arguments.of("any", null), // Integer set, exact match
        Arguments.of(5, 5), // Integer set, next higher
        Arguments.of(7, 10), // Integer set, no higher element
        Arguments.of(20, null), // Length‑based comparator, "bb" → "abcd"
        Arguments.of("bb", "abcd"), // Length‑based comparator, empty set, null input
        Arguments.of(null, null), // Case‑insensitive comparator, "apple" → "Apple"
        Arguments.of("apple", "Apple"));
    }

    private static void populateSetForAdditionalCoverage(ConcurrentNavigableSetNullSafe<Object> set, Object input) {
        if (input instanceof Integer) {
            set.add(5);
            set.add(10);
            set.add(15);
        } else if (input instanceof String) {
            String s = (String) input;
            if ("bb".equals(s) || s == null) {
                // length‑based comparator set
                // length 1
                set.add("a");
                // length 4
                set.add("abcd");
            } else if ("apple".equalsIgnoreCase(s)) {
                // case‑insensitive comparator set
                set.add("Apple");
                set.add("banana");
            } else if ("any".equals(s) || s == null) {
                // empty set – nothing to add
            } else {
                // generic string set – add a few elements for completeness
                set.add("alpha");
                set.add("gamma");
            }
        }
    }

    @Test
    void ceiling_NaturalOrder_WithNulls() {
        // Arrange
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        // Act & Assert
        // Ceiling of null should be the smallest element >= null, which is null itself
        assertNull(set.ceiling(null));
        // Ceiling of a value lower than the first element ("apple")
        assertEquals("apple", set.ceiling("aardvark"));
        // Ceiling of an existing element returns that element
        assertEquals("banana", set.ceiling("banana"));
        // Ceiling of a value between existing elements
        assertEquals("banana", set.ceiling("apricot"));
        // Ceiling of a value greater than any element returns null
        assertNull(set.ceiling("zucchini"));
    }

    @Test
    void ceiling_WithCustomComparator() {
        // Arrange: comparator based on string length (null considered length 0)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 0
        assertTrue(set.add(null));
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // Act & Assert
        // Ceiling of null (length 0) should be null itself
        assertNull(set.ceiling(null));
        // Ceiling of a string with length 3 should be "kiwi" (length 4)
        assertEquals("kiwi", set.ceiling("cat"));
        // Ceiling of a string with length 5 should be "apple" (exact match)
        assertEquals("apple", set.ceiling("peach"));
        // Ceiling of a string with length 7 should be null (no element >= length 7)
        assertNull(set.ceiling("pumpkin"));
    }

    @Test
    void ceiling_ElementNotPresent_ReturnsNextHigherOrNull() {
        // Arrange
        assertTrue(set.add("alpha"));
        assertTrue(set.add("gamma"));
        assertTrue(set.add("theta"));
        assertTrue(set.add(null));
        // Act & Assert
        // "beta" is between "alpha" and "gamma"
        assertEquals("gamma", set.ceiling("beta"));
        // "zeta" is greater than any element
        assertNull(set.ceiling("zeta"));
    }

    @Test
    void ceiling_EmptySet_ReturnsNull() {
        // Act
        String result = set.ceiling("any");
        // Assert
        assertNull(result);
    }

    // ---------- Branch‑coverage group ----------
    @ParameterizedTest(name = "[{index}] ceiling({0}) ⇒ {1}")
    @MethodSource("branchCoverageProvider")
    void ceiling_BranchCoverage(Object input, Object expected) {
        // The type of the set depends on the input value
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe<Object> localSet = createSetForBranchCoverage(input);
        // Populate the set according to the description of each case
        populateSetForBranchCoverage(localSet, input);
        // Act
        Object actual = localSet.ceiling(input);
        // Assert
        assertEquals(expected, actual);
    }

    /**
     * Creates a {@link ConcurrentNavigableSetNullSafe} instance suitable for the
     * branch‑coverage test cases. The method decides whether a custom comparator
     * is needed based on the input value.
     */
    @SuppressWarnings("unchecked")
    private static ConcurrentNavigableSetNullSafe<Object> createSetForBranchCoverage(Object input) {
        if (input instanceof String && ((String) input).equalsIgnoreCase("APPLE")) {
            // case‑insensitive comparator
            Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;
            return (ConcurrentNavigableSetNullSafe<Object>) new ConcurrentNavigableSetNullSafe(ci);
        }
        // default natural ordering (works for String, Integer, etc.)
        return new ConcurrentNavigableSetNullSafe<>();
    }

    // ---------- Additional coverage group ----------
    @ParameterizedTest(name = "[{index}] ceiling({0}) ⇒ {1}")
    @MethodSource("additionalCoverageProvider")
    void ceiling_AdditionalCoverage(Object input, Object expected) {
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe<Object> localSet = createSetForAdditionalCoverage(input);
        populateSetForAdditionalCoverage(localSet, input);
        Object actual = localSet.ceiling(input);
        assertEquals(expected, actual);
    }

    @SuppressWarnings("unchecked")
    private static ConcurrentNavigableSetNullSafe<Object> createSetForAdditionalCoverage(Object input) {
        if (input instanceof Integer) {
            return new ConcurrentNavigableSetNullSafe<>();
        } else if (input instanceof String) {
            String s = (String) input;
            if ("bb".equals(s) || s == null) {
                Comparator<String> lengthComp = Comparator.comparingInt(str -> str == null ? 0 : str.length());
                return (ConcurrentNavigableSetNullSafe<Object>) new ConcurrentNavigableSetNullSafe(lengthComp);
            } else if ("apple".equalsIgnoreCase(s)) {
                return (ConcurrentNavigableSetNullSafe<Object>) new ConcurrentNavigableSetNullSafe(String.CASE_INSENSITIVE_ORDER);
            } else {
                return new ConcurrentNavigableSetNullSafe<>();
            }
        } else {
            return new ConcurrentNavigableSetNullSafe<>();
        }
    }

    // ---------- Exception‑scenario group ----------
    @Test
    void ceiling_ClassCastException_NonMatchingType_StringInIntegerSet() {
        // Set of Integer elements
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe rawSet = new ConcurrentNavigableSetNullSafe<Integer>();
        rawSet.add(1);
        rawSet.add(2);
        // The generic type is erased, so we can pass a String at runtime.
        assertThrows(ClassCastException.class, () -> rawSet.ceiling("string"));
    }

    @Test
    void ceiling_ClassCastException_NonMatchingType_DoubleInIntegerSet() {
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe rawSet = new ConcurrentNavigableSetNullSafe<Integer>();
        rawSet.add(10);
        rawSet.add(20);
        assertThrows(ClassCastException.class, () -> rawSet.ceiling(3.14));
    }

    @Test
    void ceiling_ClassCastException_NonMatchingType_RawObjectInStringSet() {
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe rawSet = new ConcurrentNavigableSetNullSafe<String>();
        rawSet.add("foo");
        rawSet.add("bar");
        assertThrows(ClassCastException.class, () -> rawSet.ceiling(new HashMap<>()));
    }

    @Test
    void ceiling_NullPointerException_InternalSetIsNull() throws Exception {
        // Create an instance via reflection and then null‑out its internalSet field.
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        Field internal = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internal.setAccessible(true);
        // simulate a broken internal state
        internal.set(broken, null);
        assertThrows(NullPointerException.class, () -> broken.ceiling(null));
    }
}
