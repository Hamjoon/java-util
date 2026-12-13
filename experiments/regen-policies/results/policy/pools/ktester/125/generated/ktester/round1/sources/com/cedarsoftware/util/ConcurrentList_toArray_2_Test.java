package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_toArray_2_Test {

    /**
     * Mocked backing list used for all tests.
     */
    @Mock
    private List<String> mockBackingList;

    /**
     * The instance under test – a ConcurrentList that wraps the mock.
     */
    private ConcurrentList<String> concurrentList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks and create the ConcurrentList that wraps the mock list.
        MockitoAnnotations.openMocks(this);
        concurrentList = new ConcurrentList<>(mockBackingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        reset(mockBackingList);
    }

    /**
     * Helper that creates a {@link ConcurrentList} wrapping a spy of the supplied list.
     */
    private static <E> ConcurrentList<E> wrapSpy(List<E> backing) {
        @SuppressWarnings("unchecked")
        List<E> spy = (List<E>) spy(backing);
        return new ConcurrentList<>(spy);
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        List<String> twoElements = Arrays.asList("one", "two");
        List<String> emptyStringList = Collections.emptyList();
        return Stream.of(// supplied array exactly fits list size – same instance returned
        Arguments.of(twoElements, new String[] { "one", "two" }, new String[] { "one", "two" }, "exact length – same instance returned"), // supplied array larger than list – same instance, extra slot set to null
        Arguments.of(twoElements, new String[] { "one", "two", "three" }, new String[] { "one", "two", null }, "larger array – same instance with trailing null"), // supplied array smaller – new array allocated
        Arguments.of(twoElements, new String[] { "placeholder" }, new String[] { "one", "two" }, "smaller array – new array allocated"), // null supplied array – NullPointerException
        Arguments.of(twoElements, null, NullPointerException.class, "null array – NPE"), // empty list, zero‑length array – same empty array instance
        Arguments.of(emptyStringList, new String[] {}, new String[] {}, "empty list, zero‑length array – same instance"), // empty list, larger array – same instance with all elements null
        Arguments.of(emptyStringList, new String[] { "a", "b", "c" }, new String[] { null, null, null }, "empty list, larger array – same instance with nulls"));
    }

    private static Stream<Arguments> supertypeCompatibilityProvider() {
        List<String> strings = Arrays.asList("one", "two");
        List<Integer> integers = Arrays.asList(1, 2, 3);
        return Stream.of(// Object[] of same length as string list
        Arguments.of(strings, new Object[2], new Object[] { "one", "two" }, "Object[] length 2 for String list"), // Number[] for Integer list
        Arguments.of(integers, new Number[3], new Number[] { 1, 2, 3 }, "Number[] length 3 for Integer list"));
    }

    private static Stream<Arguments> zeroLengthAllocationProvider() {
        List<String> oneString = Collections.singletonList("only");
        List<Integer> twoInts = Arrays.asList(1, 2);
        return Stream.of(Arguments.of(oneString, new String[0], new String[] { "only" }, "String list, zero‑length array"), Arguments.of(twoInts, new Integer[0], new Integer[] { 1, 2 }, "Integer list, zero‑length array"));
    }

    private static Stream<Arguments> largerArrayWithSentinelsProvider() {
        List<Integer> threeInts = Arrays.asList(1, 2, 3);
        return Stream.of(// Pre‑filled Object[] with sentinel strings
        Arguments.of(threeInts, new Object[] { "a", "b", "c", "d", "e" }, new Object[] { 1, 2, 3, null, "e" }, "Object[] larger than list with sentinel values"), // Empty list, larger Object[]
        Arguments.of(Collections.emptyList(), new Object[5], new Object[] { null, null, null, null, null }, "Empty list, larger Object[] – all slots null"));
    }

    @Test
    void toArray_returnsArrayFromBackingList() {
        // GIVEN
        String[] expected = new String[] { "alpha", "beta", "gamma" };
        // The mock should return the expected array when its toArray(T[]) method is invoked.
        when(mockBackingList.toArray(new String[0])).thenReturn(expected);
        // WHEN
        String[] result = concurrentList.toArray(new String[0]);
        // THEN
        assertArrayEquals(expected, result, "The array returned by ConcurrentList.toArray(T[]) must match the backing list's array");
        // Verify that the underlying list's toArray method was called exactly once with the same argument.
        verify(mockBackingList, times(1)).toArray(new String[0]);
    }

    @Test
    void toArray_usesProvidedArrayWhenItIsLargeEnough() {
        // GIVEN
        String[] supplied = new String[5];
        supplied[0] = "first";
        supplied[1] = "second";
        // According to List.toArray(T[]) contract, the backing list should fill the supplied array
        // and return it (or a larger one if it does not fit). We simulate the case where it fits.
        when(mockBackingList.toArray(supplied)).thenReturn(supplied);
        // WHEN
        String[] result = concurrentList.toArray(supplied);
        // THEN
        assertSame(supplied, result, "When the supplied array is large enough, the same instance should be returned");
        verify(mockBackingList, times(1)).toArray(supplied);
    }

    @Test
    void toArray_propagatesNullPointerExceptionFromBackingList() {
        // GIVEN
        when(mockBackingList.toArray((String[]) null)).thenThrow(NullPointerException.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> concurrentList.toArray((String[]) null), "A null argument should result in a NullPointerException propagated from the backing list");
        verify(mockBackingList, times(1)).toArray((String[]) null);
    }

    /* -------------------------------------------------------------
       1. Basic functionality
       ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("basicFunctionalityProvider")
    void toArray_basicFunctionality(List<String> backing, String[] supplied, Object expectedResult, String description) {
        // GIVEN
        ConcurrentList<String> cl = wrapSpy(backing);
        // WHEN / THEN
        if (expectedResult instanceof Class) {
            // Expected exception
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedResult;
            assertThrows(ex, () -> cl.toArray(supplied), "Expected exception for case: " + description);
        } else {
            Object[] expectedArray = (Object[]) expectedResult;
            String[] result = cl.toArray(supplied);
            assertArrayEquals(expectedArray, result, "Array content mismatch for case: " + description);
            // If the supplied array is expected to be returned, verify identity.
            if (supplied != null && supplied.length >= backing.size()) {
                assertSame(supplied, result, "Expected the same array instance for case: " + description);
            } else {
                assertNotSame(supplied, result, "Expected a newly allocated array for case: " + description);
            }
            // Verify delegation to the underlying list.
            verify(getBackingList(cl), times(1)).toArray(supplied);
        }
    }

    /* -------------------------------------------------------------
       2. Supertype array compatibility
       ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("supertypeCompatibilityProvider")
    void toArray_supertypeCompatibility(List<?> backing, Object[] supplied, Object[] expected, String description) {
        // GIVEN
        @SuppressWarnings("unchecked")
        ConcurrentList<Object> cl = wrapSpy((List<Object>) backing);
        // WHEN
        Object[] result = cl.toArray(supplied);
        // THEN
        assertArrayEquals(expected, result, "Array content mismatch for supertype compatibility case: " + description);
        assertSame(supplied, result, "Expected the same array instance for supertype compatibility case: " + description);
        verify(getBackingList(cl), times(1)).toArray(supplied);
    }

    /* -------------------------------------------------------------
       3. Incompatible array type
       ------------------------------------------------------------- */
    @Test
    void toArray_incompatibleArrayType() {
        // GIVEN: list of Strings, supplied Integer[] (incompatible)
        List<String> backing = Arrays.asList("a", "b");
        ConcurrentList<String> cl = wrapSpy(backing);
        Integer[] supplied = new Integer[2];
        // WHEN / THEN
        assertThrows(ArrayStoreException.class, () -> cl.toArray(supplied), "ArrayStoreException expected when backing list element type is incompatible with supplied array type");
        verify(getBackingList(cl), times(1)).toArray(supplied);
    }

    /* -------------------------------------------------------------
       4. Handling null elements
       ------------------------------------------------------------- */
    @Test
    void toArray_handlesNullElements() {
        // GIVEN: list contains null and a non‑null String
        List<String> backing = Arrays.asList(null, "z");
        ConcurrentList<String> cl = wrapSpy(backing);
        String[] supplied = new String[2];
        // WHEN
        String[] result = cl.toArray(supplied);
        // THEN
        assertArrayEquals(new String[] { null, "z" }, result, "Array must contain the null element followed by the non‑null element");
        assertSame(supplied, result, "When the supplied array is large enough, the same instance must be returned");
        verify(getBackingList(cl), times(1)).toArray(supplied);
    }

    /* -------------------------------------------------------------
       5. Zero‑length array allocation
       ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("zeroLengthAllocationProvider")
    void toArray_zeroLengthArrayAllocation(List<?> backing, Object[] supplied, Object[] expected, String description) {
        // GIVEN
        @SuppressWarnings("unchecked")
        ConcurrentList<Object> cl = wrapSpy((List<Object>) backing);
        // WHEN
        Object[] result = cl.toArray(supplied);
        // THEN
        assertArrayEquals(expected, result, "Zero‑length array allocation failed for case: " + description);
        assertNotSame(supplied, result, "A new array must be allocated when supplied array length is 0");
        verify(getBackingList(cl), times(1)).toArray(supplied);
    }

    /* -------------------------------------------------------------
       6. Larger array with sentinel values
       ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("largerArrayWithSentinelsProvider")
    void toArray_largerArrayWithSentinels(List<Integer> backing, Object[] supplied, Object[] expected, String description) {
        // GIVEN
        ConcurrentList<Integer> cl = wrapSpy(backing);
        // WHEN
        Object[] result = cl.toArray(supplied);
        // THEN
        assertArrayEquals(expected, result, "Array content mismatch for case: " + description);
        assertSame(supplied, result, "When supplied array is large enough, the same instance must be returned");
        verify(getBackingList(cl), times(1)).toArray(supplied);
    }

    /**
     * Retrieves the private {@code list} field from a {@link ConcurrentList} instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <E> List<E> getBackingList(ConcurrentList<E> cl) {
        try {
            Field f = ConcurrentList.class.getDeclaredField("list");
            f.setAccessible(true);
            return (List<E>) f.get(cl);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
