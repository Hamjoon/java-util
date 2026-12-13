package com.cedarsoftware.util;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import java.util.Collections;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import java.util.Iterator;
import java.util.HashSet;
import java.util.AbstractMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableSet_iterator_Test {

    /**
     * The set under test.
     */
    private SealableSet<Object> set;

    /**
     * Controls the sealed state for the supplier.
     */
    private volatile boolean sealed = false;

    /**
     * Supplier used by {@link SealableSet} to query the sealed state.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealed;

    /**
     * A Map.Entry used to verify that the iterator wraps entries in {@link SealAwareEntry}.
     */
    private Map.Entry<String, Integer> mapEntry;

//     private final K key;

//     private final V value;

    @BeforeEach
    void setupBeforeEach() {
        // Reset sealed flag before each test.
        sealed = false;
        // Create a simple entry that will be stored in the set.
        mapEntry = new AbstractMap.SimpleEntry<>("key", 42);
        // Initialise the SealableSet with the supplier and populate it.
        set = new SealableSet<>(sealedSupplier);
        // ordinary element
        set.add(1);
        // element that is a Map.Entry
        set.add(mapEntry);
        // null element – should be passed through unchanged
        set.add(null);
    }

    /**
     * Uses reflection to replace the private {@code set} field of a {@link SealableSet}
     * with a custom backing set. This is required for tests that need to provide
     * an unmodifiable or otherwise special backing collection.
     *
     * @param sealable the instance whose backing set should be replaced
     * @param newSet   the new backing set
     * @throws Exception if reflection fails
     */
    private static void setPrivateBackingSet(SealableSet<?> sealable, Set<?> newSet) throws Exception {
        Field field = SealableSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(sealable, newSet);
    }

    @Test
    void iteratorShouldIterateAllElementsInAnyOrder() {
        Iterator<Object> it = set.iterator();
        // Collect the three expected values; order is not guaranteed.
        boolean seenInt = false;
        boolean seenEntry = false;
        boolean seenNull = false;
        while (it.hasNext()) {
            Object o = it.next();
            if (o instanceof Integer) {
                assertEquals(1, o);
                seenInt = true;
            } else if (o == null) {
                seenNull = true;
            } else {
                // Must be the wrapped entry.
                assertTrue(o instanceof SealableSet.SealAwareEntry, "Expected a SealAwareEntry wrapper");
                @SuppressWarnings("unchecked")
                SealableSet.SealAwareEntry<String, Integer> sae = (SealableSet.SealAwareEntry<String, Integer>) o;
                assertEquals(mapEntry.getKey(), sae.getKey());
                assertEquals(mapEntry.getValue(), sae.getValue());
                seenEntry = true;
            }
        }
        assertTrue(seenInt, "Iterator did not return the integer element");
        assertTrue(seenEntry, "Iterator did not return the wrapped Map.Entry element");
        assertTrue(seenNull, "Iterator did not return the null element");
    }

    @Test
    void iteratorNextShouldThrowWhenNoElementsRemain() {
        Iterator<Object> it = set.iterator();
        // Exhaust the iterator.
        while (it.hasNext()) {
            it.next();
        }
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iteratorRemoveShouldRespectSealedState_WhenSealed() {
        Iterator<Object> it = set.iterator();
        // Move to the first element (any element is fine for this test).
        it.next();
        // Seal the set and attempt removal.
        sealed = true;
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void iteratorRemoveShouldWorkWhenUnsealed() {
        Iterator<Object> it = set.iterator();
        // Find the Map.Entry element so we can verify its removal later.
        Object found = null;
        while (it.hasNext()) {
            Object o = it.next();
            if (o instanceof SealableSet.SealAwareEntry) {
                found = o;
                break;
            }
        }
        assertNotNull(found, "Did not encounter the wrapped entry during iteration");
        // Remove the element via the iterator.
        it.remove();
        // The underlying set should no longer contain the original map entry.
        assertFalse(set.contains(mapEntry), "Underlying set still contains the entry after iterator.remove()");
        // The size should have decreased by one.
        assertEquals(2, set.size());
    }

    @Test
    void iteratorShouldWrapOnlyMap_EntryInstances() {
        Iterator<Object> it = set.iterator();
        while (it.hasNext()) {
            Object o = it.next();
            if (o instanceof SealableSet.SealAwareEntry) {
                // Verify that the wrapped object is indeed a Map.Entry.
                SealableSet.SealAwareEntry<?, ?> sae = (SealableSet.SealAwareEntry<?, ?>) o;
                assertTrue(sae.getKey() instanceof String);
                assertTrue(sae.getValue() instanceof Integer);
            } else {
                // Non‑entry elements must be returned unchanged (including null).
                if (o != null) {
                    assertTrue(o instanceof Integer, "Unexpected element type: " + o.getClass());
                }
            }
        }
    }

    /**
     * iterator.next() – non‑Map.Entry element.
     * Verify that a plain object is returned unchanged and not wrapped.
     */
    @Test
    void iteratorNextReturnsPlainObjectUnwrapped() {
        // Build a SealableSet that only contains a String.
        SealableSet<Object> plainSet = new SealableSet<>(sealedSupplier);
        plainSet.add("alpha");
        Iterator<Object> it = plainSet.iterator();
        assertTrue(it.hasNext());
        Object next = it.next();
        assertEquals("alpha", next);
        assertFalse(next instanceof SealableSet.SealAwareEntry, "Plain object should not be wrapped");
    }

    /**
     * iterator.next() – Map.Entry element.
     * Verify that the entry is wrapped in a {@link SealAwareEntry}.
     */
    @Test
    void iteratorNextWrapsMapEntry() {
        Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<>("k", "v");
        SealableSet<Object> entrySet = new SealableSet<>(sealedSupplier);
        entrySet.add(entry);
        Iterator<Object> it = entrySet.iterator();
        assertTrue(it.hasNext());
        Object next = it.next();
        assertTrue(next instanceof SealableSet.SealAwareEntry, "Map.Entry should be wrapped");
        @SuppressWarnings("unchecked")
        SealableSet.SealAwareEntry<String, String> sae = (SealableSet.SealAwareEntry<String, String>) next;
        assertEquals(entry.getKey(), sae.getKey());
        assertEquals(entry.getValue(), sae.getValue());
    }

    /**
     * iterator.hasNext() – normal usage.
     * true before consumption, false after all elements are consumed.
     */
    @Test
    void iteratorHasNextBehaviorWithTwoElements() {
        SealableSet<Object> twoSet = new SealableSet<>(sealedSupplier);
        twoSet.add("first");
        twoSet.add("second");
        Iterator<Object> it = twoSet.iterator();
        assertTrue(it.hasNext(), "hasNext should be true before any next() calls");
        // consume first
        it.next();
        assertTrue(it.hasNext(), "hasNext should still be true after one element");
        // consume second
        it.next();
        assertFalse(it.hasNext(), "hasNext should be false after all elements are consumed");
    }

    /**
     * iterator.remove() – not sealed.
     * Element should be removed from the backing set.
     */
    @Test
    void iteratorRemoveRemovesElementWhenUnsealed() {
        SealableSet<Object> removable = new SealableSet<>(sealedSupplier);
        removable.add("x");
        Iterator<Object> it = removable.iterator();
        assertTrue(it.hasNext());
        Object val = it.next();
        assertEquals("x", val);
        // remove should succeed
        assertDoesNotThrow(it::remove);
        assertFalse(removable.contains("x"));
        assertEquals(0, removable.size());
    }

    /**
     * iterator.remove() – sealed.
     * The underlying {@code throwIfSealed()} should cause an exception.
     */
    @Test
    void iteratorRemoveFailsWhenSealed() {
        SealableSet<Object> sealedSet = new SealableSet<>(sealedSupplier);
        sealedSet.add("y");
        Iterator<Object> it = sealedSet.iterator();
        // position iterator
        it.next();
        // now the set reports sealed
        sealed = true;
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() must fail when the set is sealed");
    }

    /**
     * iterator.hasNext() – empty set.
     */
    @Test
    void iteratorHasNextReturnsFalseOnEmptySet() {
        SealableSet<Object> empty = new SealableSet<>(sealedSupplier);
        Iterator<Object> it = empty.iterator();
        assertFalse(it.hasNext(), "hasNext must be false for an empty set");
    }

    /**
     * iterator.next() – empty set (NoSuchElementException).
     */
    @Test
    void iteratorNextThrowsNoSuchElementExceptionOnEmptySet() {
        SealableSet<Object> empty = new SealableSet<>(sealedSupplier);
        Iterator<Object> it = empty.iterator();
        assertThrows(NoSuchElementException.class, it::next);
    }

    /**
     * iterator.remove() – not sealed, remove before next (IllegalStateException).
     */
    @Test
    void iteratorRemoveBeforeNextThrowsIllegalStateException() {
        SealableSet<Object> s = new SealableSet<>(sealedSupplier);
        s.add("z");
        Iterator<Object> it = s.iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    /**
     * iterator.remove() – not sealed, double remove (IllegalStateException).
     */
    @Test
    void iteratorDoubleRemoveThrowsIllegalStateException() {
        SealableSet<Object> s = new SealableSet<>(sealedSupplier);
        s.add("a");
        s.add("b");
        Iterator<Object> it = s.iterator();
        // point to first element
        it.next();
        // first removal succeeds
        it.remove();
        // second remove without intervening next()
        assertThrows(IllegalStateException.class, it::remove, "Second consecutive remove() must throw IllegalStateException");
    }

    /**
     * iterator.remove() – unmodifiable backing set (UnsupportedOperationException).
     * We replace the internal backing set via reflection.
     */
    @Test
    void iteratorRemovePropagatesUnsupportedOperationExceptionFromBackingSet() throws Exception {
        // Create a normal mutable set, then wrap it with Collections.unmodifiableSet.
        Set<Object> unmodifiable = Collections.unmodifiableSet(new HashSet<>(Collections.singleton("a")));
        SealableSet<Object> s = new SealableSet<>(sealedSupplier);
        // Inject the unmodifiable set into the private field.
        setPrivateBackingSet(s, unmodifiable);
        Iterator<Object> it = s.iterator();
        // advance to the only element
        it.next();
        // The underlying iterator will throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    /**
     * iterator.remove() – sealedSupplier throws RuntimeException.
     */
    @Test
    void iteratorRemovePropagatesRuntimeExceptionFromSealedSupplier() {
        // Supplier that throws a RuntimeException on every call.
        Supplier<Boolean> explodingSupplier = () -> {
            throw new RuntimeException("supplier failure");
        };
        SealableSet<Object> s = new SealableSet<>(explodingSupplier);
        s.add("b");
        Iterator<Object> it = s.iterator();
        // position iterator
        it.next();
        RuntimeException ex = assertThrows(RuntimeException.class, it::remove);
        assertEquals("supplier failure", ex.getMessage());
    }

//     @Override
//     public K getKey() {
//         return key;
//     }

//     @Override
//     public V getValue() {
//         return value;
//     }

    /**
     * This entry is immutable – attempting to change the value will result in
     * an {@link UnsupportedOperationException}.
     *
     * @param value the new value (ignored)
     * @return never returns normally
     * @throws UnsupportedOperationException always
     */
//     @Override
//     public V setValue(V value) {
//         throw new UnsupportedOperationException("SealAwareEntry is immutable");
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map.Entry))
            return false;
        Map.Entry<?, ?> that = (Map.Entry<?, ?>) o;
        return Objects.equals(key, that.getKey()) && Objects.equals(value, that.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(key) ^ Objects.hashCode(value);
    }

    @Override
    public String toString() {
        return key + "=" + value;
    }
}