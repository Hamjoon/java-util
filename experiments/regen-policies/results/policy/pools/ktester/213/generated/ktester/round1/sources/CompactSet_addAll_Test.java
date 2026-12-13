package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_addAll_Test {

    private CompactSet<String> set;

    @Mock
    private Collection<String> mockCollection;

    @Mock
    private Iterator<String> mockIterator;

    @BeforeEach
    void setupBeforeEach() {
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared after each test to avoid cross‑test contamination
        set.clear();
    }

    @Test
    void addAllAddsAllElementsAndReturnsTrue() {
        // given
        List<String> source = Arrays.asList("alpha", "bravo", "charlie");
        // when
        boolean modified = set.addAll(source);
        // then
        assertTrue(modified, "addAll should report modification when new elements are added");
        assertEquals(3, set.size());
        assertTrue(set.containsAll(source));
    }

    @Test
    void addAllWithOnlyExistingElementsReturnsFalse() {
        // given
        set.add("one");
        set.add("two");
        List<String> source = Arrays.asList("one", "two");
        // when
        boolean modified = set.addAll(source);
        // then
        assertFalse(modified, "addAll should return false when no new element is added");
        assertEquals(2, set.size());
    }

    @Test
    void addAllPartialNewElementsAddsOnlyMissingOnes() {
        // given
        set.add("existing");
        List<String> source = Arrays.asList("existing", "new1", "new2");
        // when
        boolean modified = set.addAll(source);
        // then
        assertTrue(modified, "addAll should return true when at least one new element is added");
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("existing", "new1", "new2")));
    }

    @Test
    void addAllWithEmptyCollectionReturnsFalseAndDoesNotChangeSet() {
        // given
        set.add("solo");
        Collection<String> empty = Collections.emptyList();
        // when
        boolean modified = set.addAll(empty);
        // then
        assertFalse(modified, "addAll should return false for an empty collection");
        assertEquals(1, set.size());
        assertTrue(set.contains("solo"));
    }

    @Test
    void addAllNullCollectionThrowsNPE() {
        // given
        // nothing – just the set
        // when / then
        assertThrows(NullPointerException.class, () -> set.addAll(null));
    }

    @Test
    void addAllIteratesOverCollectionUsingIterator() {
        // given – configure mock collection/iterator
        when(mockCollection.iterator()).thenReturn(mockIterator);
        // two elements then end
        when(mockIterator.hasNext()).thenReturn(true, true, false);
        when(mockIterator.next()).thenReturn("mock1", "mock2");
        // when
        boolean modified = set.addAll(mockCollection);
        // then – verify iteration behaviour
        verify(mockCollection, times(1)).iterator();
        // called for each element + final check
        verify(mockIterator, times(3)).hasNext();
        verify(mockIterator, times(2)).next();
        // also verify the set state
        assertTrue(modified, "addAll should report modification when mocked elements are added");
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("mock1", "mock2")));
    }

    @Test
    void addAllSelfReferenceReturnsFalseAndDoesNotThrow() {
        // given
        set.add("selfElement");
        int originalSize = set.size();
        // when
        // adding the set to itself
        boolean modified = set.addAll(set);
        // then
        assertFalse(modified, "addAll(self) should return false because all elements already exist");
        assertEquals(originalSize, set.size(), "Set size must remain unchanged");
    }

    @Test
    void addAllCollectionWithInternalDuplicates() {
        // given
        List<String> dupList = Arrays.asList("theta", "theta", "iota");
        // when
        boolean modified = set.addAll(dupList);
        // then
        assertTrue(modified, "addAll should return true when at least one new element is added");
        assertEquals(2, set.size(), "Only two distinct elements should be present");
        assertTrue(set.containsAll(Arrays.asList("theta", "iota")));
    }

    @Test
    void addAllCollectionAllDuplicatesReturnsFalse() {
        // given
        // ensure "beta" is already present
        set.add("beta");
        List<String> dupList = Arrays.asList("beta", "beta", "beta");
        // when
        boolean modified = set.addAll(dupList);
        // then
        assertFalse(modified, "addAll should return false when collection elements are all duplicates");
        assertEquals(1, set.size());
    }

    @Test
    void addAllUnmodifiableCollectionWorks() {
        // given
        List<String> mutable = Arrays.asList("mu", "nu");
        List<String> unmodifiable = Collections.unmodifiableList(mutable);
        // when
        boolean modified = set.addAll(unmodifiable);
        // then
        assertTrue(modified, "addAll should work with unmodifiable collections");
        assertEquals(2, set.size());
        assertTrue(set.containsAll(unmodifiable));
    }

    @Test
    void addAllCaseInsensitiveConfiguration() {
        // given – create a case‑insensitive set and pre‑populate it
        CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(false).build();
        ciSet.add("alpha");
        ciSet.add("beta");
        // when – adding duplicates with different case
        boolean modifiedDup = ciSet.addAll(Arrays.asList("ALPHA", "Beta"));
        // when – adding genuinely new values
        boolean modifiedNew = ciSet.addAll(Arrays.asList("GAMMA", "delta"));
        // then
        assertFalse(modifiedDup, "Case‑insensitive duplicates should not modify the set");
        assertTrue(modifiedNew, "New values should modify the set");
        assertEquals(4, ciSet.size());
        assertTrue(ciSet.containsAll(Arrays.asList("alpha", "beta", "GAMMA", "delta")));
    }

    @Test
    void addAllCollectionThatThrowsDuringIterationPropagatesException() {
        // given – a collection whose iterator throws RuntimeException on hasNext()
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
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> set.addAll(throwingCollection));
        assertEquals("iteration failure", ex.getMessage());
    }

    @Test
    void addAllSingleNewElementReturnsTrue() {
        // given
        List<String> single = Collections.singletonList("zeta");
        // when
        boolean modified = set.addAll(single);
        // then
        assertTrue(modified, "Adding a single new element should return true");
        assertEquals(1, set.size());
        assertTrue(set.contains("zeta"));
    }

    @Test
    void addAllSingleExistingElementReturnsFalse() {
        // given
        set.add("alpha");
        List<String> single = Collections.singletonList("alpha");
        // when
        boolean modified = set.addAll(single);
        // then
        assertFalse(modified, "Adding a single existing element should return false");
        assertEquals(1, set.size());
    }

    @Test
    void addAllNullElementAndStringWorks() {
        // given
        List<String> list = Arrays.asList(null, "zeta");
        // when
        boolean modified = set.addAll(list);
        // then
        assertTrue(modified, "Adding null and a new string should modify the set");
        assertEquals(2, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.contains("zeta"));
    }

    @Test
    void addAllDuplicateNullElementReturnsFalse() {
        // given
        set.add(null);
        List<String> list = Arrays.asList(null, null);
        // when
        boolean modified = set.addAll(list);
        // then
        assertFalse(modified, "Adding duplicate nulls should not modify the set");
        assertEquals(1, set.size());
    }

    @SuppressWarnings("unchecked")
    @Test
    void addAllElementTypeMismatchThrowsClassCastException() {
        // given – raw collection of Integers to bypass compile‑time generic check
        Collection raw = Arrays.asList(1, 2, 3);
        // when / then
        assertThrows(ClassCastException.class, () -> set.addAll(raw));
    }

    @SuppressWarnings("unchecked")
    @Test
    void addAllMixedTypeCollectionThrowsClassCastException() {
        // given – first element is a String (valid), second is Integer (invalid)
        Collection raw = new ArrayList();
        raw.add("validString");
        raw.add(42);
        // when – first element should be added, second should cause exception
        assertThrows(ClassCastException.class, () -> set.addAll(raw));
        // Ensure that the valid element was added before the exception propagated
        assertTrue(set.contains("validString"));
        assertEquals(1, set.size());
    }
}
