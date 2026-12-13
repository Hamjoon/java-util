package com.cedarsoftware.util;

import java.util.Set;
import java.util.Collection;
import java.util.Iterator;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Disabled;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
// class CompactCILinkedSet_getNewSet_Test {

    /**
     * Simple subclass that exposes the protected {@code getNewSet()} method.
     */
    static class ExposedCompactCILinkedSet<E> extends CompactCILinkedSet<E> {

        /**
         * Delegates to the protected method in the super‑class.
         */
        public Set<E> callGetNewSet() {
            return super.getNewSet();
        }
    }

    /**
     * Subclass that forces a negative {@code compactSize()} value.
     */
    static class NegativeSizeCompactCILinkedSet<E> extends ExposedCompactCILinkedSet<E> {

        @Override
        protected int compactSize() {
            return -5;
        }
    }

    /**
     * Subclass that forces {@code compactSize()} to overflow when +1 is applied.
     */
    static class OverflowSizeCompactCILinkedSet<E> extends ExposedCompactCILinkedSet<E> {

        @Override
        protected int compactSize() {
            return Integer.MAX_VALUE;
        }
    }

    /**
     * Subclass that forces a very large initial capacity (may trigger OOM).
     */
    static class HugeSizeCompactCILinkedSet<E> extends ExposedCompactCILinkedSet<E> {

        @Override
        protected int compactSize() {
            // Half of MAX_VALUE is still huge but avoids immediate overflow.
            return Integer.MAX_VALUE / 2;
        }
    }

    /**
     * The size at which the compact representation will be replaced by a normal
     * {@link Set} implementation.
     *
     * @return the compact size threshold
     */
    protected abstract int compactSize();

    /**
     * Creates a new empty {@link Set} that will be used once the compact
     * representation can no longer hold the elements.
     *
     * @return a fresh empty {@link Set}
     */
//     protected abstract Set<E> getNewSet();

    @Test
    void getNewSet_returnsCaseInsensitiveSetWithExpectedCapacity() {
        // Arrange – create a spy so we can stub the protected compactSize() method.
        ExposedCompactCILinkedSet<String> realInstance = new ExposedCompactCILinkedSet<>();
        ExposedCompactCILinkedSet<String> spyInstance = Mockito.spy(realInstance);
        // Stub compactSize() to a known value (e.g., 5). The method is protected,
        // but the test class is in the same package, so Mockito can stub it.
        doReturn(5).when(spyInstance).compactSize();
        // Act – invoke the method under test.
        Set<String> resultSet = spyInstance.callGetNewSet();
        // Assert – the returned set should be a CaseInsensitiveSet.
        assertTrue(resultSet instanceof CaseInsensitiveSet, "Result should be an instance of CaseInsensitiveSet");
        // The set must be initially empty.
        assertTrue(resultSet.isEmpty(), "Newly created set should be empty");
        // Verify case‑insensitive behaviour: adding \"test\" and \"TEST\" results in a single element.
        resultSet.add("test");
        resultSet.add("TEST");
        assertEquals(1, resultSet.size(), "CaseInsensitiveSet should treat \"test\" and \"TEST\" as the same element");
    }

    @Test
    void getNewSet_respectsDifferentCompactSizeValues() {
        // Arrange – test with a different compactSize value.
        ExposedCompactCILinkedSet<Integer> realInstance = new ExposedCompactCILinkedSet<>();
        ExposedCompactCILinkedSet<Integer> spyInstance = Mockito.spy(realInstance);
        // smallest possible size
        doReturn(0).when(spyInstance).compactSize();
        // Act
        Set<Integer> resultSet = spyInstance.callGetNewSet();
        // Assert – still a CaseInsensitiveSet and behaves correctly.
        assertTrue(resultSet instanceof CaseInsensitiveSet, "Result should be an CaseInsensitiveSet even when compactSize is 0");
        assertTrue(resultSet.isEmpty(), "Set should start empty");
        // Adding distinct integers should increase size normally.
        resultSet.add(1);
        resultSet.add(2);
        assertEquals(2, resultSet.size(), "Set should contain two distinct integers");
    }

    /**
     * EmptySetBehavior – case‑insensitivity when compactSize() == 0 **
     */
    @Test
    void emptySetBehavior_caseInsensitiveTreatment() {
        // compactSize() == 0
        ExposedCompactCILinkedSet<String> real = new ExposedCompactCILinkedSet<>();
        ExposedCompactCILinkedSet<String> spy = Mockito.spy(real);
        doReturn(0).when(spy).compactSize();
        Set<String> set = spy.callGetNewSet();
        assertNotNull(set, "Returned set must not be null");
        assertTrue(set instanceof CaseInsensitiveSet, "Returned set must be a CaseInsensitiveSet");
        set.add("Test");
        set.add("test");
        assertEquals(1, set.size(), "Adding \"Test\" and \"test\" should result in a single element");
    }

    @Test
    void emptySetBehavior_correctConcreteType() {
        ExposedCompactCILinkedSet<String> real = new ExposedCompactCILinkedSet<>();
        ExposedCompactCILinkedSet<String> spy = Mockito.spy(real);
        doReturn(0).when(spy).compactSize();
        Set<String> set = spy.callGetNewSet();
        assertTrue(set instanceof CaseInsensitiveSet, "The concrete type returned by getNewSet() must be CaseInsensitiveSet");
    }

    /**
     * NewSetCapacity – ensure capacity can hold compactSize()+1 elements **
     */
    @Test
    void newSetCapacity_accommodatesElementsBeyondCompactSize() {
        // Simulate a parent that already holds 5 elements => compactSize() == 5
        ExposedCompactCILinkedSet<String> real = new ExposedCompactCILinkedSet<>();
        ExposedCompactCILinkedSet<String> spy = Mockito.spy(real);
        doReturn(5).when(spy).compactSize();
        Set<String> set = spy.callGetNewSet();
        // Add six distinct strings; they should all be stored.
        String[] elems = { "a", "b", "c", "d", "e", "f" };
        for (String e : elems) {
            set.add(e);
        }
        assertEquals(6, set.size(), "Set should hold six distinct elements, confirming the initial capacity is sufficient");
    }

    /**
     * NewSetIndependence – each call returns a fresh instance **
     */
    @Test
    void newSetIndependence_returnsDistinctInstances() {
        ExposedCompactCILinkedSet<String> real = new ExposedCompactCILinkedSet<>();
        ExposedCompactCILinkedSet<String> spy = Mockito.spy(real);
        doReturn(0).when(spy).compactSize();
        Set<String> first = spy.callGetNewSet();
        Set<String> second = spy.callGetNewSet();
        assertNotSame(first, second, "Two successive calls to getNewSet() must return different objects");
    }

    /**
     * NullElementHandling – null is not allowed **
     */
    @Test
    void nullElementHandling_throwsNullPointerException() {
        ExposedCompactCILinkedSet<String> real = new ExposedCompactCILinkedSet<>();
        ExposedCompactCILinkedSet<String> spy = Mockito.spy(real);
        doReturn(0).when(spy).compactSize();
        Set<String> set = spy.callGetNewSet();
        assertThrows(NullPointerException.class, () -> set.add(null), "Adding null to a CaseInsensitiveSet must throw NullPointerException");
    }

    /**
     * DuplicateCaseInsensitiveWithPrepopulatedSet – case‑insensitivity holds even if parent set has data **
     */
    @Test
    void duplicateCaseInsensitiveWithPrepopulatedSet_isHandledCorrectly() {
        // Even though the parent CompactCILinkedSet may already contain elements,
        // the newly created set must still be case‑insensitive.
        ExposedCompactCILinkedSet<String> real = new ExposedCompactCILinkedSet<>();
        ExposedCompactCILinkedSet<String> spy = Mockito.spy(real);
        // arbitrary non‑zero size
        doReturn(3).when(spy).compactSize();
        Set<String> set = spy.callGetNewSet();
        set.add("Alpha");
        set.add("alpha");
        assertEquals(1, set.size(), "Adding \"Alpha\" then \"alpha\" should not increase size (case‑insensitive)");
    }

    /**
     * MutabilityAndRemoval – the set must support removal **
     */
    @Test
    void mutabilityAndRemoval_allowsAddAndRemove() {
        ExposedCompactCILinkedSet<String> real = new ExposedCompactCILinkedSet<>();
        ExposedCompactCILinkedSet<String> spy = Mockito.spy(real);
        doReturn(0).when(spy).compactSize();
        Set<String> set = spy.callGetNewSet();
        set.add("RemoveMe");
        assertTrue(set.contains("RemoveMe"), "Element should be present after addition");
        boolean removed = set.remove("RemoveMe");
        assertTrue(removed, "remove() should return true for an existing element");
        assertEquals(0, set.size(), "Set size should be 0 after removal");
    }

    /**
     * NegativeCompactSizeException – compactSize() returns a negative value **
     */
    @Test
    void negativeCompactSizeException_isThrownForInvalidCapacity() {
        NegativeSizeCompactCILinkedSet<String> instance = new NegativeSizeCompactCILinkedSet<>();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, instance::callGetNewSet, "Negative compactSize() should cause IllegalArgumentException");
        assertNotNull(ex.getMessage());
    }

    /**
     * OverflowCompactSizeException – compactSize() == Integer.MAX_VALUE **
     */
    @Test
    void overflowCompactSizeException_isThrownWhenCapacityOverflows() {
        OverflowSizeCompactCILinkedSet<String> instance = new OverflowSizeCompactCILinkedSet<>();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, instance::callGetNewSet, "Overflowing capacity (MAX_VALUE + 1) should cause IllegalArgumentException");
        assertNotNull(ex.getMessage());
    }

    /**
     * ExcessiveCapacityOutOfMemory – extremely large capacity leads to OOM or similar error **
     */
    @Test
    @Disabled("Disabled by default because it may cause OOM on limited CI resources")
    void excessiveCapacityOutOfMemory_triggersError() {
        // This test is intentionally disabled; uncomment only on a machine where you
        // can afford the memory consumption.
        HugeSizeCompactCILinkedSet<String> instance = new HugeSizeCompactCILinkedSet<>();
        // Expect either an OutOfMemoryError or any RuntimeException caused by the
        // massive allocation attempt.
        assertThrows(Throwable.class, instance::callGetNewSet, "Creating a set with an excessively large initial capacity should fail");
    }

//     @Override
//     public abstract int size();

//     @Override
//     public abstract boolean isEmpty();

//     @Override
//     public abstract boolean contains(Object o);

//     @Override
//     public abstract Iterator<E> iterator();

//     @Override
//     public abstract Object[] toArray();

//     @Override
//     public abstract <T> T[] toArray(T[] a);

//     @Override
//     public abstract boolean add(E e);

//     @Override
//     public abstract boolean remove(Object o);

//     @Override
//     public abstract boolean containsAll(Collection<?> c);

//     @Override
//     public abstract boolean addAll(Collection<? extends E> c);

//     @Override
//     public abstract boolean retainAll(Collection<?> c);

//     @Override
//     public abstract boolean removeAll(Collection<?> c);

//     @Override
//     public abstract void clear();
}