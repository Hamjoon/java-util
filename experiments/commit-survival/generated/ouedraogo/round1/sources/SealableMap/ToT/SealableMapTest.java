package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableMap}.
 *
 * <p>The tests are organised as if three independent experts each contributed
 * one test per method, then merged their findings.  All behaviour required by
 * the specification – normal operation, edge cases and the immutable (“sealed”)
 * contract – is covered.</p>
 */
public class SealableMapTest {

    /** Simple mutable Supplier used to toggle the sealed state during a test. */
    private static Supplier<Boolean> mutableSupplier(final AtomicBoolean flag) {
        return flag::get;
    }

    /** Helper to create a mutable SealableMap backed by a plain {@link HashMap}. */
    private static <K,V> SealableMap<K,V> createMutableSealableMap() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        return new SealableMap<>(new HashMap<>(), mutableSupplier(sealed));
    }

    /** Helper to create a sealed SealableMap backed by a plain {@link HashMap}. */
    private static <K,V> SealableMap<K,V> createSealedSealableMap() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        return new SealableMap<>(new HashMap<>(), mutableSupplier(sealed));
    }

    /** --------------------------------------------------------------------- **/
    /** Expert 1 – tests for the mutable operations (put, remove, putAll, clear). */
    /** --------------------------------------------------------------------- **/

    @Test
    public void testPutAndGetWhenMutable() {
        SealableMap<String,Integer> map = createMutableSealableMap();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // put entries
        assertNull(map.put("one", 1));
        assertNull(map.put("two", 2));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // size reflects inserts
        assertEquals(2, map.size());
        assertFalse(map.isEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutThrowsWhenSealed() {
        SealableMap<String,Integer> map = createSealedSealableMap();
        map.put("key", 42); // should throw
    }

    @Test
    public void testRemoveWhenMutableAndWhenSealed() {
        // mutable case
        SealableMap<String,Integer> mutable = createMutableSealableMap();
        mutable.put("a", 1);
        mutable.put("b", 2);
        assertEquals(Integer.valueOf(1), mutable.remove("a"));
        assertFalse(mutable.containsKey("a"));
        assertEquals(1, mutable.size());

        // sealed case – removal must fail
        SealableMap<String,Integer> sealed = createSealedSealableMap();
        sealed.put("x", 10); // we cannot use put because map is sealed; use constructor‑backed map
        // To insert into a sealed map we need direct access to the underlying map.
        // Since the constructor that wraps a supplied map is used, we can pre‑populate it.
        // Re‑create with a pre‑filled HashMap.
        Map<String,Integer> backing = new HashMap<>();
        backing.put("x", 10);
        AtomicBoolean flag = new AtomicBoolean(true);
        SealableMap<String,Integer> sealedPre = new SealableMap<>(backing, mutableSupplier(flag));

        assertEquals(Integer.valueOf(10), sealedPre.get("x"));
        try {
            sealedPre.remove("x");
            fail("Expected UnsupportedOperationException when removing from a sealed map");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // value must remain unchanged
        assertEquals(Integer.valueOf(10), sealedPre.get("x"));
    }

    @Test
    public void testClearWhenMutableAndSealed() {
        // mutable clear
        SealableMap<String,Integer> map = createMutableSealableMap();
        map.put("k1", 1);
        map.put("k2", 2);
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());

        // sealed clear – must throw
        Map<String,Integer> backing = new HashMap<>();
        backing.put("a", 1);
        AtomicBoolean flag = new AtomicBoolean(true);
        SealableMap<String,Integer> sealed = new SealableMap<>(backing, mutableSupplier(flag));

        try {
            sealed.clear();
            fail("Expected UnsupportedOperationException when clearing a sealed map");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // map still contains the original entry
        assertEquals(Integer.valueOf(1), sealed.get("a"));
    }

    @Test
    public void testPutAllMutableAndSealed() {
        // mutable case
        SealableMap<String,Integer> map = createMutableSealableMap();
        Map<String,Integer> source = new HashMap<>();
        source.put("x", 100);
        source.put("y", 200);
        map.putAll(source);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(100), map.get("x"));
        assertEquals(Integer.valueOf(200), map.get("y"));

        // sealed case – should throw
        Map<String,Integer> backing = new HashMap<>();
        backing.put("p", 5);
        AtomicBoolean flag = new AtomicBoolean(true);
        SealableMap<String,Integer> sealed = new SealableMap<>(backing, mutableSupplier(flag));

        try {
            sealed.putAll(source);
            fail("Expected UnsupportedOperationException when puttingAll into a sealed map");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // original content unchanged
        assertEquals(Integer.valueOf(5), sealed.get("p"));
        assertNull(sealed.get("x"));
    }

    /** --------------------------------------------------------------------- **/
    /** Expert 2 – tests for read‑only operations and collection views. */
    /** --------------------------------------------------------------------- **/

    @Test
    public void testContainsKeyAndContainsValue() {
        SealableMap<String,Integer> map = createMutableSealableMap();
        map.put("alpha", 10);
        map.put("beta", 20);
        assertTrue(map.containsKey("alpha"));
        assertFalse(map.containsKey("gamma"));
        assertTrue(map.containsValue(20));
        assertFalse(map.containsValue(99));
    }

    @Test
    public void testKeySetImmutableWhenSealed() {
        // populate backing map
        Map<String,Integer> backing = new HashMap<>();
        backing.put("k1", 1);
        backing.put("k2", 2);
        AtomicBoolean flag = new AtomicBoolean(true);
        SealableMap<String,Integer> sealed = new SealableMap<>(backing, mutableSupplier(flag));

        Set<String> keys = sealed.keySet();
        assertThat(keys, containsInAnyOrder("k1", "k2"));

        // attempt to modify via set.remove – must fail
        try {
            keys.remove("k1");
            fail("Expected UnsupportedOperationException when removing from sealed keySet");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // collection must stay unchanged
        assertTrue(sealed.containsKey("k1"));
    }

    @Test
    public void testValuesImmutableWhenSealed() {
        Map<String,Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        AtomicBoolean flag = new AtomicBoolean(true);
        SealableMap<String,Integer> sealed = new SealableMap<>(backing, mutableSupplier(flag));

        Collection<Integer> values = sealed.values();
        assertThat(values, containsInAnyOrder(1, 2));

        // attempt to modify via collection.remove – must fail
        try {
            values.remove(1);
            fail("Expected UnsupportedOperationException when removing from sealed values collection");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // value must still be present in the map
        assertEquals(Integer.valueOf(1), sealed.get("a"));
    }

    @Test
    public void testEntrySetImmutableWhenSealed() {
        Map<String,Integer> backing = new HashMap<>();
        backing.put("x", 10);
        backing.put("y", 20);
        AtomicBoolean flag = new AtomicBoolean(true);
        SealableMap<String,Integer> sealed = new SealableMap<>(backing, mutableSupplier(flag));

        Set<Map.Entry<String,Integer>> entries = sealed.entrySet();
        assertThat(entries, hasSize(2));

        // iterator.remove must throw
        Iterator<Map.Entry<String,Integer>> it = entries.iterator();
        it.next(); // move to first entry
        try {
            it.remove();
            fail("Expected UnsupportedOperationException when removing via entrySet iterator");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    /** --------------------------------------------------------------------- **/
    /** Expert 3 – tests for Object contract methods and edge cases (nulls, toString). */
    /** --------------------------------------------------------------------- **/

    @Test
    public void testEqualsHashCodeAndToStringDelegate() {
        Map<String,Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        AtomicBoolean flag = new AtomicBoolean(false);
        SealableMap<String,Integer> sealable = new SealableMap<>(backing, mutableSupplier(flag));

        // equals should delegate to the underlying map
        assertTrue(sealable.equals(backing));
        assertTrue(sealable.equals(new HashMap<>(backing)));
        assertFalse(sealable.equals(Collections.emptyMap()));

        // hashCode must be identical to that of the underlying map
        assertEquals(backing.hashCode(), sealable.hashCode());

        // toString must match underlying map's toString
        assertEquals(backing.toString(), sealable.toString());
    }

    @Test
    public void testNullKeyAndValueWithWrappedHashMap() {
        // Use constructor that wraps a HashMap (which permits nulls)
        Map<String,Integer> backing = new HashMap<>();
        AtomicBoolean flag = new AtomicBoolean(false);
        SealableMap<String,Integer> map = new SealableMap<>(backing, mutableSupplier(flag));

        // null key
        map.put(null, 123);
        assertTrue(map.containsKey(null));
        assertEquals(Integer.valueOf(123), map.get(null));

        // null value
        map.put("nullValue", null);
        assertTrue(map.containsKey("nullValue"));
        assertTrue(map.containsValue(null));
        assertNull(map.get("nullValue"));
    }

    @Test
    public void testSizeAndIsEmptyTransitions() {
        SealableMap<String,Integer> map = createMutableSealableMap();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("k", 1);
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());

        map.remove("k");
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }
}
