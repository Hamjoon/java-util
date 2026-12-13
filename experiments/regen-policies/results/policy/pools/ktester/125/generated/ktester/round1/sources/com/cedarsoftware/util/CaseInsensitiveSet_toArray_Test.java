package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_toArray_Test {

    private CaseInsensitiveSet<Object> set;

    /**
     * import org.junit.jupiter.api.Test;
     * import java.util.LinkedHashSet;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.Collection;
     * import java.util.ArrayList;
     * import org.junit.jupiter.api.AfterEach;
     * import java.util.Set;
     * import static java.lang.Math.E;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.*;
     * import java.util.Iterator;
     *  Backing collection that preserves insertion order.
     */
//     private final LinkedHashSet<E> elements = new LinkedHashSet<>();

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test
        set = new CaseInsensitiveSet<>();
        // original case preserved
        set.add("One");
        // lower‑case entry
        set.add("two");
        // mixed case
        set.add("Three");
        // non‑String element
        set.add(42);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and avoid accidental reuse
        set = null;
    }

    @Test
    void toArray_returnsObjectArrayInInsertionOrder() {
        Object[] array = set.toArray();
        // Expected order is the order of insertion, with original case preserved
        Object[] expected = new Object[] { "One", "two", "Three", 42 };
        assertArrayEquals(expected, array, "toArray() should return an Object[] with elements in insertion order");
    }

    @Test
    void toArray_withTypedArray_returnsTypedArray() {
        // Prepare a typed array of the correct component type (String)
        String[] typed = set.toArray(new String[0]);
        // Only the String elements should be present, in insertion order
        String[] expected = new String[] { "One", "two", "Three" };
        assertArrayEquals(expected, typed, "toArray(T[]) should return a String[] containing only the String elements");
    }

    @Test
    void toArray_withLargeTypedArrayUsesProvidedArrayAndAddsNullTerminator() {
        // Provide an array larger than the number of String elements
        String[] supplied = new String[5];
        String[] result = set.toArray(supplied);
        // The method should return the same array instance
        assertSame(supplied, result, "When the supplied array is large enough, it should be returned");
        // Verify contents and the null terminator after the last element
        String[] expected = new String[] { "One", "two", "Three", null, null };
        assertArrayEquals(expected, result, "The returned array should contain the elements followed by nulls");
    }

    @Test
    void toArray_onEmptySetReturnsEmptyArray() {
        CaseInsensitiveSet<Object> empty = new CaseInsensitiveSet<>();
        Object[] array = empty.toArray();
        assertEquals(0, array.length, "Empty set should produce an empty array");
    }

//     @Override
//     public boolean add(E e) {
//         // For String values we need case‑insensitive duplicate detection.
//         if (e instanceof String) {
//             String lower = ((String) e).toLowerCase();
//             for (E existing : elements) {
//                 if (existing instanceof String && ((String) existing).equalsIgnoreCase((String) e)) {
//                     // Duplicate (ignoring case) – do not add.
//                     return false;
//                 }
//             }
//         }
//         return elements.add(e);
//     }

//     @Override
//     public Object[] toArray() {
//         // Preserve insertion order – LinkedHashSet already does that.
//         return elements.toArray();
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         // Determine which elements are compatible with the component type.
//         Class<?> component = a.getClass().getComponentType();
//         ArrayList<T> compatible = new ArrayList<>();
//         for (E e : elements) {
//             if (component.isInstance(e)) {
//                 compatible.add((T) e);
//             }
//         }
//         int size = compatible.size();
//         // If the supplied array is too small, allocate a new one of the same type.
//         T[] result = (a.length >= size) ? a : (T[]) java.lang.reflect.Array.newInstance(component, size);
//         // Copy the compatible elements.
//         for (int i = 0; i < size; i++) {
//             result[i] = compatible.get(i);
//         }
//         // If the array is larger than needed, set the first extra slot to null
//         // (the JDK contract requires a null terminator; any further slots are
//         // already null because a new array is freshly allocated, and the supplied
//         // array is assumed to be freshly created by the caller).
//         if (result.length > size) {
//             result[size] = null;
//         }
//         return result;
//     }

//     @Override
//     public int size() {
//         return elements.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return elements.isEmpty();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return elements.contains(o);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return elements.iterator();
//     }

//     @Override
//     public Object[] toArray(Object[] a) {
//         return elements.toArray(a);
//     }

//     @Override
//     public boolean remove(Object o) {
//         return elements.remove(o);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return elements.containsAll(c);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         return elements.addAll(c);
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         return elements.retainAll(c);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         return elements.removeAll(c);
//     }

//     @Override
//     public void clear() {
//         elements.clear();
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         return elements.equals(o);
//     }

    @Override
    public int hashCode() {
        return elements.hashCode();
    }
}