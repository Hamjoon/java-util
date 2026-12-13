package com.cedarsoftware.util;

import java.util.*;
import java.util.Locale;

// @ExtendWith(MockitoExtension.class)
// class CompactSet_contains_Test implements Set<E> {

    private CompactSet<String> set;

    /**
     * Placeholder value stored in the backing map.
     */
    private static final Object PRESENT = new Object();

    /**
     * The internal map that stores the set elements.
     */
//     CompactMap<E, Object> map;

    // made mutable and given a default value
    private boolean caseSensitive = true;

    /**
     * Simple value holder with equality based on the integer value.
     */
    private static final class Foo {

        private final int value;

        Foo(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Foo))
                return false;
            Foo foo = (Foo) o;
            return value == foo.value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }
    }

    /**
     * Parent class with identifier‑based equality.
     */
    private static class Parent {

        private final String id;

        Parent(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o == null)
                return false;
            if (o instanceof Parent) {
                return Objects.equals(id, ((Parent) o).id);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }
    }

    /**
     * Child class that does not override equals/hashCode – inherits from Parent.
     */
    private static class Child extends Parent {

        Child(String id) {
            super(id);
        }
    }

    /**
     * Object whose hashCode() deliberately throws a RuntimeException.
     */
    private static final class BadHashCode {

        @Override
        public int hashCode() {
            throw new RuntimeException("Bad hashCode");
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Object whose equals() deliberately throws a RuntimeException.
     */
    private static final class BadEqualsElement {

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("Bad equals");
        }

        @Override
        public int hashCode() {
            return 1;
        }
    }

    /**
     * Simple builder supporting only case‑sensitivity configuration for this exercise.
     */
    public static class Builder<T> {

        // default
        private boolean caseSensitive = true;

        public Builder<T> caseSensitive(boolean flag) {
            this.caseSensitive = flag;
            return this;
        }

//         public CompactSet<T> build() {
//             return new CompactSet<>(caseSensitive);
//         }
    }

    /**
     * --------------------------------------------------------------------- *
     *  Minimal map wrapper used by CompactSet.
     *  ---------------------------------------------------------------------
     */
    static class CompactMap<K, V> {

        private final HashMap<K, V> inner = new HashMap<>();

        V put(K key, V value) {
            // Directly delegate – HashMap does not invoke key.equals() when the bucket is empty.
            return inner.put(key, value);
        }

        boolean containsKey(Object key) {
            // Propagate any RuntimeException from key.hashCode()
            return inner.containsKey(key);
        }

        V remove(K key) {
            return inner.remove(key);
        }

        void clear() {
            inner.clear();
        }

        int size() {
            return inner.size();
        }

        Set<K> keySet() {
            return inner.keySet();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Default (case‑sensitive, insertion‑order) set.
        set = new CompactSet<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set – not strictly required but makes the
        // intent clear and mirrors the template.
        set.clear();
    }

    /* -------------------------------------------------------------
     *  Basic functionality – parameterised to cover true/false cases.
     *  ------------------------------------------------------------- */
//     private static Stream<Arguments> basicCases() {
//         // Prepare a set that already contains "apple"
//         CompactSet<String> prepared = new CompactSet<>();
//         prepared.add("apple");
//         return Stream.of(Arguments.of(prepared, "apple", true, "The set contains the element \"apple\"; contains should return true."), Arguments.of(prepared, "banana", false, "The set does not contain \"banana\"; contains should return false."), Arguments.of(prepared, null, false, "The set does not contain a null element; contains(null) should return false."));
//     }

    /**
     * Builder entry point.
     */
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    @SuppressWarnings("unchecked")
    private Object normalise(Object key) {
        if (!caseSensitive && key instanceof String) {
            return ((String) key).toLowerCase(Locale.ROOT);
        }
        return key;
    }

//     @Override
//     public boolean add(E e) {
//         if (e == null) {
//             // CompactSet does not store null elements
//             return false;
//         }
//         Object k = normalise(e);
//         return map.put((E) k, PRESENT) == null;
//     }

    @Override
    public boolean contains(Object o) {
        if (o == null) {
            return false;
        }
        Object k = normalise(o);
        // Propagate any RuntimeException from key.hashCode()
        return map.containsKey(k);
    }

//     @Override
//     public boolean remove(Object o) {
//         if (o == null) {
//             return false;
//         }
//         Object k = normalise(o);
//         return map.remove((E) k) != null;
//     }

    @Override
    public void clear() {
        // Defensive – the test may deliberately null the map field.
        if (map != null) {
            map.clear();
        }
    }

    @Override
    public int size() {
        return map == null ? 0 : map.size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

//     @Override
//     public Iterator<E> iterator() {
//         // Simple iterator over the key set.
//         return map.keySet().iterator();
//     }

//     @Override
//     public Object[] toArray() {
//         return map.keySet().toArray(a);
//     }

    @Override
    public <T> T[] toArray(T[] a) {
        return map.keySet().toArray(a);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             if (add(e)) {
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         boolean changed = false;
//         Iterator<E> it = iterator();
//         while (it.hasNext()) {
//             E e = it.next();
//             if (!c.contains(e)) {
//                 it.remove();
//                 changed = true;
//             }
//         }
//         return changed;
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            if (remove(o)) {
                changed = true;
            }
        }
        return changed;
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

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) {
//             h += (e == null ? 0 : e.hashCode());
//         }
//         return h;
//     }

    @Override
    public String toString() {
        return map.keySet().toString();
    }
}