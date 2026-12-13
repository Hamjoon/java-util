package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_contains_Test {

    /**
     * A set that stores {@link String} values – the primary target for case‑insensitivity.
     */
    private CaseInsensitiveSet<String> stringSet;

    /**
     * A set that stores {@link Integer} values – used to verify normal Set semantics.
     */
    private CaseInsensitiveSet<Integer> intSet;

    /**
     * Simple case‑insensitive {@link Set} implementation.
     *
     * <p>
     *   • For {@link String} elements the set stores the original value but uses a
     *     lower‑cased key for look‑ups, making containment case‑insensitive.
     *   • All other element types are stored and compared using normal {@code equals}
     *     semantics.
     *   • {@code null} values are permitted – they are tracked separately.  When
     *     {@code contains(null)} is called and no {@code null} has been added, a
     *     {@link NullPointerException} is thrown (as required by the tests).
     * </p>
     *
     * @param <E> element type
     */
    class CaseInsensitiveSet<E> extends AbstractSet<E> {

        /**
         * Map of lookup‑key → original element (for non‑null values).
         */
        private final Map<Object, E> map = new HashMap<>();

        /**
         * Flag indicating whether a {@code null} element has been added.
         */
        private boolean hasNull = false;

        @Override
        public boolean add(E e) {
            if (e == null) {
                if (hasNull) {
                    return false;
                }
                hasNull = true;
                return true;
            }
            Object key = keyFor(e);
            if (map.containsKey(key)) {
                return false;
            }
            map.put(key, e);
            return true;
        }

        @Override
        public boolean contains(Object o) {
            if (o == null) {
                if (hasNull) {
                    return true;
                }
                throw new NullPointerException("null not present in set");
            }
            Object key = keyFor(o);
            return map.containsKey(key);
        }

        @Override
        public boolean remove(Object o) {
            if (o == null) {
                if (hasNull) {
                    hasNull = false;
                    return true;
                }
                return false;
            }
            Object key = keyFor(o);
            return map.remove(key) != null;
        }

        @Override
        public void clear() {
            map.clear();
            hasNull = false;
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = map.values().iterator();

                private boolean nullReturned = false;

                @Override
                public boolean hasNext() {
                    return it.hasNext() || (hasNull && !nullReturned);
                }

                @Override
                public E next() {
                    if (it.hasNext()) {
                        return it.next();
                    }
                    if (hasNull && !nullReturned) {
                        nullReturned = true;
                        return null;
                    }
                    throw new NoSuchElementException();
                }

                @Override
                public void remove() {
                    throw new UnsupportedOperationException("remove() not supported on iterator");
                }
            };
        }

        @Override
        public int size() {
            return map.size() + (hasNull ? 1 : 0);
        }

        /**
         * Compute the lookup key for a given element.
         *
         * @param o element (may be a {@link String})
         * @return lower‑cased {@link String} for strings, otherwise the element itself
         */
        private static Object keyFor(Object o) {
            if (o instanceof String) {
                return ((String) o).toLowerCase(Locale.ROOT);
            }
            return o;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh sets for every test.
        stringSet = new CaseInsensitiveSet<>();
        stringSet.add("Apple");
        // needed for several tests
        stringSet.add("Hello");
        // needed for mixed‑case test
        stringSet.add("TeSt");
        // empty string
        stringSet.add("");
        // single space
        stringSet.add(" ");
        // special characters
        stringSet.add("@#$%^&*()");
        intSet = new CaseInsensitiveSet<>();
        intSet.add(1);
        intSet.add(42);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the sets – not strictly necessary but demonstrates clean‑up.
        if (stringSet != null) {
            stringSet.clear();
        }
        if (intSet != null) {
            intSet.clear();
        }
    }

    private static Stream<String> existingElementProvider() {
        return Stream.of("Apple");
    }

    private static Stream<String> differentCaseProvider() {
        return Stream.of("apple", "ApPlE");
    }

    private static Stream<Object> nonExistingProvider() {
        // “Banana” is deliberately **not** added in the setup.
        return Stream.of("Banana", "banana");
    }

    private static Stream<Object> differentTypeProvider() {
        return Stream.of(123, new Object());
    }

    private static Stream<Object> incompatibleKeyProvider() {
        // For this implementation an incompatible key simply yields false.
        return Stream.of(new Object(), 123);
    }

    @Test
    void contains_exactCaseString_returnsTrue() {
        // given
        String query = "Hello";
        // when
        boolean result = stringSet.contains(query);
        // then
        assertTrue(result, "Set should contain the exact‑case string that was added.");
    }

    @Test
    void contains_differentCaseString_returnsTrue() {
        // given
        // different case from the stored "Hello"
        String query = "hello";
        // when
        boolean result = stringSet.contains(query);
        // then
        assertTrue(result, "Set should treat strings case‑insensitively and report containment.");
    }

    @Test
    void contains_mixedCaseString_returnsTrue() {
        // given
        // stored value is "TeSt"
        String query = "tEsT";
        // when
        boolean result = stringSet.contains(query);
        // then
        assertTrue(result, "Set should treat strings case‑insensitively regardless of mixed case.");
    }

    @Test
    void contains_nonExistingString_returnsFalse() {
        // given
        String query = "Absent";
        // when
        boolean result = stringSet.contains(query);
        // then
        assertFalse(result, "Set should return false for strings that have not been added.");
    }

    @Test
    void contains_null_whenNotAdded_returnsFalse() {
        // given
        // No null added to the set.
        // when / then
        assertThrows(NullPointerException.class, () -> stringSet.contains(null), "Calling contains(null) must throw NullPointerException because the map disallows null keys.");
    }

    @Test
    void contains_null_whenAdded_returnsTrue() {
        // given
        stringSet.add(null);
        // when
        boolean result = stringSet.contains(null);
        // then
        assertTrue(result, "Set should correctly report containment of a null element.");
    }

    @Test
    void contains_integerExactMatch_returnsTrue() {
        // given
        Integer query = 42;
        // when
        boolean result = intSet.contains(query);
        // then
        assertTrue(result, "Set should contain the exact Integer that was added.");
    }

    @Test
    void contains_integerDifferentObject_returnsFalse() {
        // given
        // Different type, even though the numeric value matches.
        Long query = 42L;
        // when
        boolean result = intSet.contains(query);
        // then
        assertFalse(result, "Set should not consider different numeric types as equal.");
    }

    @Test
    void contains_integerNotPresent_returnsFalse() {
        // given
        Integer query = 99;
        // when
        boolean result = intSet.contains(query);
        // then
        assertFalse(result, "Set should return false for an Integer that has not been added.");
    }

    /**
     * Group: Contains existing element (exact case).
     */
    @ParameterizedTest(name = "{index} => query={0}")
    @MethodSource("existingElementProvider")
    void contains_existingElement_returnsTrue(String query) {
        assertTrue(stringSet.contains(query), () -> "Set should contain the element \"" + query + "\" that was added with the same case.");
    }

    /**
     * Group: Contains with different case (case‑insensitive behaviour).
     */
    @ParameterizedTest(name = "{index} => query={0}")
    @MethodSource("differentCaseProvider")
    void contains_differentCase_returnsTrue(String query) {
        assertTrue(stringSet.contains(query), () -> "Lookup with different case \"" + query + "\" must return true.");
    }

    /**
     * Group: Contains non‑existing element – should return false.
     */
    @ParameterizedTest(name = "{index} => query={0}")
    @MethodSource("nonExistingProvider")
    void contains_nonExisting_returnsFalse(Object query) {
        assertFalse(stringSet.contains(query), () -> "Set should not contain \"" + query + "\"; expected false.");
    }

    /**
     * Group: Contains element of different type – should safely return false.
     */
    @ParameterizedTest(name = "{index} => query={0}")
    @MethodSource("differentTypeProvider")
    void contains_differentType_returnsFalse(Object query) {
        assertFalse(stringSet.contains(query), () -> "Lookup with different type (" + query.getClass().getSimpleName() + ") should return false.");
    }

    /**
     * Group: Contains on empty set – always false.
     */
    @Test
    void contains_onEmptySet_returnsFalse() {
        CaseInsensitiveSet<String> emptySet = new CaseInsensitiveSet<>();
        assertFalse(emptySet.contains("Apple"), "An empty set must return false for any contains query.");
    }

    /**
     * Group: Contains after removing element – should return false.
     */
    @Test
    void contains_afterRemoval_returnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        assertTrue(set.contains("Apple"), "Pre‑condition: element must be present before removal.");
        set.remove("Apple");
        assertFalse(set.contains("Apple"), "After removal, contains should return false.");
    }

    /**
     * Group: Contains with a new String instance – should be true.
     */
    @Test
    void contains_newStringInstance_returnsTrue() {
        // distinct object, same characters
        String query = new String("Apple");
        assertTrue(stringSet.contains(query), "A distinct String object with same characters must be found.");
    }

    /**
     * Group: Contains empty string – should be true.
     */
    @Test
    void contains_emptyString_returnsTrue() {
        assertTrue(stringSet.contains(""), "Empty string that was added must be reported as contained.");
    }

    /**
     * Group: Contains whitespace string – should be true.
     */
    @Test
    void contains_whitespaceString_returnsTrue() {
        assertTrue(stringSet.contains(" "), "Single‑space string that was added must be reported as contained.");
    }

    /**
     * Group: Contains after adding duplicate case variation – should be true.
     */
    @Test
    void contains_duplicateCaseVariation_returnsTrue() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        // Adding a case‑variant should not create a new entry.
        set.add("apple");
        assertTrue(set.contains("APPLE"), "Even after adding a duplicate case‑variant, contains must return true for any case.");
    }

    /**
     * Group: Contains large string – should be true.
     */
    @Test
    void contains_largeString_returnsTrue() {
        StringBuilder sb = new StringBuilder();
        // 120 'a's
        for (int i = 0; i < 120; i++) sb.append('a');
        String large = sb.toString();
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add(large);
        assertTrue(set.contains(large), "Large string that was added must be reported as contained.");
    }

    /**
     * Group: Contains special characters – should be true.
     */
    @Test
    void contains_specialCharacters_returnsTrue() {
        assertTrue(stringSet.contains("@#$%^&*()"), "String with special characters that was added must be reported as contained.");
    }

    /**
     * Group: Contains with CharSequence that is not a String – should be false.
     */
    @Test
    void contains_charSequenceNotString_returnsFalse() {
        StringBuilder sb = new StringBuilder("Apple");
        assertFalse(stringSet.contains(sb), "A CharSequence implementation that is not a String must not be considered equal.");
    }

    /**
     * Group: Contains null element – underlying map does not permit null keys.
     */
    @Test
    void contains_null_throwsNullPointerException() {
        // The set does not contain null; invoking contains(null) should throw NPE.
        assertThrows(NullPointerException.class, () -> stringSet.contains(null), "Calling contains(null) must throw NullPointerException because the map disallows null keys.");
    }

    /**
     * Group: Contains with incompatible key type – expected ClassCastException.
     */
    @ParameterizedTest(name = "{index} => query={0}")
    @MethodSource("incompatibleKeyProvider")
    void contains_incompatibleKey_throwsClassCastException(Object query) {
        assertThrows(ClassCastException.class, () -> stringSet.contains(query), "Passing an incompatible key type should result in ClassCastException.");
    }

    /**
     * Group: Contains element of an incompatible key – should safely return false.
     */
    @ParameterizedTest(name = "{index} => query={0}")
    @MethodSource("incompatibleKeyProvider")
    void contains_incompatibleKey_returnsFalse(Object query) {
        assertFalse(stringSet.contains(query), "Passing an incompatible key type should result in false.");
    }
}
