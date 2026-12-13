package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_toArray_2_Test {

    private CaseInsensitiveSet<String> caseInsensitiveSet;

    /**
     *  The backing map.  The key is the case‑insensitive representation for
     *  {@link String} values (lower‑cased using {@link Locale#ROOT}); for all other
     *  types the key is the element itself.  The value is the original element
     * import java.util.Map;
     * import java.util.LinkedHashMap;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.Test;
     * import java.util.Locale;
     * import java.util.Collection;
     * import java.util.Arrays;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.*;
     * import java.util.Objects;
     * import java.util.AbstractSet;
     * import org.junit.jupiter.api.AfterEach;
     * import java.util.stream.Stream;
     * import static java.lang.Math.E;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.util.Iterator;
     *  (preserving case for strings).
     */
//     private final Map<Object, E> map = new LinkedHashMap<>();

    /**
     * A case‑insensitive {@link java.util.Set} implementation.
     * <p>
     * Strings are compared in a case‑insensitive manner (using {@link Locale#ROOT}),
     * but the original string (with its original case) is retained for iteration
     * and for the values stored in the set.
     *
     * @param <E> the element type
     */
    class CaseInsensitiveSet<E> extends AbstractSet<E> {

        /**
         * Backing map: key = case‑insensitive representation, value = original element
         */
        private final Map<Object, E> map = new LinkedHashMap<>();

        /**
         * Helper to obtain the map key for an element
         */
        private Object mapKey(Object element) {
            if (element instanceof String) {
                return ((String) element).toLowerCase(Locale.ROOT);
            }
            return element;
        }

        @Override
        public boolean add(E e) {
            Objects.requireNonNull(e, "CaseInsensitiveSet does not permit null elements");
            Object key = mapKey(e);
            if (map.containsKey(key)) {
                return false;
            }
            map.put(key, e);
            return true;
        }

        @Override
        public boolean contains(Object o) {
            if (o == null) {
                return false;
            }
            return map.containsKey(mapKey(o));
        }

        @Override
        public boolean remove(Object o) {
            if (o == null) {
                return false;
            }
            return map.remove(mapKey(o)) != null;
        }

        @Override
        public void clear() {
            map.clear();
        }

        @Override
        public int size() {
            return map.size();
        }

        @Override
        public Iterator<E> iterator() {
            return map.values().iterator();
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            boolean modified = false;
            for (E e : c) {
                if (add(e)) {
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public Object[] toArray() {
            return map.values().toArray();
        }

        /**
         * Implements {@link Collection#toArray(Object[])} respecting the contract.
         */
        @SuppressWarnings("unchecked")
        @Override
        public <T> T[] toArray(T[] a) {
            Objects.requireNonNull(a, "Array argument cannot be null");
            int size = size();
            T[] result = a;
            if (a.length < size) {
                // allocate a new array of the same runtime component type
                result = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
            }
            int i = 0;
            for (E e : this) {
                // may throw ArrayStoreException if incompatible
                result[i++] = (T) e;
            }
            if (result.length > size) {
                // set first surplus element to null
                result[size] = null;
            }
            return result;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        caseInsensitiveSet = new CaseInsensitiveSet<>();
        caseInsensitiveSet.add("One");
        caseInsensitiveSet.add("two");
        caseInsensitiveSet.add("THREE");
    }

    @AfterEach
    void teardownAfterEach() {
        caseInsensitiveSet.clear();
    }

    // Example of a parameterized source – not strictly required but kept for extensibility.
    private static Stream<Arguments> emptySetArrayProvider() {
        return Stream.of(Arguments.of(new String[0], new String[0]), Arguments.of(new String[5], new String[5]));
    }

    /**
     * Returns the key used in the internal map for the supplied element.
     *
     * @param element the element whose map key is required
     * @return the map key (lower‑cased string for {@link String}s, otherwise the element itself)
     */
    private Object mapKey(Object element) {
        if (element instanceof String) {
            return ((String) element).toLowerCase(Locale.ROOT);
        }
        return element;
    }

    /**
     * Verify that toArray(T[]) returns an array containing all elements
     * when the supplied array has length 0 (the typical usage pattern).
     */
    @Test
    void toArray_WithZeroLengthArray_ReturnsExactSizedArray() {
        String[] emptyArray = new String[0];
        String[] result = caseInsensitiveSet.toArray(emptyArray);
        assertEquals(3, result.length, "Result array should contain exactly three elements");
        assertTrue(new ArrayList<>(java.util.Arrays.asList(result)).containsAll(java.util.Arrays.asList("One", "two", "THREE")), "Result array must contain the original strings (case preserved)");
    }

    /**
     * Verify that when the supplied array is larger than the set size,
     * the extra slot(s) are set to {@code null} as per {@link Collection#toArray(Object[])} contract.
     */
    @Test
    void toArray_WithLargerArray_FillsRemainingSlotsWithNull() {
        String[] largerArray = new String[5];
        java.util.Arrays.fill(largerArray, "placeholder");
        String[] result = caseInsensitiveSet.toArray(largerArray);
        assertSame(largerArray, result, "When the provided array is large enough, the same instance should be returned");
        assertEquals(5, result.length, "Result array length must match the supplied array length");
        Collection<String> firstThree = java.util.Arrays.asList(result[0], result[1], result[2]);
        assertTrue(firstThree.containsAll(java.util.Arrays.asList("One", "two", "THREE")), "First three entries must be the set elements");
        assertNull(result[3], "Surplus slot should be null");
        assertNull(result[4], "Surplus slot should be null");
    }

    /**
     * Verify that a correctly sized array is populated and returned unchanged.
     */
    @Test
    void toArray_WithExactSizedArray_ReturnsSameArrayFilled() {
        String[] exactArray = new String[3];
        String[] result = caseInsensitiveSet.toArray(exactArray);
        assertSame(exactArray, result, "When the supplied array size matches the set size, the same instance should be returned");
        assertEquals(3, result.length);
        assertTrue(new ArrayList<>(java.util.Arrays.asList(result)).containsAll(java.util.Arrays.asList("One", "two", "THREE")), "Array must contain all set elements preserving original case");
    }

    /**
     * Verify that the case‑insensitive behaviour of the set does not affect the
     * content of the array returned by {@code toArray(T[])} – the original
     * strings are preserved.
     */
    @Test
    void toArray_PreservesOriginalCaseOfStrings() {
        caseInsensitiveSet.add("FoO");
        // duplicate, should be ignored
        caseInsensitiveSet.add("foo");
        String[] result = caseInsensitiveSet.toArray(new String[0]);
        assertEquals(4, result.length, "Set should contain four distinct elements (case‑insensitive duplicate ignored)");
        assertTrue(java.util.Arrays.asList(result).contains("FoO"), "Original case of the first inserted string must be preserved");
        assertFalse(java.util.Arrays.asList(result).contains("foo"), "Duplicate differing only by case should not appear separately");
    }

    /**
     * Empty set – supplied zero‑length array should be returned unchanged.
     */
    @Test
    void toArray_EmptySet_WithZeroLengthArray_ReturnsSameArrayInstance() {
        caseInsensitiveSet.clear();
        String[] supplied = new String[0];
        String[] result = caseInsensitiveSet.toArray(supplied);
        assertSame(supplied, result, "Empty set should return the exact array instance supplied");
        assertEquals(0, result.length);
    }

    /**
     * Empty set – supplied larger array should have its first element set to null.
     */
    @Test
    void toArray_EmptySet_WithLargerArray_FillsFirstSlotWithNull() {
        caseInsensitiveSet.clear();
        String[] supplied = new String[5];
        java.util.Arrays.fill(supplied, "placeholder");
        String[] result = caseInsensitiveSet.toArray(supplied);
        assertSame(supplied, result, "When the supplied array is large enough, the same instance should be returned");
        assertNull(result[0], "First element must be null according to the Collection contract");
        for (int i = 1; i < result.length; i++) {
            assertNull(result[i], "Surplus slots should be null");
        }
    }

    /**
     * Supplying an array whose length exactly matches the set size should
     * populate and return the same array instance.
     */
    @Test
    void toArray_ArraySizeEqualToSetSize_PopulatesAndReturnsSameArray() {
        caseInsensitiveSet.clear();
        caseInsensitiveSet.addAll(java.util.Arrays.asList("Apple", "Banana", "Cherry"));
        String[] supplied = new String[3];
        String[] result = caseInsensitiveSet.toArray(supplied);
        assertSame(supplied, result, "Array of exact size must be returned");
        assertEquals(3, result.length);
        assertTrue(java.util.Arrays.asList(result).containsAll(java.util.Arrays.asList("Apple", "Banana", "Cherry")), "Array must contain all set elements");
    }

    /**
     * Supplying an array that is too small forces the method to allocate a new array.
     */
    @Test
    void toArray_ArraySizeSmallerThanSetSize_AllocatesNewArray() {
        caseInsensitiveSet.clear();
        caseInsensitiveSet.addAll(java.util.Arrays.asList("Apple", "Banana", "Cherry"));
        String[] supplied = new String[2];
        String[] result = caseInsensitiveSet.toArray(supplied);
        assertNotSame(supplied, result, "A new array should be allocated when supplied array is too small");
        assertEquals(3, result.length, "Result array must have the correct size");
        assertTrue(java.util.Arrays.asList(result).containsAll(java.util.Arrays.asList("Apple", "Banana", "Cherry")), "Result array must contain all set elements");
    }

    /**
     * Supplying a larger array should fill the extra slot with {@code null}
     * and leave the rest untouched.
     */
    @Test
    void toArray_ArraySizeLargerThanSetSize_FillsRemainingWithNull() {
        caseInsensitiveSet.clear();
        caseInsensitiveSet.addAll(java.util.Arrays.asList("Apple", "Banana", "Cherry"));
        String[] supplied = new String[5];
        java.util.Arrays.fill(supplied, "unchanged");
        String[] result = caseInsensitiveSet.toArray(supplied);
        assertSame(supplied, result, "When the supplied array is large enough, the same instance should be returned");
        Collection<String> firstThree = java.util.Arrays.asList(result[0], result[1], result[2]);
        assertTrue(firstThree.containsAll(java.util.Arrays.asList("Apple", "Banana", "Cherry")), "First three entries must be the set elements");
        assertNull(result[3], "Slot after the last element must be null");
        assertEquals("unchanged", result[4], "Trailing slots beyond the first null are left untouched");
    }

    /**
     * Passing {@code null} as the array argument must throw {@link NullPointerException}.
     */
    @Test
    void toArray_NullArrayArgument_ThrowsNullPointerException() {
        caseInsensitiveSet.clear();
        caseInsensitiveSet.add("Anything");
        assertThrows(NullPointerException.class, () -> caseInsensitiveSet.toArray((String[]) null), "Supplying null array should raise NullPointerException");
    }

    /**
     * Supplying an array of an incompatible component type must throw {@link ArrayStoreException}.
     */
    @Test
    void toArray_IncompatibleArrayComponentType_ThrowsArrayStoreException() {
        caseInsensitiveSet.clear();
        caseInsensitiveSet.add("StringValue");
        Integer[] incompatible = new Integer[3];
        assertThrows(ArrayStoreException.class, () -> caseInsensitiveSet.toArray(incompatible), "Supplying an array with incompatible component type should raise ArrayStoreException");
    }

    /**
     * Verify case‑insensitive duplicate handling when converting to an array.
     * Adding "Apple" and "apple" should result in a single stored element.
     */
    @Test
    void toArray_CaseInsensitiveDuplicate_StoresSingleElementPreservingOriginalCase() {
        caseInsensitiveSet.clear();
        caseInsensitiveSet.add("Apple");
        // duplicate, ignored
        caseInsensitiveSet.add("apple");
        caseInsensitiveSet.add("Banana");
        String[] result = caseInsensitiveSet.toArray(new String[2]);
        assertEquals(2, result.length, "Set should contain only two distinct elements");
        assertTrue(java.util.Arrays.asList(result).contains("Apple"), "Original case of the first inserted duplicate must be preserved");
        assertTrue(java.util.Arrays.asList(result).contains("Banana"), "Non‑duplicate element must be present");
        assertFalse(java.util.Arrays.asList(result).contains("apple"), "Duplicate differing only by case must not appear separately");
    }

//     @Override
//     public boolean add(E e) {
//         Objects.requireNonNull(e, "CaseInsensitiveSet does not permit null elements");
//         Object key = mapKey(e);
//         if (map.containsKey(key)) {
//             return false;
//         }
//         map.put(key, e);
//         return true;
//     }

//     @Override
//     public boolean contains(Object o) {
//         if (o == null)
//             return false;
//         return map.containsKey(mapKey(o));
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (o == null)
//             return false;
//         return map.remove(mapKey(o)) != null;
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return map.values().iterator();
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean modified = false;
//         for (E e : c) {
//             if (add(e)) {
//                 modified = true;
//             }
//         }
//         return modified;
//     }

//     @Override
//     public Object[] toArray() {
//         return map.values().toArray();
//     }

    /**
     * Implements {@link Collection#toArray(Object[])} respecting the contract:
     * <ul>
     *   <li>If the supplied array is large enough, it is filled with the set
     *       elements, the element immediately after the last populated slot is
     *       set to {@code null}, and the same array instance is returned.</li>
     *   <li>If the supplied array is too small, a new array of the same runtime
     *       component type is allocated, populated and returned.</li>
     *   <li>If the supplied array is {@code null}, a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If an element cannot be stored in the supplied array because of an
     *       incompatible component type, an {@link ArrayStoreException} is
     *       thrown by the JVM when the assignment occurs.</li>
     * </ul>
     *
     * @param a the array into which the elements of the set are to be stored,
     *          if it is big enough; otherwise, a new array of the same runtime
     *          type is allocated for this purpose.
     * @param <T> the component type of the array
     * @return an array containing the elements of the set
     */
//     @SuppressWarnings("unchecked")
//     @Override
//     public <T> T[] toArray(T[] a) {
//         Objects.requireNonNull(a, "Array argument cannot be null");
//         int size = size();
//         T[] resultArray = a;
//         // If the supplied array is too small, allocate a new one of the same
//         // component type.
//         if (a.length < size) {
//             resultArray = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
//         }
//         // Populate the array.
//         int i = 0;
//         for (E e : this) {
//             // This assignment may throw ArrayStoreException if the component
//             // type is incompatible – exactly what the contract requires.
//             resultArray[i++] = (T) e;
//         }
//         // If the array is larger than the number of elements, set the first
//         // surplus slot to null as required by the Collection contract.
//         if (resultArray.length > size) {
//             resultArray[size] = null;
//         }
//         // When we allocated a new array we must return it; otherwise we return
//         // the original supplied array (which may now contain a trailing null).
//         return resultArray;
//     }
}