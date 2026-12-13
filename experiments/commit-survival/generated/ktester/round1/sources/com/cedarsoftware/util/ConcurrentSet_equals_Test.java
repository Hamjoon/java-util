package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ConcurrentModificationException;

// Mockito not required but kept from template
@ExtendWith(MockitoExtension.class)
class ConcurrentSet_equals_Test {

    // No shared state needed for the equals tests, but the fields are kept for possible future use.
    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid cross‑test contamination.
        intSet.clear();
        stringSet.clear();
    }

    @Test
    void equalsSameInstance() {
        assertTrue(intSet.equals(intSet), "A set must be equal to itself");
    }

    @Test
    void equalsWithAnotherConcurrentSetSameElements() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        ConcurrentSet<Integer> other = new ConcurrentSet<>();
        // order different on purpose
        other.addAll(Arrays.asList(3, 2, 1));
        assertTrue(intSet.equals(other), "Two ConcurrentSet instances with same elements must be equal");
        assertTrue(other.equals(intSet), "Equality must be symmetric");
    }

    @Test
    void equalsWithStandardHashSetSameElements() {
        intSet.addAll(Arrays.asList(4, 5, 6));
        Set<Integer> hashSet = new HashSet<>(Arrays.asList(6, 5, 4));
        assertTrue(intSet.equals(hashSet), "ConcurrentSet should be equal to any Set with the same elements");
        // HashSet's equals implementation also checks element equality, so symmetry holds.
        assertTrue(hashSet.equals(intSet), "Equality must be symmetric with standard Set implementations");
    }

    @Test
    void equalsDifferentSize() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        Set<Integer> other = new HashSet<>(Arrays.asList(1, 2));
        assertFalse(intSet.equals(other), "Sets with different sizes must not be equal");
    }

    @Test
    void equalsDifferentElements() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        Set<Integer> other = new HashSet<>(Arrays.asList(1, 2, 4));
        assertFalse(intSet.equals(other), "Sets with different elements must not be equal");
    }

    @Test
    void equalsAgainstNonSetObject() {
        intSet.add(1);
        String notASet = "I am not a set";
        assertFalse(intSet.equals(notASet), "Equals must return false when compared with a non‑Set object");
    }

    @Test
    void equalsAgainstNull() {
        intSet.add(1);
        assertFalse(intSet.equals(null), "Equals must return false when compared with null");
    }

    @Test
    void equalsWithNullElements() {
        stringSet.addAll(Arrays.asList("a", null, "b"));
        Set<String> other = new HashSet<>(Arrays.asList(null, "b", "a"));
        assertTrue(stringSet.equals(other), "Sets containing null elements must be compared correctly");
    }

    @Test
    void equalsWhenOtherContainsThrowsClassCastException() {
        // TreeSet without a comparator throws ClassCastException when an element of an
        // incompatible type is queried.
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("hello");
        // expects Comparable<Integer>
        Set<Integer> treeSet = new TreeSet<>();
        // populate so size matches
        treeSet.add(1);
        // The sizes are equal (both 1) but treeSet.contains("hello") will throw ClassCastException.
        assertFalse(cs.equals(treeSet), "Equals must return false if other.contains throws ClassCastException");
    }

    @Test
    void equalsWhenOtherContainsThrowsNullPointerException() {
        // Create a Set implementation that throws NPE when contains(null) is called.
        Set<Object> naughtySet = new AbstractSet<>() {

            private final Set<Object> delegate = new HashSet<>();

            @Override
            public Iterator<Object> iterator() {
                return delegate.iterator();
            }

            @Override
            public int size() {
                return delegate.size();
            }

            @Override
            public boolean contains(Object o) {
                if (o == null) {
                    throw new NullPointerException("Null not allowed");
                }
                return delegate.contains(o);
            }
        };
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("x", null));
        // cs size = 2, naughtySet size = 0 (we keep it empty to match size after we add a dummy element)
        // To reach the same size we add a dummy element.
        naughtySet.add("dummy");
        // Now make sizes equal by adding a dummy element to cs as well.
        cs.add("dummy");
        // cs now contains: "x", null, "dummy"
        // naughtySet contains: "dummy"
        // Adjust sizes to be equal (both 3) by adding extra elements to naughtySet.
        naughtySet.add("y");
        naughtySet.add("z");
        // At this point both sets have size 3, but calling naughtySet.contains(null) will throw NPE.
        assertFalse(cs.equals(naughtySet), "Equals must return false if other.contains throws NullPointerException");
    }

    @Test
    void equalsBothEmptySets() {
        // Both sets are freshly instantiated and therefore empty.
        assertTrue(intSet.equals(new HashSet<>()), "Two empty sets must be equal");
        assertTrue(new HashSet<>().equals(intSet), "Symmetry for empty sets");
    }

    @Test
    void equalsSetWithNullAndMissingElement() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        // missing '1', has null
        Set<Integer> other = new HashSet<>(Arrays.asList(null, 2, 3));
        assertFalse(intSet.equals(other), "A set containing null instead of a real element must not be equal");
    }

    @Test
    void equalsCustomSetThrowingRuntimeException() {
        Set<Integer> explodingSet = new AbstractSet<>() {

            @Override
            public Iterator<Integer> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 1;
            }

            @Override
            public boolean contains(Object o) {
                throw new RuntimeException("boom!");
            }
        };
        intSet.add(42);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> intSet.equals(explodingSet), "RuntimeException from other.contains should propagate");
        assertEquals("boom!", ex.getMessage());
    }

    @Test
    void equalsCustomSetThrowingClassCastException() {
        Set<Integer> classCastSet = new AbstractSet<>() {

            @Override
            public Iterator<Integer> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 1;
            }

            @Override
            public boolean contains(Object o) {
                throw new ClassCastException("bad type");
            }
        };
        intSet.add(1);
        assertFalse(intSet.equals(classCastSet), "ClassCastException should be caught and result in false");
    }

    @Test
    void equalsCustomSetSizeThrowsRuntimeException() {
        Set<Integer> sizeBomb = new AbstractSet<>() {

            @Override
            public Iterator<Integer> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                throw new RuntimeException("size exploded");
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }
        };
        intSet.add(1);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> intSet.equals(sizeBomb), "Exception from other.size() should propagate");
        assertEquals("size exploded", ex.getMessage());
    }

    @Test
    void equalsCustomSetContainsThrowsNullPointerException() {
        Set<Integer> npeSet = new AbstractSet<>() {

            @Override
            public Iterator<Integer> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 2;
            }

            @Override
            public boolean contains(Object o) {
                throw new NullPointerException("null not welcome");
            }
        };
        intSet.addAll(Arrays.asList(1, 2));
        assertFalse(intSet.equals(npeSet), "NullPointerException should be caught and result in false");
    }

    @Test
    void equalsCustomSetContainsThrowsClassCastExceptionOnNull() {
        Set<Integer> ccOnNullSet = new AbstractSet<>() {

            @Override
            public Iterator<Integer> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 1;
            }

            @Override
            public boolean contains(Object o) {
                if (o == null) {
                    throw new ClassCastException("null not allowed");
                }
                return false;
            }
        };
        // ConcurrentSet contains a null element.
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.add(null);
        // make size 2 to match other (size 1) after we add dummy
        cs.add(1);
        cs.add(2);
        // Adjust size to be equal (both 1) – we will remove the extra elements.
        cs.clear();
        cs.add(null);
        assertFalse(cs.equals(ccOnNullSet), "ClassCastException on null should be caught and result in false");
    }

    @Test
    void equalsCustomSetContainsThrowsNullPointerExceptionOnNull() {
        Set<Integer> npeOnNullSet = new AbstractSet<>() {

            @Override
            public Iterator<Integer> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 1;
            }

            @Override
            public boolean contains(Object o) {
                if (o == null) {
                    throw new NullPointerException("null not allowed");
                }
                return false;
            }
        };
        // ConcurrentSet contains a null element.
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.add(null);
        assertFalse(cs.equals(npeOnNullSet), "NullPointerException on null should be caught and result in false");
    }

    @Test
    void equalsCustomSetModifiesDuringContains() {
        // The other set will modify the ConcurrentSet while equals iterates over it.
        // For simplicity we make `contains` throw ConcurrentModificationException directly.
        Set<Integer> modifyingSet = new AbstractSet<>() {

            @Override
            public Iterator<Integer> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 1;
            }

            @Override
            public boolean contains(Object o) {
                throw new ConcurrentModificationException("modified during iteration");
            }
        };
        intSet.add(10);
        ConcurrentModificationException ex = assertThrows(ConcurrentModificationException.class, () -> intSet.equals(modifyingSet), "ConcurrentModificationException should propagate");
        assertEquals("modified during iteration", ex.getMessage());
    }
}