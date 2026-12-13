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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_toArray_Test {

    /**
     * The set used in the majority of the tests.
     */
    private ConcurrentSet<String> stringSet;

    /**
     * A second set for primitive‑type tests.
     */
    private ConcurrentSet<Integer> intSet;

    @BeforeEach
    void setupBeforeEach() {
        stringSet = new ConcurrentSet<>();
        intSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC – not strictly necessary but keeps the pattern clear.
        stringSet = null;
        intSet = null;
    }

    /**
     * Provides a stream of test scenarios covering:
     * <ul>
     *   <li>empty set</li>
     *   <li>set with only regular elements</li>
     *   <li>set with a single null</li>
     *   <li>set with a mixture of regular elements and null</li>
     * </ul>
     */
    private static Stream<Arguments> toArrayNullSentinelProvider() {
        return Stream.of(Arguments.of("empty set", Collections.emptyList(), Collections.emptyList()), Arguments.of("only regular elements", Arrays.asList("alpha", "beta", "gamma"), Arrays.asList("alpha", "beta", "gamma")), Arguments.of("single null element", Collections.singletonList(null), Collections.singletonList(null)), Arguments.of("mix of regular and null", Arrays.asList("first", null, "third"), Arrays.asList("first", null, "third")));
    }

    @Test
    void testToArrayEmptySet() {
        // GIVEN an empty set
        // WHEN we call toArray()
        Object[] result = stringSet.toArray();
        // THEN the result is an empty array
        assertNotNull(result, "Resulting array must not be null");
        assertEquals(0, result.length, "Array length should be 0 for an empty set");
    }

    @Test
    void testToArrayWithoutNullElements() {
        // GIVEN a set containing three distinct values
        List<String> elements = Arrays.asList("alpha", "bravo", "charlie");
        stringSet.addAll(elements);
        // WHEN we convert the set to an Object[] array
        Object[] array = stringSet.toArray();
        // THEN the array contains exactly the same elements (order is not guaranteed)
        assertEquals(3, array.length, "Array should have three elements");
        assertTrue(Arrays.asList(array).containsAll(elements), "Array should contain all elements that were added to the set");
    }

    @Test
    void testToArrayWithNullElement() {
        // GIVEN a set that holds a null value together with a regular element
        stringSet.addAll(Arrays.asList("x", null, "y"));
        // WHEN we call the no‑arg toArray()
        Object[] array = stringSet.toArray();
        // THEN the returned array must contain the null entry (the sentinel must be replaced)
        assertEquals(3, array.length, "Array should have three elements");
        assertTrue(Arrays.asList(array).contains(null), "Array must contain the null element");
        assertTrue(Arrays.asList(array).containsAll(Arrays.asList("x", "y")), "Array must contain the non‑null elements as well");
    }

    @Test
    void testToArrayTypedWithNull() {
        // GIVEN a set with null and two strings
        stringSet.addAll(Arrays.asList("first", null, "last"));
        // WHEN we request a typed array
        String[] typedArray = stringSet.toArray(new String[0]);
        // THEN the typed array must have the same size and preserve the null entry
        assertEquals(3, typedArray.length, "Typed array should have three elements");
        List<String> asList = Arrays.asList(typedArray);
        assertTrue(asList.contains(null), "Typed array must contain null");
        assertTrue(asList.containsAll(Arrays.asList("first", "last")), "Typed array must contain the non‑null elements");
    }

    @Test
    void testToArrayDoesNotExposeInternalStorage() {
        // GIVEN a set with a single element
        stringSet.add("immutable");
        // WHEN we obtain an array and modify its content
        Object[] array = stringSet.toArray();
        array[0] = "modified";
        // THEN the set must remain unchanged
        assertTrue(stringSet.contains("immutable"), "Modifying the returned array must not affect the set");
        assertFalse(stringSet.contains("modified"), "The set must not contain the mutated value");
    }

    @Test
    void testToArrayTypedPreSizedArrayLargerThanSet() {
        // GIVEN a set with two elements
        stringSet.addAll(Arrays.asList("one", "two"));
        // WHEN we provide a pre‑sized array larger than the set size
        String[] preSized = new String[5];
        String[] result = stringSet.toArray(preSized);
        // THEN the method should return the same array instance (as per Set contract)
        assertSame(preSized, result, "The same pre‑sized array should be returned");
        // The first two slots contain the elements, the third slot must be null per contract
        assertNull(result[2], "The element following the last populated slot must be null");
    }

    @Test
    void testToArrayTypedPreSizedArrayExactSize() {
        // GIVEN a set with three elements
        intSet.addAll(Arrays.asList(10, 20, 30));
        // WHEN we provide an array whose length exactly matches the set size
        Integer[] exact = new Integer[3];
        Integer[] result = intSet.toArray(exact);
        // THEN the same array instance is returned and all slots are filled
        assertSame(exact, result, "Exact‑size array should be returned");
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList(10, 20, 30)), "All set elements must be present in the returned array");
    }

    @ParameterizedTest(name = "toArray – {0}")
    @MethodSource("toArrayNullSentinelProvider")
    void testToArrayNullSentinelScenarios(String description, List<String> elementsToAdd, List<String> expectedArrayContents) {
        // GIVEN a set populated according to the scenario
        stringSet.addAll(elementsToAdd);
        // WHEN we call the no‑arg toArray()
        Object[] actual = stringSet.toArray();
        // THEN the resulting array must match the expected contents (order not guaranteed)
        assertEquals(expectedArrayContents.size(), actual.length, "Array length mismatch for scenario: " + description);
        // Convert expected list to an Object[] for comparison (order‑agnostic)
        List<Object> actualList = Arrays.asList(actual);
        for (Object expectedElement : expectedArrayContents) {
            assertTrue(actualList.contains(expectedElement), () -> "Expected element '" + expectedElement + "' missing in scenario: " + description);
        }
    }

    @Test
    void testToArrayReplacesMultipleNullSentinelsViaMockedInternalSet() throws Exception {
        // PURPOSE: Verify that the replacement loop substitutes *every* occurrence
        // of NullSentinel.NULL_ITEM with a real null, even if the internal Set
        // (mocked) reports multiple sentinel entries.
        // 1. Create a mock Set that pretends to contain two sentinel entries.
        @SuppressWarnings("unchecked")
        Set<Object> mockedInternalSet = mock(Set.class);
        // Obtain the private NullSentinel.NULL_ITEM instance via reflection.
        Class<?> sentinelClass = Class.forName("com.cedarsoftware.util.ConcurrentSet$NullSentinel");
        Field nullItemField = sentinelClass.getDeclaredField("NULL_ITEM");
        nullItemField.setAccessible(true);
        Object nullSentinel = nullItemField.get(null);
        Object[] sentinelArray = new Object[] { nullSentinel, nullSentinel };
        when(mockedInternalSet.toArray()).thenReturn(sentinelArray);
        // 2. Inject the mock into a real ConcurrentSet instance via reflection.
        ConcurrentSet<String> setUnderTest = new ConcurrentSet<>();
        Field setField = ConcurrentSet.class.getDeclaredField("set");
        setField.setAccessible(true);
        setField.set(setUnderTest, mockedInternalSet);
        // 3. Call the method under test.
        Object[] result = setUnderTest.toArray();
        // 4. Verify that both sentinel entries have been replaced with null.
        assertEquals(2, result.length, "Result array should have two elements");
        assertNull(result[0], "First element should be null after sentinel replacement");
        assertNull(result[1], "Second element should be null after sentinel replacement");
        // 5. Ensure the mock's toArray() was invoked exactly once.
        verify(mockedInternalSet, times(1)).toArray();
    }
}
