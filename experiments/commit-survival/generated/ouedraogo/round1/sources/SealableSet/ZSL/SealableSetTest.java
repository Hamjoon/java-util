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
 * The tests cover:
 * <ul>
 *   <li>Immutable operations (size, contains, toArray, equals, hashCode, toString, etc.)</li>
 *   <li>Mutable operations when the set is unsealed</li>
 *   <li>Correct throwing of {@link UnsupportedOperationException} when sealed</li>
 *   <li>Iterator behaviour – {@code remove()} and {@code next()} handling of {@link SealAwareEntry}</li>
 *   <li>SealAwareEntry#setValue() respecting the sealed state</li>
 * </ul>
 */
public class SealableSetTest {

    /** Helper that creates a Supplier<Boolean> backed by an {@link AtomicBoolean}. */
    private Supplier<Boolean> sealedSupplier(AtomicBoolean flag) {
        return flag::get;
    }

    @Test
    public void testImmutableOperations() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableSet<String> set = new SealableSet<>(sealedSupplier(sealed));

        // initially empty
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // add some elements (set is unsealed)
        set.add("one");
        set.add("two");
        set.add("three");

        // immutable queries
        assertFalse(set.isEmpty());
        assertEquals(3, set.size());
        assertTrue(set.contains("two"));
        assertFalse(set.contains("four"));

        Collection<String> other = Arrays.asList("one", "two");
        assertTrue(set.containsAll(other));

        // toArray()
        Object[] array = set.toArray();
        assertThat(Arrays.asList(array), containsInAnyOrder("one", "two", "three"));

        // toArray(T[])
        String[] typed = set.toArray(new String[0]);
        assertThat(Arrays.asList(typed), containsInAnyOrder("one", "two", "three"));

        // equals / hashCode / toString
        Set<String> plain = new HashSet<>(Arrays.asList("one", "two", "three"));
        assertEquals(plain, set);
        assertEquals(plain.hashCode(), set.hashCode());
        assertEquals(plain.toString(), set.toString());
    }

    @Test
    public void testMutableOperationsWhenUnsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableSet<Integer> set = new SealableSet<>(sealedSupplier(sealed));

        // add()
        assertTrue(set.add(10));
        assertTrue(set.add(20));
        assertFalse(set.add(10)); // duplicate, returns false

        // addAll()
        List<Integer> more = Arrays.asList(30, 40);
        assertTrue(set.addAll(more));
        assertFalse(set.addAll(Arrays.asList(10, 20))); // nothing new

        // remove()
        assertTrue(set.remove(20));
        assertFalse(set.remove(99));

        // removeAll()
        assertTrue(set.removeAll(Arrays.asList(10, 30)));
        assertFalse(set.removeAll(Arrays.asList(999)));

        // retainAll()
        set.addAll(Arrays.asList(1, 2, 3, 4));
        assertTrue(set.retainAll(Arrays.asList(1, 2)));
        assertThat(set, containsInAnyOrder(1, 2));

        // clear()
        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testMutableOperationsThrowWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true); // start sealed
        SealableSet<String> set = new SealableSet<>(sealedSupplier(sealed));

        // Populate via a wrapped mutable set (use the constructor that takes a Set)
        Set<String> backing = new HashSet<>(Arrays.asList("a", "b"));
        set = new SealableSet<>(backing, sealedSupplier(sealed));

        // All mutating methods must throw UnsupportedOperationException
        String[] methods = {"add", "remove", "addAll", "removeAll", "retainAll", "clear"};
        for (String m : methods) {
            try {
                switch (m) {
                    case "add": set.add("c"); break;
                    case "remove": set.remove("a"); break;
                    case "addAll": set.addAll(Arrays.asList("x")); break;
                    case "removeAll": set.removeAll(Arrays.asList("b")); break;
                    case "retainAll": set.retainAll(Arrays.asList("a")); break;
                    case "clear": set.clear(); break;
                }
                fail("Expected UnsupportedOperationException from " + m + " when sealed");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }
    }

    @Test
    public void testIteratorRemoveRespectsSeal() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        Set<String> backing = new HashSet<>(Arrays.asList("alpha", "beta", "gamma"));
        SealableSet<String> set = new SealableSet<>(backing, sealedSupplier(sealed));

        // Unsealed – iterator.remove() works
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next();
        it.remove(); // should remove the element we just visited
        assertFalse(set.contains(first));
        assertEquals(2, set.size());

        // Seal the set and attempt iterator.remove()
        sealed.set(true);
        it = set.iterator();
        assertTrue(it.hasNext());
        it.next(); // just advance
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from iterator.remove() when sealed");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testSealAwareEntryBehavior() {
        AtomicBoolean sealed = new AtomicBoolean(false);

        // Create a Set of Map.Entry objects
        Set<Map.Entry<String, Integer>> entrySet = new HashSet<>();
        Map.Entry<String, Integer> entry1 = new AbstractMap.SimpleEntry<>("key1", 100);
        Map.Entry<String, Integer> entry2 = new AbstractMap.SimpleEntry<>("key2", 200);
        entrySet.add(entry1);
        entrySet.add(entry2);

        // Wrap it with SealableSet
        SealableSet<Map.Entry<String, Integer>> set = new SealableSet<>(entrySet, sealedSupplier(sealed));

        // Iterate – each element should be a SealAwareEntry
        Iterator<Map.Entry<String, Integer>> it = set.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            assertTrue(e instanceof SealableSet.SealAwareEntry);
            // Verify delegation of getters
            if (e.getKey().equals("key1")) {
                assertEquals(Integer.valueOf(100), e.getValue());

                // Unsealed – setValue should succeed
                Integer old = e.setValue(150);
                assertEquals(Integer.valueOf(100), old);
                assertEquals(Integer.valueOf(150), e.getValue());

                // Underlying entry must reflect the change
                assertEquals(Integer.valueOf(150), entry1.getValue());
            }
        }

        // Seal the set and verify setValue throws
        sealed.set(true);
        it = set.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            try {
                e.setValue(999);
                fail("Expected UnsupportedOperationException from SealAwareEntry#setValue when sealed");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }
    }

    @Test
    public void testIteratorNextWhenElementsAreNotMapEntries() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableSet<String> set = new SealableSet<>(sealedSupplier(sealed));
        set.addAll(Arrays.asList("x", "y", "z"));

        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String val = it.next();
            // Since the elements are plain Strings, they must be returned as‑is (no wrapping)
            assertFalse(val instanceof SealableSet.SealAwareEntry);
        }
    }
}
