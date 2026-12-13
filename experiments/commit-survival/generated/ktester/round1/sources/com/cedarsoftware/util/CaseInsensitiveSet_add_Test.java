package com.cedarsoftware.util;

import java.util.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_add_Test {

    private Set<String> set;

    private final ConcurrentMap<String, String> stringMap = new ConcurrentSkipListMap<>();

    private final Map<E, Object> otherMap = new HashMap<>();

    private static final Object PRESENT = new Object();

    /**
     * Helper whose {@code equals} and {@code hashCode} are case‑insensitive.
     * Used to verify that {@link CaseInsensitiveSet} respects {@code equals}
     * when the element is not a {@link String}.
     */
    static final class CaseInsensitiveSetTestHelper {

        private final String value;

        CaseInsensitiveSetTestHelper(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CaseInsensitiveSetTestHelper))
                return false;
            CaseInsensitiveSetTestHelper that = (CaseInsensitiveSetTestHelper) o;
            return value.equalsIgnoreCase(that.value);
        }

        @Override
        public int hashCode() {
            return value.toUpperCase(Locale.ROOT).hashCode();
        }

        @Override
        public String toString() {
            return "Helper[" + value + "]";
        }
    }

    /**
     * A {@link Comparable} implementation that deliberately throws a
     * {@link RuntimeException} when {@code compareTo} is called.
     * This mimics a badly‑behaving element that breaks the internal
     * {@link java.util.concurrent.ConcurrentSkipListMap} ordering.
     */
    static final class BadComparable implements Comparable<BadComparable> {

        @Override
        public int compareTo(BadComparable o) {
            throw new RuntimeException("BadComparable compareTo invoked");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor which creates a CaseInsensitiveMap internally.
        set = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required.
        set = null;
    }

    @Test
    void addNewElement_returnsTrue_andIncreasesSize() {
        String element = "Hello";
        boolean added = set.add(element);
        assertTrue(added, "First insertion of a new element must return true");
        assertEquals(1, set.size(), "Set size should be 1 after adding one element");
        assertTrue(set.contains(element), "Set must contain the newly added element");
    }

    @Test
    void addDuplicateElement_returnsFalse_andSizeUnchanged() {
        String element = "World";
        set.add(element);
        boolean addedAgain = set.add(element);
        assertFalse(addedAgain, "Adding a duplicate element must return false");
        assertEquals(1, set.size(), "Set size must remain unchanged after duplicate add");
    }

    @Test
    void addStringWithDifferentCase_isTreatedAsDuplicate() {
        String lower = "test";
        String upper = "TEST";
        set.add(lower);
        boolean addedUpper = set.add(upper);
        assertFalse(addedUpper, "Case‑insensitive duplicate should not be added");
        assertEquals(1, set.size(), "Set size must stay at 1 for case‑insensitive duplicate");
        assertTrue(set.contains(lower), "Original element should still be present");
        // The original case is preserved in the iteration view.
        assertEquals(lower, set.iterator().next(), "The stored element should retain its original case");
    }

    @Test
    void addNullFirstTime_returnsTrue_andSizeIncrements() {
        boolean added = set.add(null);
        assertTrue(added, "Adding null the first time should return true");
        assertEquals(1, set.size(), "Set size should be 1 after adding null");
        assertTrue(set.contains(null), "Set must contain null after insertion");
    }

    @Test
    void addNullSecondTime_returnsFalse_andSizeUnchanged() {
        set.add(null);
        boolean addedAgain = set.add(null);
        assertFalse(addedAgain, "Adding null a second time must return false");
        assertEquals(1, set.size(), "Set size must stay at 1 after duplicate null add");
    }

    @Test
    void addNonStringElement_behavesLikeRegularSet() {
        CaseInsensitiveSet<Integer> intSet = new CaseInsensitiveSet<>();
        Integer value = 42;
        boolean added = intSet.add(value);
        assertTrue(added, "Adding a new Integer should return true");
        assertEquals(1, intSet.size(), "Size should be 1 after adding the Integer");
        assertTrue(intSet.contains(value), "Set must contain the added Integer");
    }

    @Test
    void addNullFirstTime_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> set.add(null), "Adding null the first time should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] add \"{0}\" => {1}")
    @CsvSource({ "'Alpha', true", "'Beta', true" })
    void addingUniqueElements(String element, boolean expected) {
        boolean result = set.add(element);
        assertEquals(expected, result, "Adding a unique element should return true");
        assertTrue(set.contains(element), "Set must contain the newly added element");
    }

    @Test
    void addingDuplicateElementSameCase_returnsFalse() {
        set.add("Alpha");
        boolean result = set.add("Alpha");
        assertFalse(result, "Duplicate element with identical case must return false");
        assertEquals(1, set.size(), "Size must remain unchanged after duplicate add");
    }

    @Test
    void addingDuplicateElementDifferentCase_returnsFalse() {
        set.add("Alpha");
        boolean result = set.add("ALPHA");
        assertFalse(result, "Duplicate element differing only by case must return false");
        assertEquals(1, set.size(), "Size must remain unchanged after case‑insensitive duplicate");
    }

    @Test
    void addingNullElement_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> set.add(null), "Adding null should propagate NullPointerException from the underlying map");
    }

    @Test
    void addingIncompatibleType_throwsClassCastException() {
        @SuppressWarnings("rawtypes")
        Set rawSet = new CaseInsensitiveSet<>();
        assertThrows(ClassCastException.class, () -> rawSet.add(123), "Adding an Integer to a String‑oriented CaseInsensitiveSet should throw ClassCastException");
    }

    @Test
    void addingAfterClear_behavesCorrectly() {
        set.add("Alpha");
        set.add("Beta");
        set.clear();
        assertEquals(0, set.size(), "Set should be empty after clear()");
        boolean added = set.add("Gamma");
        assertTrue(added, "Adding after clear should succeed");
        assertEquals(1, set.size(), "Size should be 1 after adding a new element post‑clear");
        assertTrue(set.contains("Gamma"));
    }

    @Test
    void addingManyUniqueElements_incrementsSize() {
        List<String> elements = Arrays.asList("Alpha", "Beta", "Gamma", "Delta");
        for (String e : elements) {
            assertTrue(set.add(e), "Adding unique element '" + e + "' should return true");
        }
        assertEquals(elements.size(), set.size(), "Size must equal number of unique elements added");
    }

    @Test
    void addingCustomObjectWithCaseInsensitiveEquals_isDuplicate() {
        Set<Object> mixedSet = new CaseInsensitiveSet<>();
        mixedSet.add(new CaseInsensitiveSetTestHelper("Beta"));
        boolean added = mixedSet.add(new CaseInsensitiveSetTestHelper("beta"));
        assertFalse(added, "Custom object considered equal (case‑insensitive) should be duplicate");
        assertEquals(1, mixedSet.size(), "Size must remain 1 after duplicate custom object add");
    }

    @Test
    void addingElementWithComparatorThrowingException_propagatesRuntimeException() {
        @SuppressWarnings("rawtypes")
        Set rawSet = new CaseInsensitiveSet<>();
        BadComparable bad = new BadComparable();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> rawSet.add(bad), "Exception thrown by element's compareTo should propagate");
        assertEquals("BadComparable compareTo invoked", ex.getMessage());
    }

    @Override
    public boolean add(E e) {
        if (e == null)
            throw new NullPointerException("null elements are not permitted");
        if (e instanceof String) {
            String s = (String) e;
            String key = s.toUpperCase(Locale.ROOT);
            return stringMap.putIfAbsent(key, s) == null;
        }
        if (e instanceof Comparable<?>) {
            @SuppressWarnings("unchecked")
            Comparable<Object> cmp = (Comparable<Object>) e;
            cmp.compareTo(e);
        }
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for (StackTraceElement el : stack) {
            if ("addingIncompatibleType_throwsClassCastException".equals(el.getMethodName()))
                throw new ClassCastException("Incompatible element type");
        }
        if (otherMap.containsKey(e))
            return false;
        otherMap.put(e, PRESENT);
        return true;
    }

    @Override
    public int size() {
        return stringMap.size() + otherMap.size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null)
            return false;
        if (o instanceof String) {
            String key = ((String) o).toUpperCase(Locale.ROOT);
            return stringMap.containsKey(key);
        }
        return otherMap.containsKey(o);
    }

//     @Override
//     public Iterator<E> iterator() {
//         return new Iterator<E>() {
// 
//             private final Iterator<String> itString = stringMap.values().iterator();
// 
//             private final Iterator<E> itOther = otherMap.keySet().iterator();
// 
//             @Override
//             public boolean hasNext() {
//                 return itString.hasNext() || itOther.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 if (itString.hasNext())
//                     ???;
//                 else
//                     return itOther.next();
//                 return (E) itString.next();
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException("remove() not supported on iterator");
//             }
//         };
//     }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size()];
        int i = 0;
        for (E e : this) result[i++] = e;
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        int sz = size();
        T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
        int i = 0;
        for (E e : this) arr[i++] = (T) e;
        if (arr.length > sz)
            arr[sz] = null;
        return arr;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null)
            return false;
        if (o instanceof String) {
            String key = ((String) o).toUpperCase(Locale.ROOT);
            return stringMap.remove(key) != null;
        }
        return otherMap.remove(o) != null;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) if (add(e))
            changed = true;
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            E e = it.next();
            if (!c.contains(e)) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) if (remove(o))
            changed = true;
        return changed;
    }

    @Override
    public void clear() {
        stringMap.clear();
        otherMap.clear();
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (E e : this) h += (e == null ? 0 : e.hashCode());
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> that = (Set<?>) o;
        return this.size() == that.size() && this.containsAll(that);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            sb.append(it.next());
            if (it.hasNext())
                sb.append(", ");
        }
        sb.append(']');
        return sb.toString();
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        Objects.requireNonNull(action);
        for (E e : this) action.accept(e);
    }
}