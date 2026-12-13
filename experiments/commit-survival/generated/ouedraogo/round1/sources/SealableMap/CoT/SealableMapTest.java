package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableMap}.
 *
 * The tests are organised as follows:
 * <ul>
 *   <li>Listing of all public methods (including inherited Map methods).</li>
 *   <li>Basic functional tests for each method when the map is mutable.</li>
 *   <li>Edge‑case / exception tests that verify the sealing behaviour.</li>
 *   <li>Additional sanity checks for {@code equals}, {@code hashCode} and {@code toString}.</li>
 * </ul>
 *
 * The suite uses a mutable {@link AtomicBoolean} as the backing {@link Supplier}
 * so that the sealed state can be toggled during a test.
 */
public class SealableMapTest {

    /* ----------------------------------------------------------------------
     * Helper – a mutable Supplier<Boolean> that can be switched between
     * sealed (true) and mutable (false) at runtime.
     * ---------------------------------------------------------------------- */
    private static class ToggleSupplier implements Supplier<Boolean> {
        private final AtomicBoolean flag = new AtomicBoolean(false);
        public void setSealed(boolean sealed) { flag.set(sealed); }
        @Override public Boolean get() { return flag.get(); }
    }

    /* ----------------------------------------------------------------------
     * 1. List of public methods (including signatures) extracted from SealableMap
     * ---------------------------------------------------------------------- */
    // Constructors
    //   SealableMap(Supplier<Boolean> sealedSupplier)
    //   SealableMap(Map<K,V> map, Supplier<Boolean> sealedSupplier)

    // Immutable / read‑only view methods
    //   boolean equals(Object obj)
    //   int hashCode()
    //   String toString()
    //   int size()
    //   boolean isEmpty()
    //   boolean containsKey(Object key)
    //   boolean containsValue(Object value)
    //   V get(Object key)
    //   Set<K> keySet()
    //   Collection<V> values()
    //   Set<Map.Entry<K,V>> entrySet()

    // Mutable methods (throw if sealed)
    //   V put(K key, V value)
    //   V remove(Object key)
    //   void putAll(Map<? extends K, ? extends V> m)
    //   void clear()

    /* ----------------------------------------------------------------------
     * 2. Basic functional tests (map is mutable)
     * ---------------------------------------------------------------------- */

    @Test
    public void testPutAndGet() {
        ToggleSupplier supplier = new ToggleSupplier(); // mutable
        SealableMap<String, Integer> map = new SealableMap<>(supplier);

        assertNull(map.put("a", 1));
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(1, map.size());

        // replace existing key
        assertEquals(Integer.valueOf(1), map.put("a", 2));
        assertEquals(Integer.valueOf(2), map.get("a"));
    }

    @Test
    public void testRemove() {
        ToggleSupplier supplier = new ToggleSupplier();
        SealableMap<String, String> map = new SealableMap<>(supplier);
        map.put("k", "v");

        assertEquals("v", map.remove("k"));
        assertNull(map.get("k"));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testPutAllAndClear() {
        ToggleSupplier supplier = new ToggleSupplier();
        SealableMap<Integer, String> map = new SealableMap<>(supplier);

        Map<Integer, String> other = new HashMap<>();
        other.put(1, "one");
        other.put(2, "two");

        map.putAll(other);
        assertEquals(2, map.size());
        assertTrue(map.containsKey(1));
        assertTrue(map.containsValue("two"));

        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testContainsAndSize() {
        ToggleSupplier supplier = new ToggleSupplier();
        SealableMap<String, String> map = new SealableMap<>(supplier);

        assertTrue(map.isEmpty());
        map.put("x", "y");
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());

        assertTrue(map.containsKey("x"));
        assertTrue(map.containsValue("y"));
        assertFalse(map.containsKey("z"));
    }

    @Test
    public void testKeySetValuesEntrySetReflectChanges() {
        ToggleSupplier supplier = new ToggleSupplier();
        SealableMap<String, Integer> map = new SealableMap<>(supplier);
        map.put("one", 1);
        map.put("two", 2);

        Set<String> keys = map.keySet();
        Collection<Integer> vals = map.values();
        Set<Map.Entry<String,Integer>> entries = map.entrySet();

        assertThat(keys, containsInAnyOrder("one", "two"));
        assertThat(vals, containsInAnyOrder(1, 2));
        assertEquals(2, entries.size());

        // mutate underlying map and verify views reflect it
        map.put("three", 3);
        assertTrue(keys.contains("three"));
        assertTrue(vals.contains(3));
        assertEquals(3, entries.size());
    }

    @Test
    public void testEqualsHashCodeToStringDelegate() {
        ToggleSupplier supplier = new ToggleSupplier();
        SealableMap<String, String> map1 = new SealableMap<>(supplier);
        map1.put("a", "A");
        map1.put("b", "B");

        // Create a plain HashMap with same content
        Map<String, String> plain = new HashMap<>();
        plain.put("a", "A");
        plain.put("b", "B");

        assertTrue(map1.equals(plain));
        assertEquals(plain.hashCode(), map1.hashCode());
        assertEquals(plain.toString(), map1.toString());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge cases – sealing behaviour
     * ---------------------------------------------------------------------- */

    @Test
    public void testMutationsThrowWhenSealed() {
        ToggleSupplier supplier = new ToggleSupplier();
        SealableMap<String, Integer> map = new SealableMap<>(supplier);
        map.put("x", 10); // initial mutable operation

        supplier.setSealed(true); // now sealed

        // put
        try {
            map.put("y", 20);
            fail("Expected UnsupportedOperationException on put when sealed");
        } catch (UnsupportedOperationException e) {
            assertEquals("This map has been sealed and is now immutable", e.getMessage());
        }

        // remove
        try {
            map.remove("x");
            fail("Expected UnsupportedOperationException on remove when sealed");
        } catch (UnsupportedOperationException e) {
            // ok
        }

        // putAll
        try {
            map.putAll(Collections.singletonMap("z", 30));
            fail("Expected UnsupportedOperationException on putAll when sealed");
        } catch (UnsupportedOperationException e) {
            // ok
        }

        // clear
        try {
            map.clear();
            fail("Expected UnsupportedOperationException on clear when sealed");
        } catch (UnsupportedOperationException e) {
            // ok
        }
    }

    @Test
    public void testViewsBecomeImmutableWhenSealed() {
        ToggleSupplier supplier = new ToggleSupplier();
        SealableMap<String, String> map = new SealableMap<>(supplier);
        map.put("k1", "v1");
        map.put("k2", "v2");

        // Obtain the mutable views while map is mutable
        Set<String> keys = map.keySet();
        Collection<String> values = map.values();
        Set<Map.Entry<String, String>> entries = map.entrySet();

        // Seal the map
        supplier.setSealed(true);

        // Attempt modification through keySet iterator remove()
        try {
            Iterator<String> it = keys.iterator();
            it.next();
            it.remove();
            fail("Expected UnsupportedOperationException from keySet iterator.remove() when sealed");
        } catch (UnsupportedOperationException e) {
            // ok
        }

        // Attempt modification through values collection add()
        try {
            values.add("newValue");
            fail("Expected UnsupportedOperationException from values.add() when sealed");
        } catch (UnsupportedOperationException e) {
            // ok
        }

        // Attempt modification through entrySet iterator remove()
        try {
            Iterator<Map.Entry<String, String>> it = entries.iterator();
            it.next();
            it.remove();
            fail("Expected UnsupportedOperationException from entrySet iterator.remove() when sealed");
        } catch (UnsupportedOperationException e) {
            // ok
        }
    }

    @Test
    public void testUnsealAllowsMutationsAgain() {
        ToggleSupplier supplier = new ToggleSupplier();
        SealableMap<String, Integer> map = new SealableMap<>(supplier);
        map.put("a", 1);

        supplier.setSealed(true);
        // mutation should fail
        try { map.put("b", 2); fail(); } catch (UnsupportedOperationException ignored) {}

        // Unseal
        supplier.setSealed(false);
        // now mutation works again
        map.put("b", 2);
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(2, map.size());
    }

    @Test
    public void testConstructorWrappingExistingMap() {
        ToggleSupplier supplier = new ToggleSupplier();
        Map<String, String> backing = new HashMap<>();
        backing.put("orig", "value");

        SealableMap<String, String> map = new SealableMap<>(backing, supplier);
        // The SealableMap should reflect the original content
        assertEquals("value", map.get("orig"));
        assertEquals(1, map.size());

        // Mutate via SealableMap and verify the original map sees the change
        map.put("new", "entry");
        assertEquals("entry", backing.get("new"));
        assertEquals(2, backing.size());
    }

    @Test
    public void testEqualsWithDifferentTypesAndNull() {
        ToggleSupplier supplier = new ToggleSupplier();
        SealableMap<String, Integer> map = new SealableMap<>(supplier);
        map.put("x", 5);

        // Compare with null
        assertFalse(map.equals(null));

        // Compare with object of different type
        assertFalse(map.equals("some string"));
    }

    @Test
    public void testHashCodeConsistencyAfterMutations() {
        ToggleSupplier supplier = new ToggleSupplier();
        SealableMap<String, String> map = new SealableMap<>(supplier);
        int emptyHash = map.hashCode();

        map.put("a", "A");
        int afterPutHash = map.hashCode();
        assertNotEquals(emptyHash, afterPutHash);

        map.remove("a");
        assertEquals(emptyHash, map.hashCode());
    }

    @Test
    public void testToStringReflectsCurrentContent() {
        ToggleSupplier supplier = new ToggleSupplier();
        SealableMap<Integer, String> map = new SealableMap<>(supplier);
        map.put(1, "one");
        map.put(2, "two");

        String str = map.toString();
        // Order is not guaranteed, so just check both entries appear
        assertTrue(str.contains("1=one"));
        assertTrue(str.contains("2=two"));
    }

    /* ----------------------------------------------------------------------
     * 4. Edge case – using a supplier that always returns true (permanently sealed)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPermanentlySealedMap() {
        Supplier<Boolean> alwaysSealed = () -> true;
        SealableMap<String, String> map = new SealableMap<>(alwaysSealed);

        // Construction should succeed but any mutating call must fail
        try {
            map.put("k", "v");
            fail("Expected UnsupportedOperationException on put for permanently sealed map");
        } catch (UnsupportedOperationException ignored) {}

        // Read‑only operations should still work (they just see an empty map)
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("k"));
    }

    /* ----------------------------------------------------------------------
     * 5. Edge case – supplier that always returns false (never sealed)
     * ---------------------------------------------------------------------- */
    @Test
    public void testNeverSealedMapAllowsAllMutations() {
        Supplier<Boolean> neverSealed = () -> false;
        SealableMap<String, Integer> map = new SealableMap<>(neverSealed);
        map.put("a", 1);
        map.put("b", 2);
        map.remove("a");
        map.clear();
        assertTrue(map.isEmpty());
    }
}
