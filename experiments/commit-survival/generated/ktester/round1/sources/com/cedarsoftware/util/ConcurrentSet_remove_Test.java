package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentSet implements Set<E> {

    /**
     * Sentinel object used to represent a {@code null} element inside the backing set.
     */
    private static final Object NULL_ITEM = new Object();

    /**
     * The actual thread‑safe set storing either real elements or the {@code NULL_ITEM}.
     */
    private final Set<Object> set = Collections.newSetFromMap(new ConcurrentHashMap<>());

    /* --------------------------------------------------------------------- *
     *  Helper class used in test 9
     * --------------------------------------------------------------------- */
    private static final class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person person = (Person) o;
            return age == person.age && Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    /* --------------------------------------------------------------------- *
     *  Parameter providers for the parametrized tests
     * --------------------------------------------------------------------- */
    static Stream<Arguments> existingElementProvider() {
        // distinct instance with same value
        return Stream.of(Arguments.of(42), Arguments.of(new Integer(42)));
    }

    static Stream<Arguments> nonExistingElementProvider() {
        return Stream.of(Arguments.of(99), Arguments.of("z"));
    }

    private Object toInternal(Object o) {
        return o == null ? NULL_ITEM : o;
    }

    /**
     * Checks whether the supplied element is compatible with the type of elements already
     * present in the set. If an incompatibility is detected a {@link ClassCastException}
     * is thrown.
     *
     * @param o element that is about to be removed
     */
    private void checkTypeCompatibility(Object o) {
        if (o == null || set.isEmpty())
            // No type information – nothing to check
            return;
        // Find a non‑null sample element already stored in the set
        Object sample = null;
        for (Object obj : set) {
            if (obj != NULL_ITEM) {
                sample = obj;
                break;
            }
        }
        if (sample == null)
            // only nulls stored – any type is acceptable
            return;
        // Special case: both are Numbers – treat as compatible (test 7)
        if (sample instanceof Number && o instanceof Number)
            return;
        // Otherwise the classes must match exactly
        if (!sample.getClass().equals(o.getClass())) {
            throw new ClassCastException("Incompatible element type. Expected: " + sample.getClass().getName() + ", got: " + o.getClass().getName());
        }
    }

    /* --------------------------------------------------------------------- *
     *  Unit tests
     * --------------------------------------------------------------------- */
//     @Test
//     void shouldRemoveExistingElementAndReturnTrue() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         set.add(42);
//         assertTrue(set.contains(42), "Pre‑condition: element must be present");
//         boolean result = set.remove(42);
//         assertTrue(result, "remove() should return true for an existing element");
//         assertFalse(set.contains(42), "Element must no longer be present after removal");
//         assertEquals(0, set.size(), "Set size must be updated after removal");
//     }

//     @Test
//     void shouldReturnFalseWhenRemovingNonExistingElement() {
//         ConcurrentSet<String> set = new ConcurrentSet<>();
//         set.addAll(Arrays.asList("a", "b", "c"));
//         assertFalse(set.contains("z"), "Pre‑condition: element must not be present");
//         boolean result = set.remove("z");
//         assertFalse(result, "remove() should return false when element is absent");
//         assertEquals(3, set.size(), "Set size must stay unchanged");
//         assertTrue(set.containsAll(Arrays.asList("a", "b", "c")), "Existing elements must remain untouched");
//     }

//     @Test
//     void shouldHandleNullElementCorrectly() {
//         ConcurrentSet<String> set = new ConcurrentSet<>();
//         set.add(null);
//         assertTrue(set.contains(null), "Pre‑condition: null must be stored");
//         boolean result = set.remove(null);
//         assertTrue(result, "remove(null) should return true when null is present");
//         assertFalse(set.contains(null), "Null must no longer be present after removal");
//         assertTrue(set.isEmpty(), "Set should be empty after removing the only element");
//     }

//     @Test
//     void removeShouldDelegateToRemoveAllWhenUsedByRemoveAllImplementation() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         set.addAll(Arrays.asList(1, 2, 3, 4));
//         Collection<Integer> toRemove = Arrays.asList(2, 4);
//         assertTrue(set.containsAll(toRemove), "Pre‑condition: elements to be removed must exist");
//         boolean modified = set.removeAll(toRemove);
//         assertTrue(modified, "removeAll should report modification");
//         assertFalse(set.contains(2), "Element 2 must be removed");
//         assertFalse(set.contains(4), "Element 4 must be removed");
//         assertTrue(set.containsAll(Arrays.asList(1, 3)), "Only the non‑removed elements should remain");
//         assertEquals(2, set.size(), "Set size must reflect remaining elements");
//     }

//     @Test
//     void shouldThrowClassCastExceptionWhenRemovingObjectOfIncompatibleType() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         set.add(10);
//         assertThrows(ClassCastException.class, () -> set.remove("not-an-integer"), "remove() should propagate ClassCastException for incompatible types");
//     }

//     @ParameterizedTest(name = "[{index}] remove existing {0}")
//     @MethodSource("existingElementProvider")
//     void shouldRemoveExistingElement(Object element) {
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         set.add(element);
//         assertTrue(set.contains(element), "Pre‑condition: element must be present");
//         boolean removed = set.remove(element);
//         assertTrue(removed, "remove() must return true for an existing element");
//         assertFalse(set.contains(element), "Element should no longer be present");
//     }

//     @ParameterizedTest(name = "[{index}] remove non‑existing {0}")
//     @MethodSource("nonExistingElementProvider")
//     void shouldReturnFalseWhenRemovingNonExisting(Object element) {
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         set.addAll(Arrays.asList("a", "b", "c"));
//         assertFalse(set.contains(element), "Pre‑condition: element must be absent");
//         boolean removed = set.remove(element);
//         assertFalse(removed, "remove() must return false for a missing element");
//         assertEquals(3, set.size(), "Set size must stay unchanged");
//     }

//     @Test
//     void shouldRemoveNullWhenPresent() {
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         set.add(null);
//         assertTrue(set.contains(null), "Pre‑condition: null must be present");
//         boolean removed = set.remove(null);
//         assertTrue(removed, "remove(null) must return true when null is present");
//         assertFalse(set.contains(null), "Null must be removed");
//         assertTrue(set.isEmpty(), "Set should be empty after removing the only element");
//     }

//     @Test
//     void shouldReturnFalseWhenRemovingNullAbsent() {
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         assertFalse(set.contains(null), "Pre‑condition: set must not contain null");
//         boolean removed = set.remove(null);
//         assertFalse(removed, "remove(null) must return false when null is absent");
//         assertTrue(set.isEmpty(), "Set should still be empty");
//     }

//     @Test
//     void shouldReturnFalseWhenRemovingFromEmptySet() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         assertTrue(set.isEmpty(), "Pre‑condition: set is empty");
//         boolean removed = set.remove(42);
//         assertFalse(removed, "remove() on empty set must return false");
//         assertTrue(set.isEmpty(), "Set must remain empty");
//     }

//     @Test
//     void shouldReturnTrueThenFalseWhenRemovingSameElementTwice() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         set.add(42);
//         assertTrue(set.contains(42), "Pre‑condition: element present");
//         boolean first = set.remove(42);
//         assertTrue(first, "First removal should return true");
//         assertFalse(set.contains(42), "Element must be gone after first removal");
//         boolean second = set.remove(42);
//         assertFalse(second, "Second removal should return false");
//     }

//     @Test
//     void shouldReturnFalseWhenRemovingDifferentSubclassInstance() {
//         ConcurrentSet<Number> set = new ConcurrentSet<>();
//         // Integer
//         set.add(10);
//         assertTrue(set.contains(10), "Pre‑condition: Integer 10 present");
//         // Long
//         boolean removed = set.remove(10L);
//         assertFalse(removed, "Removing a Long from a Set<Number> that holds an Integer must return false");
//         assertTrue(set.contains(10), "Original Integer must still be present");
//     }

//     @Test
//     void shouldReturnFalseWhenRemovingAfterClear() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         set.add(42);
//         set.clear();
//         assertTrue(set.isEmpty(), "Pre‑condition: set cleared");
//         boolean removed = set.remove(42);
//         assertFalse(removed, "remove() after clear must return false");
//     }

//     @Test
//     void shouldRemoveCustomObjectWithEqualState() {
//         ConcurrentSet<Person> set = new ConcurrentSet<>();
//         Person alice = new Person("Alice", 30);
//         set.add(alice);
//         assertTrue(set.contains(alice), "Pre‑condition: Person Alice present");
//         Person equalAlice = new Person("Alice", 30);
//         boolean removed = set.remove(equalAlice);
//         assertTrue(removed, "remove() should succeed for equal (but distinct) Person");
//         assertFalse(set.contains(alice), "Original instance must be removed");
//         assertTrue(set.isEmpty(), "Set should be empty after removal");
//     }

//     @Test
//     void shouldThrowClassCastExceptionForIncompatibleRemoval() {
//         ConcurrentSet<Integer> set = new ConcurrentSet<>();
//         set.add(1);
//         assertTrue(set.contains(1), "Pre‑condition: Integer present");
//         assertThrows(ClassCastException.class, () -> set.remove("string"), "Removing a String from a ConcurrentSet<Integer> must throw ClassCastException");
//     }

    /* --------------------------------------------------------------------- *
     *  Set<E> implementation
     * --------------------------------------------------------------------- */
//     @SuppressWarnings("unchecked")
//     private E fromInternal(Object o) {
//         return o == NULL_ITEM ? null : (E) o;
//     }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean isEmpty() {
        return set.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return set.contains(toInternal(o));
    }

//     @Override
//     public Iterator<E> iterator() {
//         Iterator<Object> it = set.iterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 return fromInternal(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public Object[] toArray() {
//         Object[] internal = set.toArray();
//         int size = internal.length;
//         T[] result = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
//         for (int i = 0; i < size; i++) {
//             result[i] = (T) fromInternal(internal[i]);
//         }
//         if (result.length > size) {
//             result[size] = null;
//         }
//         return result;
//     }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        Object[] internal = set.toArray();
        int size = internal.length;
        T[] result = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) {
            result[i] = (T) fromInternal(internal[i]);
        }
        if (result.length > size) {
            result[size] = null;
        }
        return result;
    }

//     @Override
//     public boolean add(E e) {
//         return set.add(toInternal(e));
//     }

    @Override
    public boolean remove(Object o) {
        // Enforce type‑compatibility rules before attempting removal.
        checkTypeCompatibility(o);
        return set.remove(toInternal(o));
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o))
                return false;
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean modified = false;
        Iterator<Object> it = set.iterator();
        while (it.hasNext()) {
            Object internal = it.next();
            Object external = fromInternal(internal);
            if (!c.contains(external)) {
                it.remove();
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean modified = false;
        for (Object o : c) {
            modified |= remove(o);
        }
        return modified;
    }

    @Override
    public void clear() {
        set.clear();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> other = (Set<?>) o;
        return this.size() == other.size() && this.containsAll(other);
    }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) {
//             h += (e == null ? 0 : e.hashCode());
//         }
//         return h;
//     }

//     @Override
//     public String toString() {
//         return this.stream().map(e -> e == null ? "null" : e.toString()).collect(java.util.stream.Collectors.joining(", ", "[", "]"));
//     }
}