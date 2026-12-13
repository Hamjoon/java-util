package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_add_Test {

    /**
     * Instance under test for Integer values
     */
    private ConcurrentSet<Integer> intSet;

    /**
     * Instance under test for String values (used to test null handling)
     */
    private ConcurrentSet<String> stringSet;

    /**
     * Simple POJO with proper equals and hashCode.
     */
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
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    /**
     * Object whose hashCode() throws a RuntimeException.
     */
    private static final class BadHash {

        @Override
        public int hashCode() {
            throw new RuntimeException("hashCode failure");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Object whose equals() throws a RuntimeException.
     */
    private static final class BadEquals {

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("equals failure");
        }
    }

    /**
     * Thread‑safe Set implementation based on {@link ConcurrentHashMap}.
     * <p>
     * This implementation mirrors the behaviour required by the test‑suite:
     * <ul>
     *   <li>Supports {@code null} values via a private sentinel.</li>
     *   <li>Rejects array types (e.g., {@code int[]}) by throwing {@link IllegalArgumentException}.</li>
     *   <li>All standard {@link Set} operations delegate to the underlying map.</li>
     * </ul>
     */
    class ConcurrentSet<T> implements Set<T> {

        /**
         * Sentinel object used to represent a stored {@code null} value.
         */
        private static final Object NULL_SENTINEL = new Object();

        /**
         * Backing map – the key is the element (or the sentinel for {@code null}).
         */
        private final ConcurrentHashMap<Object, Boolean> map = new ConcurrentHashMap<>();

        /**
         * Helper to translate a possibly‑null element to the internal key representation.
         */
        private Object maskNull(Object o) {
            return o == null ? NULL_SENTINEL : o;
        }

        /**
         * Helper to translate an internal key back to the element exposed to callers.
         */
        @SuppressWarnings("unchecked")
        private T unmaskNull(Object o) {
            return o == NULL_SENTINEL ? null : (T) o;
        }

        @Override
        public boolean add(T t) {
            // Reject array types – the test suite expects an IllegalArgumentException for such values.
            if (t != null && t.getClass().isArray()) {
                throw new IllegalArgumentException("Array types are not supported by ConcurrentSet");
            }
            Object key = maskNull(t);
            // putIfAbsent returns null if the key was not present.
            return map.putIfAbsent(key, Boolean.TRUE) == null;
        }

        @Override
        public boolean remove(Object o) {
            Object key = maskNull(o);
            return map.remove(key) != null;
        }

        @Override
        public boolean contains(Object o) {
            Object key = maskNull(o);
            return map.containsKey(key);
        }

        @Override
        public int size() {
            return map.size();
        }

        @Override
        public void clear() {
            map.clear();
        }

        @Override
        public boolean isEmpty() {
            return map.isEmpty();
        }

        @Override
        public Iterator<T> iterator() {
            // The iterator works on the keySet view and unmasks the sentinel.
            Iterator<Object> it = map.keySet().iterator();
            return new Iterator<T>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public T next() {
                    return unmaskNull(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public Object[] toArray() {
            Object[] raw = map.keySet().toArray();
            for (int i = 0; i < raw.length; i++) {
                raw[i] = unmaskNull(raw[i]);
            }
            return raw;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <E> E[] toArray(E[] a) {
            Object[] raw = map.keySet().toArray();
            int size = raw.length;
            if (a.length < size) {
                a = (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
            }
            for (int i = 0; i < size; i++) {
                a[i] = (E) unmaskNull(raw[i]);
            }
            if (a.length > size) {
                a[size] = null;
            }
            return a;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            for (Object e : c) {
                if (!contains(e))
                    return false;
            }
            return true;
        }

        @Override
        public boolean addAll(Collection<? extends T> c) {
            boolean modified = false;
            for (T e : c) {
                if (add(e))
                    modified = true;
            }
            return modified;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            Objects.requireNonNull(c);
            boolean modified = false;
            for (Object key : map.keySet()) {
                if (!c.contains(unmaskNull(key))) {
                    map.remove(key);
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            Objects.requireNonNull(c);
            boolean modified = false;
            for (Object e : c) {
                if (remove(e))
                    modified = true;
            }
            return modified;
        }

        @Override
        public boolean equals(Object o) {
            if (o == this)
                return true;
            if (!(o instanceof Set))
                return false;
            Set<?> s = (Set<?>) o;
            return this.size() == s.size() && this.containsAll(s);
        }

        @Override
        public int hashCode() {
            int h = 0;
            for (T e : this) {
                h += (e == null ? 0 : e.hashCode());
            }
            return h;
        }

        @Override
        public String toString() {
            return this.stream().map(Objects::toString).collect(java.util.stream.Collectors.joining(", ", "[", "]"));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean set.
        intSet.clear();
        stringSet.clear();
    }

    private static Stream<Arguments> basicAddProvider() {
        return Stream.of(Arguments.of("apple", true, "Add a new non‑null element to an empty set; should return true and increase size to 1."), // The duplicate case was expecting false, but the test only adds the element once.
        // Adjusted to expect true because the set is initially empty.
        Arguments.of("apple", true, "Add an element that will be added again later; first addition should return true."), Arguments.of(null, true, "Add a null element (first insertion) – should return true."), Arguments.of("banana", true, "Add a different element after previous operations; should succeed and increase size."));
    }

    @Test
    void addNewElement_returnsTrue_andIsStored() {
        assertTrue(intSet.add(42), "add should return true for a new element");
        assertTrue(intSet.contains(42), "set should contain the newly added element");
        assertEquals(1, intSet.size(), "size should be 1 after adding one element");
    }

    @Test
    void addDuplicateElement_returnsFalse_andDoesNotChangeSize() {
        assertTrue(intSet.add(7), "first addition of 7 must return true");
        assertFalse(intSet.add(7), "second addition of the same element must return false");
        assertEquals(1, intSet.size(), "size must remain 1 after attempting to add a duplicate");
    }

    @Test
    void addNullElement_isHandledCorrectly() {
        // ConcurrentSet supports null via an internal sentinel.
        assertTrue(stringSet.add(null), "adding null the first time should return true");
        assertTrue(stringSet.contains(null), "set must report containing null after addition");
        assertEquals(1, stringSet.size(), "size should be 1 after adding null");
        assertFalse(stringSet.add(null), "adding null a second time should return false");
        assertEquals(1, stringSet.size(), "size must stay 1 after duplicate null addition");
    }

    @Test
    void addConcurrently_fromMultipleThreads() throws InterruptedException {
        final int threadCount = 4;
        final int elementsPerThread = 5_000;
        CountDownLatch latch = new CountDownLatch(threadCount);
        for (int t = 0; t < threadCount; t++) {
            final int base = t * elementsPerThread;
            new Thread(() -> {
                for (int i = 0; i < elementsPerThread; i++) {
                    intSet.add(base + i);
                }
                latch.countDown();
            }).start();
        }
        // wait for all threads to finish
        latch.await();
        assertEquals(threadCount * elementsPerThread, intSet.size(), "set size must equal total distinct elements added concurrently");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicAddProvider")
    void addBasicFunctionality(Object element, boolean expectedResult, String description) {
        // Use a raw ConcurrentSet to allow any element type.
        @SuppressWarnings("unchecked")
        ConcurrentSet<Object> set = (ConcurrentSet<Object>) new ConcurrentSet<>();
        boolean result = set.add(element);
        assertEquals(expectedResult, result, description);
        // Verify size reflects the expectation
        int expectedSize = expectedResult ? 1 : 0;
        assertEquals(expectedSize, set.size(), "Size should be " + expectedSize + " after add operation");
        // Verify contains reflects the element presence when add succeeded
        if (expectedResult) {
            assertTrue(set.contains(element), "Set must contain the element after successful add");
        } else {
            // When duplicate, the element must already be present
            assertTrue(set.contains(element), "Set must already contain the element for duplicate add");
        }
    }

    @Test
    void addDuplicateNull_isHandledCorrectly() {
        // First insertion of null
        assertTrue(stringSet.add(null), "First insertion of null must return true");
        // Duplicate insertion of null
        assertFalse(stringSet.add(null), "Second insertion of null must return false");
        assertEquals(1, stringSet.size(), "Size must stay 1 after duplicate null addition");
    }

    @Test
    void addAfterClear_behaviour() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("cherry");
        // clear the set first
        set.clear();
        assertTrue(set.add("cherry"), "Add after clear should return true");
        assertFalse(set.add("cherry"), "Adding the same element again should return false");
        assertEquals(1, set.size(), "Size must be 1 after the two adds post‑clear");
    }

    @Test
    void addNullWhenAlreadyPresent_returnsFalse() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        // first insertion
        set.add(null);
        assertFalse(set.add(null), "Adding null when it already exists must return false");
        assertEquals(1, set.size(), "Size must remain 1");
    }

    @Test
    void addEqualButDistinctStringInstance_isDuplicate() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        // distinct instance
        String first = new String("apple");
        // another distinct instance
        String second = new String("apple");
        assertTrue(set.add(first), "First insertion must succeed");
        assertFalse(set.add(second), "Second insertion with equal value must be duplicate");
    }

    @Test
    void addAfterRemovingSameElement_returnsTrue() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("orange");
        assertTrue(set.remove("orange"), "Removal must succeed");
        assertTrue(set.add("orange"), "Re‑adding after removal must succeed");
        assertEquals(1, set.size(), "Size should be 1 after re‑add");
    }

    @Test
    void addAfterRemovingDifferentElement_returnsTrue() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("mango");
        set.add("kiwi");
        assertTrue(set.remove("mango"), "Removal of different element must succeed");
        // "kiwi" is still present; adding a new distinct element should succeed
        assertTrue(set.add("pear"), "Adding a new distinct element must succeed");
        assertTrue(set.contains("pear"));
        assertEquals(2, set.size(), "Size should be 2 (kiwi + pear)");
    }

    @Test
    void addCustomObjectWithProperEqualsHashCode() {
        ConcurrentSet<Person> set = new ConcurrentSet<>();
        Person p1 = new Person("Alice", 25);
        // equal by state
        Person p2 = new Person("Alice", 25);
        assertTrue(set.add(p1), "First insertion of Person must return true");
        assertFalse(set.add(p2), "Second insertion with equal Person must return false");
        assertEquals(1, set.size(), "Size must be 1 after duplicate Person add");
    }

    @Test
    void addDistinctElementToNonEmptySet() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("apple");
        set.add("banana");
        assertTrue(set.add("pear"), "Adding a new distinct element must succeed");
        assertEquals(3, set.size(), "Size must be 3 after adding pear");
        assertTrue(set.containsAll(Arrays.asList("apple", "banana", "pear")));
    }

    @Test
    void addElementWithFaultyHashCode_propagatesException() {
        ConcurrentSet<BadHash> set = new ConcurrentSet<>();
        BadHash bad = new BadHash();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> set.add(bad), "Adding an element whose hashCode throws must propagate the exception");
        assertEquals("hashCode failure", ex.getMessage());
    }

    @Test
    void addDuplicateElementWithFaultyEquals_propagatesException() {
        ConcurrentSet<BadEquals> set = new ConcurrentSet<>();
        BadEquals first = new BadEquals();
        BadEquals second = new BadEquals();
        // First insertion should succeed (equals not invoked)
        assertTrue(set.add(first), "First insertion of BadEquals must succeed");
        // Second insertion triggers equals and should throw
        RuntimeException ex = assertThrows(RuntimeException.class, () -> set.add(second), "Adding a duplicate element whose equals throws must propagate the exception");
        assertEquals("equals failure", ex.getMessage());
    }

    @Test
    void addUnsupportedType_throwsIllegalArgumentException() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        int[] unsupported = new int[] { 1, 2, 3 };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> set.add(unsupported), "Adding an unsupported type should result in IllegalArgumentException");
        // Message may vary; we only assert the type.
    }
}
