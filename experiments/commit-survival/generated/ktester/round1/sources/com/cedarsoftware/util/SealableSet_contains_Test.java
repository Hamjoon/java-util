package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SealableSet_contains_Test {

    private SealableSet<Integer> set;

    private volatile boolean sealed = false;

    private Supplier<Boolean> sealedSupplier = () -> sealed;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh set for each test, pre‑populate with known values
        set = new SealableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(null);
        // Ensure the set is in an unsealed state before each test
        sealed = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset sealed flag to avoid cross‑test contamination
        sealed = false;
    }

    /* --------------------------------------------------------------
     * 1. Delegation scenarios – using a mocked Set
     * -------------------------------------------------------------- */
    private static Stream<Arguments> delegationScenarios() {
        return Stream.of(Arguments.of("apple", true, "Underlying set contains the element \"apple\"."), Arguments.of("banana", false, "Underlying set does NOT contain the element \"banana\"."), Arguments.of(null, true, "Underlying set contains null."), Arguments.of(null, false, "Underlying set does NOT contain null."));
    }

    @Test
    void containsReturnsTrueForExistingElement() {
        assertTrue(set.contains(10), "Set should contain element 10");
        assertTrue(set.contains(20), "Set should contain element 20");
    }

    @Test
    void containsReturnsTrueForNullWhenNullIsPresent() {
        assertTrue(set.contains(null), "Set should contain null");
    }

    @Test
    void containsReturnsFalseForMissingElement() {
        assertFalse(set.contains(30), "Set should not contain element 30");
    }

    @Test
    void containsReturnsFalseForNullWhenNullIsAbsent() {
        // Create a set without null
        SealableSet<Integer> noNullSet = new SealableSet<>(sealedSupplier);
        noNullSet.add(1);
        noNullSet.add(2);
        assertFalse(noNullSet.contains(null), "Set without null should not contain null");
    }

    @Test
    void containsWorksWhenSealed() {
        // make the set read‑only
        sealed = true;
        // contains is a read‑only operation, it must still work
        assertTrue(set.contains(10));
        assertTrue(set.contains(null));
        assertFalse(set.contains(99));
    }

    @Test
    void containsReflectsChangesInUnderlyingSet() {
        // Directly modify the underlying set via the public API
        set.add(99);
        assertTrue(set.contains(99));
        set.remove(10);
        assertFalse(set.contains(10));
    }

    @Test
    void containsWithCollectionConstructor() {
        List<Integer> initial = Arrays.asList(5, 6, null);
        SealableSet<Integer> fromCollection = new SealableSet<>(initial, sealedSupplier);
        assertTrue(fromCollection.contains(5));
        assertTrue(fromCollection.contains(6));
        assertTrue(fromCollection.contains(null));
        assertFalse(fromCollection.contains(7));
    }

    @Test
    void containsWithSetConstructor() {
        Set<Integer> backing = new HashSet<>(Arrays.asList(100, 200));
        SealableSet<Integer> fromSet = new SealableSet<>(backing, sealedSupplier);
        assertTrue(fromSet.contains(100));
        assertTrue(fromSet.contains(200));
        assertFalse(fromSet.contains(300));
        // Mutate the original backing set and verify the SealableSet sees the change
        backing.add(300);
        assertTrue(fromSet.contains(300));
    }

    @ParameterizedTest(name = "[{index}] contains({0}) → {1} – {2}")
    @MethodSource("delegationScenarios")
    void containsDelegatesToUnderlyingSet(Object argument, boolean expectedResult, String _description) throws Exception {
        // Create a mock Set that returns the expectedResult for the given argument
        @SuppressWarnings("unchecked")
        Set<Object> mockedSet = mock(Set.class);
        // For any argument, return false unless it equals the expected one
        when(mockedSet.contains(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return Objects.equals(arg, argument) ? expectedResult : false;
        });
        // Build a SealableSet and replace its private delegate via reflection
        SealableSet<Object> sealable = new SealableSet<>(sealedSupplier);
        Field f = SealableSet.class.getDeclaredField("set");
        f.setAccessible(true);
        f.set(sealable, mockedSet);
        assertEquals(expectedResult, sealable.contains(argument));
        // Verify that the underlying set's contains method was indeed called
        verify(mockedSet, times(1)).contains(argument);
    }

    @Test
    void containsPropagatesUnsupportedOperationException() throws Exception {
        // Mock a Set that throws UnsupportedOperationException from contains()
        @SuppressWarnings("unchecked")
        Set<String> mockedSet = mock(Set.class);
        when(mockedSet.contains("cucumber")).thenThrow(new UnsupportedOperationException("read‑only view"));
        SealableSet<String> sealable = new SealableSet<>(sealedSupplier);
        Field f = SealableSet.class.getDeclaredField("set");
        f.setAccessible(true);
        f.set(sealable, mockedSet);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> sealable.contains("cucumber"));
        assertEquals("read‑only view", ex.getMessage());
    }

    @Test
    void containsReturnsFalseForDifferentTypeObject() throws Exception {
        // Underlying set contains only Strings
        Set<String> backing = new HashSet<>(Arrays.asList("x", "y"));
        SealableSet<String> sealable = new SealableSet<>(backing, sealedSupplier);
        Object foreign = new Object();
        // The Set's contains will simply return false for a non‑String object
        assertFalse(sealable.contains(foreign));
    }

    /* --------------------------------------------------------------
     * 2. Diverse Set implementations (TreeSet, emptySet, etc.)
     * -------------------------------------------------------------- */
    @Test
    void containsWithTreeSetPositive() {
        TreeSet<String> tree = new TreeSet<>(Arrays.asList("orange", "apple"));
        SealableSet<String> sealable = new SealableSet<>(tree, sealedSupplier);
        assertTrue(sealable.contains("orange"));
    }

    @Test
    void containsWithTreeSetNegative() {
        TreeSet<String> tree = new TreeSet<>(Arrays.asList("orange", "apple"));
        SealableSet<String> sealable = new SealableSet<>(tree, sealedSupplier);
        assertFalse(sealable.contains("pear"));
    }

    @Test
    void containsTreeSetNullReturnsFalse() {
        // TreeSet does not permit null – it throws NPE, we verify that the exception is propagated
        TreeSet<String> tree = new TreeSet<>(Arrays.asList("a", "b"));
        SealableSet<String> sealable = new SealableSet<>(tree, sealedSupplier);
        assertThrows(NullPointerException.class, () -> sealable.contains(null));
    }

    @Test
    void containsEmptySetAlwaysFalse() {
        Set<String> empty = Collections.emptySet();
        SealableSet<String> sealable = new SealableSet<>(empty, sealedSupplier);
        assertFalse(sealable.contains("apple"));
    }

    @Test
    void containsWithHashSetDifferentObjectType() {
        Set<String> backing = new HashSet<>(Arrays.asList("alpha", "beta"));
        SealableSet<String> sealable = new SealableSet<>(backing, sealedSupplier);
        assertFalse(sealable.contains(new Object()));
    }

    /* --------------------------------------------------------------
     * 3. Exception propagation scenarios
     * -------------------------------------------------------------- */
    @Test
    void containsTreeSetNullThrowsNullPointerException() {
        // TreeSet<Integer> throws NPE when null is passed to contains
        TreeSet<Integer> tree = new TreeSet<>(Arrays.asList(1, 2, 3));
        SealableSet<Integer> sealable = new SealableSet<>(tree, sealedSupplier);
        assertThrows(NullPointerException.class, () -> sealable.contains(null));
    }

    @Test
    void containsTreeSetWrongTypeThrowsClassCastException() {
        TreeSet<Integer> tree = new TreeSet<>(Arrays.asList(1, 2, 3));
        SealableSet<Integer> sealable = new SealableSet<>(tree, sealedSupplier);
        assertThrows(ClassCastException.class, () -> sealable.contains("string"));
    }

    @Test
    void containsCustomSetThrowsIllegalStateException() {
        // Custom Set whose contains always throws IllegalStateException
        Set<String> badSet = new AbstractSet<String>() {

            @Override
            public Iterator<String> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean contains(Object o) {
                throw new IllegalStateException("deliberate failure");
            }
        };
        SealableSet<String> sealable = new SealableSet<>(badSet, sealedSupplier);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sealable.contains("any"));
        assertEquals("deliberate failure", ex.getMessage());
    }

    @Test
    void containsWhenInternalDelegateIsNullThrowsNullPointerException() throws Exception {
        // Build a normal SealableSet then force its internal 'set' field to null via reflection
        SealableSet<Integer> sealable = new SealableSet<>(sealedSupplier);
        Field f = SealableSet.class.getDeclaredField("set");
        f.setAccessible(true);
        // simulate faulty construction
        f.set(sealable, null);
        assertThrows(NullPointerException.class, () -> sealable.contains("dummy"));
    }
}
