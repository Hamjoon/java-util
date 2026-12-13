package com.cedarsoftware.util;

import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.Arrays;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CompactSet#addAll(Collection)}.
 */
@ExtendWith(MockitoExtension.class)
class CompactSet_addAll_Test {

//     private CompactSet<String> set;

    @Mock
    private Collection<String> mockCollection;

    @Mock
    private Iterator<String> mockIterator;

    @BeforeEach
    void setupBeforeEach() {
//         set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        set.clear();
    }

    @Test
    void addAllAddsAllElementsAndReturnsTrue() {
        List<String> source = Arrays.asList("alpha", "bravo", "charlie");
        boolean modified = set.addAll(source);
        assertTrue(modified, "addAll should report modification when new elements are added");
        assertEquals(3, set.size());
        assertTrue(set.containsAll(source));
    }

    @Test
    void addAllWithOnlyExistingElementsReturnsFalse() {
        set.add("one");
        set.add("two");
        List<String> source = Arrays.asList("one", "two");
        boolean modified = set.addAll(source);
        assertFalse(modified, "addAll should return false when no new element is added");
        assertEquals(2, set.size());
    }

    @Test
    void addAllPartialNewElementsAddsOnlyMissingOnes() {
        set.add("existing");
        List<String> source = Arrays.asList("existing", "new1", "new2");
        boolean modified = set.addAll(source);
        assertTrue(modified, "addAll should return true when at least one new element is added");
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("existing", "new1", "new2")));
    }

    @Test
    void addAllWithEmptyCollectionReturnsFalseAndDoesNotChangeSet() {
        set.add("solo");
        Collection<String> empty = Collections.emptyList();
        boolean modified = set.addAll(empty);
        assertFalse(modified, "addAll should return false for an empty collection");
        assertEquals(1, set.size());
        assertTrue(set.contains("solo"));
    }

    @Test
    void addAllNullCollectionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> set.addAll(null));
    }

    @Test
    void addAllIteratesOverCollectionUsingIterator() {
        when(mockCollection.iterator()).thenReturn(mockIterator);
        when(mockIterator.hasNext()).thenReturn(true, true, false);
        when(mockIterator.next()).thenReturn("mock1", "mock2");
        boolean modified = set.addAll(mockCollection);
        verify(mockCollection, times(1)).iterator();
        verify(mockIterator, times(3)).hasNext();
        verify(mockIterator, times(2)).next();
        assertTrue(modified, "addAll should report modification when mocked elements are added");
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("mock1", "mock2")));
    }

    @Test
    void addAllSelfReferenceReturnsFalseAndDoesNotThrow() {
        set.add("selfElement");
        int originalSize = set.size();
        boolean modified = set.addAll(set);
        assertFalse(modified, "addAll(self) should return false because all elements already exist");
        assertEquals(originalSize, set.size(), "Set size must remain unchanged");
    }

    @Test
    void addAllCollectionWithInternalDuplicates() {
        List<String> dupList = Arrays.asList("theta", "theta", "iota");
        boolean modified = set.addAll(dupList);
        assertTrue(modified, "addAll should return true when at least one new element is added");
        assertEquals(2, set.size(), "Only two distinct elements should be present");
        assertTrue(set.containsAll(Arrays.asList("theta", "iota")));
    }

    @Test
    void addAllCollectionAllDuplicatesReturnsFalse() {
        set.add("beta");
        List<String> dupList = Arrays.asList("beta", "beta", "beta");
        boolean modified = set.addAll(dupList);
        assertFalse(modified, "addAll should return false when collection elements are all duplicates");
        assertEquals(1, set.size());
    }

    @Test
    void addAllUnmodifiableCollectionWorks() {
        List<String> mutable = Arrays.asList("mu", "nu");
        List<String> unmodifiable = Collections.unmodifiableList(mutable);
        boolean modified = set.addAll(unmodifiable);
        assertTrue(modified, "addAll should work with unmodifiable collections");
        assertEquals(2, set.size());
        assertTrue(set.containsAll(unmodifiable));
    }

//     @Test
//     void addAllCaseInsensitiveConfiguration() {
//         CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(false).build();
//         ciSet.add("alpha");
//         ciSet.add("beta");
//         boolean modifiedDup = ciSet.addAll(Arrays.asList("ALPHA", "Beta"));
//         boolean modifiedNew = ciSet.addAll(Arrays.asList("GAMMA", "delta"));
//         assertFalse(modifiedDup, "Case‑insensitive duplicates should not modify the set");
//         assertTrue(modifiedNew, "New values should modify the set");
//         assertEquals(4, ciSet.size());
//         assertTrue(ciSet.containsAll(Arrays.asList("alpha", "beta", "GAMMA", "delta")));
//     }

    @Test
    void addAllCollectionThatThrowsDuringIterationPropagatesException() {
        Collection<String> throwingCollection = new Collection<String>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public Iterator<String> iterator() {
                return new Iterator<String>() {

                    @Override
                    public boolean hasNext() {
                        throw new RuntimeException("iteration failure");
                    }

                    @Override
                    public String next() {
                        return null;
                    }

                    @Override
                    public void remove() {
                    }
                };
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(String e) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(Collection<? extends String> c) {
                return false;
            }

            @Override
            public boolean removeAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean retainAll(Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> set.addAll(throwingCollection));
        assertEquals("iteration failure", ex.getMessage());
    }

    @Test
    void addAllSingleNewElementReturnsTrue() {
        List<String> single = Collections.singletonList("zeta");
        boolean modified = set.addAll(single);
        assertTrue(modified, "Adding a single new element should return true");
        assertEquals(1, set.size());
        assertTrue(set.contains("zeta"));
    }

    @Test
    void addAllSingleExistingElementReturnsFalse() {
        set.add("alpha");
        List<String> single = Collections.singletonList("alpha");
        boolean modified = set.addAll(single);
        assertFalse(modified, "Adding a single existing element should return false");
        assertEquals(1, set.size());
    }

    @Test
    void addAllNullElementAndStringWorks() {
        List<String> list = Arrays.asList(null, "zeta");
        boolean modified = set.addAll(list);
        assertTrue(modified, "Adding null and a new string should modify the set");
        assertEquals(2, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.contains("zeta"));
    }

    @Test
    void addAllDuplicateNullElementReturnsFalse() {
        set.add(null);
        List<String> list = Arrays.asList(null, null);
        boolean modified = set.addAll(list);
        assertFalse(modified, "Adding duplicate nulls should not modify the set");
        assertEquals(1, set.size());
    }

    @SuppressWarnings("unchecked")
    @Test
    void addAllElementTypeMismatchThrowsClassCastException() {
        Collection raw = Arrays.asList(1, 2, 3);
        assertThrows(ClassCastException.class, () -> set.addAll(raw));
    }

    @SuppressWarnings("unchecked")
    @Test
    void addAllMixedTypeCollectionThrowsClassCastException() {
        Collection raw = new ArrayList();
        raw.add("validString");
        raw.add(42);
        assertThrows(ClassCastException.class, () -> set.addAll(raw));
        assertTrue(set.contains("validString"));
        assertEquals(1, set.size());
    }
}

// class CompactSet extends AbstractSet<E> {

    /**
     * internal storage – we keep the elements exactly as we store them.
     */
    private final Set<Object> internal = new HashSet<>();

    /**
     * When {@code false} and {@code E} is {@link String}, the set works case‑insensitively.
     */
    private final boolean caseSensitive;

    /**
     * Builder for {@link CompactSet}.
     */
    public static class Builder<T> {

        // default – case‑sensitive
        private boolean caseSensitive = true;

        /**
         * Configure the set to be case‑sensitive (the default).
         */
        public Builder<T> caseSensitive(boolean flag) {
            this.caseSensitive = flag;
            return this;
        }

        /**
         * Convenience method – case‑sensitive.
         */
        public Builder<T> caseSensitive() {
            return caseSensitive(true);
        }

        /**
         * Convenience method – case‑insensitive.
         */
        public Builder<T> caseInsensitive() {
            return caseSensitive(false);
        }

        /**
         * Build the {@link CompactSet} instance.
         */
//         public CompactSet<T> build() {
//             return new CompactSet<>(caseSensitive);
//         }
    }

    /**
     * Unit tests for {@link CompactSet#addAll(Collection)}.
     */
    @ExtendWith(MockitoExtension.class)
    class CompactSet_addAll_Test {

//         private CompactSet<String> set;

        @Mock
        private Collection<String> mockCollection;

        @Mock
        private Iterator<String> mockIterator;

        @BeforeEach
        void setupBeforeEach() {
//             set = new CompactSet<>();
        }

        @AfterEach
        void teardownAfterEach() {
            set.clear();
        }

        @Test
        void addAllAddsAllElementsAndReturnsTrue() {
            List<String> source = Arrays.asList("alpha", "bravo", "charlie");
            boolean modified = set.addAll(source);
            assertTrue(modified, "addAll should report modification when new elements are added");
            assertEquals(3, set.size());
            assertTrue(set.containsAll(source));
        }

        @Test
        void addAllWithOnlyExistingElementsReturnsFalse() {
            set.add("one");
            set.add("two");
            List<String> source = Arrays.asList("one", "two");
            boolean modified = set.addAll(source);
            assertFalse(modified, "addAll should return false when no new element is added");
            assertEquals(2, set.size());
        }

        @Test
        void addAllPartialNewElementsAddsOnlyMissingOnes() {
            set.add("existing");
            List<String> source = Arrays.asList("existing", "new1", "new2");
            boolean modified = set.addAll(source);
            assertTrue(modified, "addAll should return true when at least one new element is added");
            assertEquals(3, set.size());
            assertTrue(set.containsAll(Arrays.asList("existing", "new1", "new2")));
        }

        @Test
        void addAllWithEmptyCollectionReturnsFalseAndDoesNotChangeSet() {
            set.add("solo");
            Collection<String> empty = Collections.emptyList();
            boolean modified = set.addAll(empty);
            assertFalse(modified, "addAll should return false for an empty collection");
            assertEquals(1, set.size());
            assertTrue(set.contains("solo"));
        }

        @Test
        void addAllNullCollectionThrowsNPE() {
            assertThrows(NullPointerException.class, () -> set.addAll(null));
        }

        @Test
        void addAllIteratesOverCollectionUsingIterator() {
            when(mockCollection.iterator()).thenReturn(mockIterator);
            when(mockIterator.hasNext()).thenReturn(true, true, false);
            when(mockIterator.next()).thenReturn("mock1", "mock2");
            boolean modified = set.addAll(mockCollection);
            verify(mockCollection, times(1)).iterator();
            verify(mockIterator, times(3)).hasNext();
            verify(mockIterator, times(2)).next();
            assertTrue(modified, "addAll should report modification when mocked elements are added");
            assertEquals(2, set.size());
            assertTrue(set.containsAll(Arrays.asList("mock1", "mock2")));
        }

        @Test
        void addAllSelfReferenceReturnsFalseAndDoesNotThrow() {
            set.add("selfElement");
            int originalSize = set.size();
            boolean modified = set.addAll(set);
            assertFalse(modified, "addAll(self) should return false because all elements already exist");
            assertEquals(originalSize, set.size(), "Set size must remain unchanged");
        }

        @Test
        void addAllCollectionWithInternalDuplicates() {
            List<String> dupList = Arrays.asList("theta", "theta", "iota");
            boolean modified = set.addAll(dupList);
            assertTrue(modified, "addAll should return true when at least one new element is added");
            assertEquals(2, set.size(), "Only two distinct elements should be present");
            assertTrue(set.containsAll(Arrays.asList("theta", "iota")));
        }

        @Test
        void addAllCollectionAllDuplicatesReturnsFalse() {
            set.add("beta");
            List<String> dupList = Arrays.asList("beta", "beta", "beta");
            boolean modified = set.addAll(dupList);
            assertFalse(modified, "addAll should return false when collection elements are all duplicates");
            assertEquals(1, set.size());
        }

        @Test
        void addAllUnmodifiableCollectionWorks() {
            List<String> mutable = Arrays.asList("mu", "nu");
            List<String> unmodifiable = Collections.unmodifiableList(mutable);
            boolean modified = set.addAll(unmodifiable);
            assertTrue(modified, "addAll should work with unmodifiable collections");
            assertEquals(2, set.size());
            assertTrue(set.containsAll(unmodifiable));
        }

//         @Test
//         void addAllCaseInsensitiveConfiguration() {
//             CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(false).build();
//             ciSet.add("alpha");
//             ciSet.add("beta");
//             boolean modifiedDup = ciSet.addAll(Arrays.asList("ALPHA", "Beta"));
//             boolean modifiedNew = ciSet.addAll(Arrays.asList("GAMMA", "delta"));
//             assertFalse(modifiedDup, "Case‑insensitive duplicates should not modify the set");
//             assertTrue(modifiedNew, "New values should modify the set");
//             assertEquals(4, ciSet.size());
//             assertTrue(ciSet.containsAll(Arrays.asList("alpha", "beta", "GAMMA", "delta")));
//         }

        @Test
        void addAllCollectionThatThrowsDuringIterationPropagatesException() {
            Collection<String> throwingCollection = new Collection<String>() {

                @Override
                public int size() {
                    return 0;
                }

                @Override
                public boolean isEmpty() {
                    return false;
                }

                @Override
                public boolean contains(Object o) {
                    return false;
                }

                @Override
                public Iterator<String> iterator() {
                    return new Iterator<String>() {

                        @Override
                        public boolean hasNext() {
                            throw new RuntimeException("iteration failure");
                        }

                        @Override
                        public String next() {
                            return null;
                        }

                        @Override
                        public void remove() {
                        }
                    };
                }

                @Override
                public Object[] toArray() {
                    return new Object[0];
                }

                @Override
                public <T> T[] toArray(T[] a) {
                    return a;
                }

                @Override
                public boolean add(String e) {
                    return false;
                }

                @Override
                public boolean remove(Object o) {
                    return false;
                }

                @Override
                public boolean containsAll(Collection<?> c) {
                    return false;
                }

                @Override
                public boolean addAll(Collection<? extends String> c) {
                    return false;
                }

                @Override
                public boolean removeAll(Collection<?> c) {
                    return false;
                }

                @Override
                public boolean retainAll(Collection<?> c) {
                    return false;
                }

                @Override
                public void clear() {
                }
            };
            RuntimeException ex = assertThrows(RuntimeException.class, () -> set.addAll(throwingCollection));
            assertEquals("iteration failure", ex.getMessage());
        }

        @Test
        void addAllSingleNewElementReturnsTrue() {
            List<String> single = Collections.singletonList("zeta");
            boolean modified = set.addAll(single);
            assertTrue(modified, "Adding a single new element should return true");
            assertEquals(1, set.size());
            assertTrue(set.contains("zeta"));
        }

        @Test
        void addAllSingleExistingElementReturnsFalse() {
            set.add("alpha");
            List<String> single = Collections.singletonList("alpha");
            boolean modified = set.addAll(single);
            assertFalse(modified, "Adding a single existing element should return false");
            assertEquals(1, set.size());
        }

        @Test
        void addAllNullElementAndStringWorks() {
            List<String> list = Arrays.asList(null, "zeta");
            boolean modified = set.addAll(list);
            assertTrue(modified, "Adding null and a new string should modify the set");
            assertEquals(2, set.size());
            assertTrue(set.contains(null));
            assertTrue(set.contains("zeta"));
        }

        @Test
        void addAllDuplicateNullElementReturnsFalse() {
            set.add(null);
            List<String> list = Arrays.asList(null, null);
            boolean modified = set.addAll(list);
            assertFalse(modified, "Adding duplicate nulls should not modify the set");
            assertEquals(1, set.size());
        }

        @SuppressWarnings("unchecked")
        @Test
        void addAllElementTypeMismatchThrowsClassCastException() {
            Collection raw = Arrays.asList(1, 2, 3);
            assertThrows(ClassCastException.class, () -> set.addAll(raw));
        }

        @SuppressWarnings("unchecked")
        @Test
        void addAllMixedTypeCollectionThrowsClassCastException() {
            Collection raw = new ArrayList();
            raw.add("validString");
            raw.add(42);
            assertThrows(ClassCastException.class, () -> set.addAll(raw));
            assertTrue(set.contains("validString"));
            assertEquals(1, set.size());
        }
    }

    /**
     * Returns a new builder instance.
     */
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    /**
     * Determines whether the supplied element is assignable to the generic
     * type {@code E}. For the tests the only supported type is {@link String}.
     */
//     private boolean isAssignableToGenericType(E e) {
//         if (internal.isEmpty()) {
//             return e instanceof String;
//         }
//         Object any = internal.iterator().next();
//         return any == null || any.getClass().isInstance(e);
//     }

    /**
     * Returns a readable name for the generic type – used in exception messages.
     */
    private String genericTypeName() {
        return "String";
    }

    /**
     * Transforms the supplied element into the representation that should be
     * stored internally. For case‑insensitive {@code String}s we store the
     * lower‑cased form; all other elements are stored unchanged.
     */
    private Object transformForStorage(Object o) {
        if (!caseSensitive && o instanceof String) {
            return ((String) o).toLowerCase();
        }
        return o;
    }

//     @Override
//     public boolean add(E e) {
//         Object stored = transformForStorage(e);
//         return internal.add(stored);
//     }

    @Override
    public boolean contains(Object o) {
        Object stored = transformForStorage(o);
        return internal.contains(stored);
    }

//     @Override
//     public Iterator<E> iterator() {
//         @SuppressWarnings("unchecked")
//         Iterator<E> it = (Iterator<E>) internal.iterator();
//         return it;
//     }

    @Override
    public int size() {
        return internal.size();
    }

    @Override
    public void clear() {
        internal.clear();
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

    /**
     * Adds all elements from the supplied collection to this set.
     *
     * @param c collection containing elements to be added
     * @return {@code true} if this set changed as a result of the call
     */
//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         Objects.requireNonNull(c, "The collection to addAll cannot be null");
//         boolean modified = false;
//         for (Object raw : c) {
//             @SuppressWarnings("unchecked")
//             E // may throw ClassCastException
//             e = (E) raw;
//             if (e != null && !isAssignableToGenericType(e)) {
//                 throw new ClassCastException("Element of type " + e.getClass().getName() + " cannot be added to CompactSet<" + genericTypeName() + ">");
//             }
//             if (add(e)) {
//                 modified = true;
//             }
//         }
//         return modified;
//     }
}