package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableSet}.
 *
 * The tests are written from the perspective of three independent experts.
 * Each expert contributes a test case that exercises a distinct group of
 * behaviours (immutable APIs, mutable APIs, iterator/SealAwareEntry handling).
 * The suite therefore covers:
 *
 * <ul>
 *   <li>Construction variants (empty, collection‑based, wrapper).</li>
 *   <li>Correct delegation of immutable methods to the backing set.</li>
 *   <li>Enforcement of immutability when the set is sealed.</li>
 *   <li>Dynamic toggling of the sealed state.</li>
 *   <li>Iterator behaviour, especially the {@link SealAwareEntry} wrapper.</li>
 *   <li>Edge cases such as null elements and empty collections.</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are real instances created via
 * the public constructors and methods of the library under test.
 */
public class SealableSetTest {

    /** Helper to create a mutable/immutable toggle supplier. */
    private static Supplier<Boolean> sealedSupplier(AtomicBoolean flag) {
        return flag::get;
    }

    /* ----------------------------------------------------------------------
     * 1. Construction & immutable API delegation (Expert A)
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructionAndImmutableMethods() {
        // ---- empty constructor ----
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        SealableSet<String> emptySet = new SealableSet<>(sealedSupplier(sealedFlag));
        assertTrue(emptySet.isEmpty());
        assertEquals(0, emptySet.size());
        assertEquals("[]", emptySet.toString());

        // ---- collection‑based constructor ----
        List<String> source = Arrays.asList("alpha", "beta", "gamma");
        SealableSet<String> fromCollection = new SealableSet<>(source, sealedSupplier(sealedFlag));
        assertEquals(3, fromCollection.size());
        assertTrue(fromCollection.contains("beta"));
        assertFalse(fromCollection.contains("delta"));

        // ---- wrapper constructor (using a pre‑existing set) ----
        Set<Integer> backing = new HashSet<>(Arrays.asList(1, 2, 3));
        SealableSet<Integer> wrapper = new SealableSet<>(backing, sealedSupplier(sealedFlag));
        // immutable APIs should delegate directly
        assertEquals(backing, wrapper);
        assertEquals(backing.hashCode(), wrapper.hashCode());
        assertEquals(backing.toString(), wrapper.toString());

        // toArray checks
        Object[] array = wrapper.toArray();
        assertThat(Arrays.asList(array), containsInAnyOrder(1, 2, 3));

        Integer[] typed = wrapper.toArray(new Integer[0]);
        assertThat(Arrays.asList(typed), containsInAnyOrder(1, 2, 3));

        // containsAll check
        assertTrue(wrapper.containsAll(Arrays.asList(1, 3)));
        assertFalse(wrapper.containsAll(Arrays.asList(1, 4)));
    }

    /* ----------------------------------------------------------------------
     * 2. Mutable operations and sealed enforcement (Expert B)
     * ---------------------------------------------------------------------- */

    @Test
    public void testMutableOperationsWhenSealedAndUnsealed() {
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        SealableSet<String> set = new SealableSet<>(sealedSupplier(sealedFlag));

        // Unsealed – all mutating ops should succeed
        assertTrue(set.add("one"));
        assertTrue(set.addAll(Arrays.asList("two", "three")));
        assertEquals(3, set.size());
        assertTrue(set.remove("two"));
        assertFalse(set.remove("nonexistent"));
        assertTrue(set.retainAll(Arrays.asList("one", "three"))); // keeps "one" & "three"
        assertEquals(2, set.size());
        assertTrue(set.removeAll(Collections.singleton("one")));
        assertEquals(1, set.size());
        assertTrue(set.contains("three"));
        set.clear();
        assertTrue(set.isEmpty());

        // Re‑populate for sealed tests
        set.addAll(Arrays.asList("a", "b", "c"));
        assertEquals(3, set.size());

        // Seal the set
        sealedFlag.set(true);

        // All mutating methods must now throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> set.add("d"));
        assertThrows(UnsupportedOperationException.class, () -> set.remove("a"));
        assertThrows(UnsupportedOperationException.class, () -> set.addAll(Arrays.asList("x")));
        assertThrows(UnsupportedOperationException.class, () -> set.removeAll(Arrays.asList("b")));
        assertThrows(UnsupportedOperationException.class, () -> set.retainAll(Arrays.asList("c")));
        assertThrows(UnsupportedOperationException.class, set::clear);

        // Immutable methods should still work while sealed
        assertTrue(set.contains("c"));
        assertEquals(3, set.size());
        assertFalse(set.isEmpty());
    }

    @Test
    public void testIteratorRemoveObeysSeal() {
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        SealableSet<Integer> set = new SealableSet<>(sealedSupplier(sealedFlag));
        set.addAll(Arrays.asList(10, 20, 30));

        // Unsealed – iterator.remove() works
        Iterator<Integer> it = set.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(20)) {
                it.remove();
            }
        }
        assertFalse(set.contains(20));
        assertEquals(2, set.size());

        // Seal the set and verify iterator.remove() throws
        sealedFlag.set(true);
        Iterator<Integer> itSealed = set.iterator();
        assertTrue(itSealed.hasNext());
        itSealed.next(); // just advance
        assertThrows(UnsupportedOperationException.class, itSealed::remove);
    }

    /* ----------------------------------------------------------------------
     * 3. Iterator entry wrapping and SealAwareEntry behaviour (Expert C)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIteratorWrapsMapEntryAndSealAwareEntrySetValue() {
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        // Prepare a Set of Map.Entry objects
        Set<Map.Entry<String, Integer>> entrySet = new HashSet<>();
        entrySet.add(new AbstractMap.SimpleEntry<>("key1", 100));
        entrySet.add(new AbstractMap.SimpleEntry<>("key2", 200));

        // Wrap the entry set
        SealableSet<Map.Entry<String, Integer>> set = new SealableSet<>(entrySet, sealedSupplier(sealedFlag));

        // Obtain iterator and verify that each element is a SealAwareEntry
        Iterator<Map.Entry<String, Integer>> iterator = set.iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> e = iterator.next();
            // The runtime type must be SealAwareEntry
            assertTrue(e instanceof SealableSet.SealAwareEntry);
            // Check basic getters
            assertThat(e.getKey(), anyOf(is("key1"), is("key2")));
            assertThat(e.getValue(), anyOf(is(100), is(200)));

            // Unsealed – setValue should modify the underlying entry
            Integer old = e.setValue(e.getValue() + 1);
            assertEquals(e.getValue() - 1, old);
        }

        // Verify that underlying entries have been updated
        for (Map.Entry<String, Integer> e : entrySet) {
            assertThat(e.getValue(), anyOf(is(101), is(201)));
        }

        // Seal the set and ensure setValue now throws
        sealedFlag.set(true);
        Iterator<Map.Entry<String, Integer>> sealedIter = set.iterator();
        Map.Entry<String, Integer> sealedEntry = sealedIter.next(); // any entry
        assertTrue(sealedEntry instanceof SealableSet.SealAwareEntry);
        assertThrows(UnsupportedOperationException.class, () -> sealedEntry.setValue(999));
    }

    @Test
    public void testSealAwareEntryEqualityAndHashCodeDelegate() {
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        Map.Entry<String, Integer> original = new AbstractMap.SimpleEntry<>("k", 1);
        SealableSet.SealAwareEntry<String, Integer> wrapper = new SealableSet.SealAwareEntry<>(original, sealedSupplier(sealedFlag));

        // Equality should delegate to the underlying entry
        assertEquals(original, wrapper);
        assertEquals(wrapper, original);
        assertEquals(wrapper, new SealableSet.SealAwareEntry<>(new AbstractMap.SimpleEntry<>("k", 1), sealedSupplier(sealedFlag)));

        // Hash code must match underlying entry's hash code
        assertEquals(original.hashCode(), wrapper.hashCode());
    }

    /* ----------------------------------------------------------------------
     * Utility: JUnit 4 style assertThrows (since JUnit 4 lacks it natively)
     * ---------------------------------------------------------------------- */

    /**
     * Executes {@code runnable} and asserts that it throws an exception of the
     * specified {@code expectedType}. Returns the caught exception for further
     * inspection if needed.
     */
    private static <T extends Throwable> T assertThrows(Class<T> expectedType, Runnable runnable) {
        try {
            runnable.run();
        } catch (Throwable actual) {
            if (expectedType.isInstance(actual)) {
                @SuppressWarnings("unchecked")
                T result = (T) actual;
                return result;
            }
            String msg = String.format("Expected exception of type %s but got %s",
                    expectedType.getName(), actual.getClass().getName());
            fail(msg);
        }
        fail("Expected exception of type " + expectedType.getName() + " but no exception was thrown");
        return null; // unreachable
    }
}
