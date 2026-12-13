package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// retained from the template; no mocks are required
@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_containsAll_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private CaseInsensitiveSet<Object> set;

    /**
     * Common elements used by many tests.
     */
    private static final List<Object> BASIC_ELEMENTS = Arrays.asList("One", "Two", "Three");

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for every test to guarantee isolation.
        set = new CaseInsensitiveSet<>();
        BASIC_ELEMENTS.forEach(set::add);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to help the garbage collector; not strictly required.
        set.clear();
    }

    private static Stream<Arguments> positiveScenarios() {
        return Stream.of(Arguments.of(Arrays.asList("apple", "banana"), true, "All elements supplied in the collection are present in the set; should return true."), Arguments.of(Collections.emptyList(), true, "An empty collection has no elements to check, therefore containsAll must return true."), Arguments.of(Arrays.asList("APPLE"), true, "Case‑insensitive match: the set contains \"apple\" and the collection asks for \"APPLE\"."), Arguments.of(Arrays.asList((Object) null), true, "The set contains a null key and the collection requests null; containsAll should return true."), Arguments.of(Arrays.asList("apple", "apple", "banana"), true, "Collection contains duplicate elements; as long as each distinct element is present, the method returns true."));
    }

    private static Stream<Arguments> negativeScenarios() {
        return Stream.of(Arguments.of(Arrays.asList("orange"), false, "The collection contains an element not present in the set; method must return false."), Arguments.of(Arrays.asList("apple", null), false, "One of the elements (null) is missing from the set while another is present; method should return false."));
    }

    private static Stream<Arguments> emptySetScenarios() {
        return Stream.of(Arguments.of(Collections.emptyList(), true, "Both the set and the supplied collection are empty; containsAll should return true."), Arguments.of(Arrays.asList("apple"), false, "The set is empty but the collection contains an element; containsAll must return false."));
    }

    /**
     * Verify that {@code containsAll} returns {@code true} when the supplied collection
     * contains the same logical elements as the set, regardless of the case of {@link String}
     * values.
     */
    @Test
    void containsAll_AllPresent_IrrespectiveOfCase() {
        // GIVEN
        Collection<String> query = Arrays.asList("one", "TWO", "three");
        // WHEN
        boolean result = set.containsAll(query);
        // THEN
        assertTrue(result, "containsAll should be true when all elements are present (case‑insensitive).");
    }

    /**
     * Verify that {@code containsAll} returns {@code false} when at least one element of the
     * collection is missing from the set.
     */
    @Test
    void containsAll_MissingElement_ReturnsFalse() {
        // GIVEN
        // "four" is not in the set
        Collection<String> query = Arrays.asList("one", "four", "three");
        // WHEN
        boolean result = set.containsAll(query);
        // THEN
        assertFalse(result, "containsAll should be false when any element is absent.");
    }

    /**
     * Verify that {@code containsAll} works correctly with a heterogeneous collection
     * containing both {@link String} and non‑String elements.
     */
    @Test
    void containsAll_HeterogeneousCollection() {
        // GIVEN
        set.clear();
        set.add("Apple");
        set.add(42);
        set.add(Boolean.TRUE);
        Collection<Object> query = Arrays.asList("apple", 42, Boolean.TRUE);
        // WHEN
        boolean result = set.containsAll(query);
        // THEN
        assertTrue(result, "containsAll should succeed for mixed‑type collections (case‑insensitive for strings).");
    }

    /**
     * An empty collection is trivially contained by any set, so {@code containsAll}
     * must return {@code true}.
     */
    @Test
    void containsAll_EmptyCollection_ReturnsTrue() {
        // GIVEN
        Collection<Object> empty = Collections.emptyList();
        // WHEN
        boolean result = set.containsAll(empty);
        // THEN
        assertTrue(result, "containsAll should return true for an empty collection.");
    }

    /**
     * Ensure that invoking {@code containsAll} does not mutate the original set.
     */
    @Test
    void containsAll_DoesNotModifySet() {
        // GIVEN
        // copy of current contents
        Set<Object> snapshot = new HashSet<>(set);
        Collection<String> query = Arrays.asList("ONE", "two");
        // WHEN
        set.containsAll(query);
        // THEN
        assertEquals(snapshot, set, "containsAll must not alter the contents of the set.");
    }

    /**
     * Positive scenarios – the collection is fully contained in the set.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>a collection to query,</li>
     *   <li>the expected boolean result,</li>
     *   <li>a short description used only for readability.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("positiveScenarios")
    void containsAll_PositiveScenarios(Collection<?> query, boolean expected, String description) {
        // Arrange: a set that contains "apple", "banana" and a null key.
        set.clear();
        set.add("apple");
        set.add("banana");
        set.add(null);
        // Act
        boolean result = set.containsAll(query);
        // Assert
        assertEquals(expected, result, description);
    }

    /**
     * Negative scenarios – at least one element of the collection is missing.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("negativeScenarios")
    void containsAll_NegativeScenarios(Collection<?> query, boolean expected, String description) {
        // Arrange: a set that contains "apple" and "banana" (no null).
        set.clear();
        set.add("apple");
        set.add("banana");
        // Act
        boolean result = set.containsAll(query);
        // Assert
        assertEquals(expected, result, description);
    }

    /**
     * Exception scenario – passing {@code null} as the collection should throw
     * {@link NullPointerException}.
     */
    @Test
    void containsAll_NullCollection_ThrowsNullPointerException() {
        // GIVEN
        Collection<?> nullCollection = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> set.containsAll(nullCollection), "Passing a null collection must result in NullPointerException.");
    }

    /**
     * Scenarios where the *set* itself is empty.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("emptySetScenarios")
    void containsAll_EmptySetScenarios(Collection<?> query, boolean expected, String description) {
        // Arrange: make sure the set is empty.
        set.clear();
        // Act
        boolean result = set.containsAll(query);
        // Assert
        assertEquals(expected, result, description);
    }
}