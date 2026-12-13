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
 * Covers immutable behaviour, mutable operations, and the
 * sealed‑state enforcement on the map itself as well as on the
 * views returned by {@code keySet()}, {@code values()} and {@code entrySet()}.
 */
public class SealableMapTest {

    /**
     * Helper that creates a Supplier<Boolean> whose value can be toggled
     * during the test via an {@link AtomicBoolean}.
     */
    private Supplier<Boolean> createSealedSupplier(AtomicBoolean flag) {
        return flag::get;
    }

    /**
     * Verifies that the immutable (read‑only) methods delegate correctly
     * to the underlying map and that {@code equals} / {@code hashCode}
     * behave as expected.
     */
    @Test
    public void testImmutableOperations() {
        // underlying map with known content
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        backing.put("three", 3);

        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        SealableMap<String, Integer> sMap = new SealableMap<>(backing, createSealedSupplier(sealedFlag));

        // size / emptiness
        assertEquals(3, sMap.size());
        assertFalse(sMap.isEmpty());

        // contains / get
        assertTrue(sMap.containsKey("two"));
        assertFalse(sMap.containsKey("four"));
        assertTrue(sMap.containsValue(3));
        assertFalse(sMap.containsValue(99));
        assertEquals(Integer.valueOf(2), sMap.get("two"));
        assertNull(sMap.get("absent"));

        // toString mirrors backing map's toString (order not guaranteed)
        assertEquals(backing.toString(), sMap.toString());

        // equals – delegates to the underlying map
        assertTrue(sMap.equals(backing));
        assertTrue(sMap.equals(new HashMap<>(backing)));
        assertTrue(sMap.equals(sMap));
        assertFalse(sMap.equals(Collections.emptyMap()));

        // hashCode – same as backing map's hashCode
        assertEquals(backing.hashCode(), sMap.hashCode());
    }

    /**
     * When the map is **unsealed** (mutable) all mutating operations should succeed
     * and affect the underlying map.
     */
    @Test
    public void testMutableOperationsWhenUnsealed() {
        Map<String, Integer> backing = new HashMap<>();
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        SealableMap<String, Integer> sMap = new SealableMap<>(backing, createSealedSupplier(sealedFlag));

        // put
        assertNull(sMap.put("a", 10));
        assertEquals(Integer.valueOf(10), sMap.get("a"));
        assertEquals(1, sMap.size());

        // put overwrites existing key
        assertEquals(Integer.valueOf(10), sMap.put("a", 20));
        assertEquals(Integer.valueOf(20), sMap.get("a"));

        // remove
        assertEquals(Integer.valueOf(20), sMap.remove("a"));
        assertNull(sMap.get("a"));
        assertTrue(sMap.isEmpty());

        // putAll
        Map<String, Integer> another = new HashMap<>();
        another.put("x", 1);
        another.put("y", 2);
        sMap.putAll(another);
        assertEquals(2, sMap.size());
        assertTrue(sMap.containsKey("x"));
        assertTrue(sMap.containsKey("y"));

        // clear
        sMap.clear();
        assertTrue(sMap.isEmpty());
    }

    /**
     * When the map is **sealed** (immutable) any mutating operation on the map
     * itself must throw {@link UnsupportedOperationException}.
     */
    @Test
    public void testMutableOperationsWhenSealed() {
        Map<String, Integer> backing = new HashMap<>();
        AtomicBoolean sealedFlag = new AtomicBoolean(true); // start sealed
        SealableMap<String, Integer> sMap = new SealableMap<>(backing, createSealedSupplier(sealedFlag));

        // put
        assertThrows(UnsupportedOperationException.class, () -> sMap.put("k", 1));

        // remove
        assertThrows(UnsupportedOperationException.class, () -> sMap.remove("k"));

        // putAll
        assertThrows(UnsupportedOperationException.class, () -> sMap.putAll(Collections.singletonMap("k2", 2)));

        // clear
        assertThrows(UnsupportedOperationException.class, sMap::clear);
    }

    /**
     * The collection views (keySet, values, entrySet) must honor the sealed state.
     * When sealed, any mutating operation performed through those views must fail.
     */
    @Test
    public void testViewsRespectSealedState() {
        Map<String, Integer> backing = new LinkedHashMap<>(); // deterministic iteration order
        backing.put("alpha", 1);
        backing.put("beta", 2);
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        SealableMap<String, Integer> sMap = new SealableMap<>(backing, createSealedSupplier(sealedFlag));

        // ---- Unsealed: modifications via views should succeed ----
        // keySet remove
        Set<String> keySet = sMap.keySet();
        assertTrue(keySet.remove("alpha"));
        assertFalse(sMap.containsKey("alpha"));
        assertEquals(1, sMap.size());

        // values add (values() returns a SealableList copy, so add does NOT affect the map)
        Collection<Integer> values = sMap.values();
        assertTrue(values.add(99));
        // map unchanged
        assertEquals(Integer.valueOf(2), sMap.get("beta"));
        assertEquals(1, sMap.size());

        // entrySet remove via iterator
        Set<Map.Entry<String, Integer>> entrySet = sMap.entrySet();
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        assertTrue(it.hasNext());
        it.next(); // the only entry ("beta",2)
        it.remove(); // should remove from the map
        assertTrue(sMap.isEmpty());

        // Re‑populate for sealed tests
        sMap.put("one", 1);
        sMap.put("two", 2);
        sealedFlag.set(true); // now sealed

        // ---- Sealed: modifications via views must throw ----
        // keySet remove
        Set<String> sealedKeySet = sMap.keySet();
        assertThrows(UnsupportedOperationException.class, () -> sealedKeySet.remove("one"));
        // iterator remove
        Iterator<String> keyIter = sealedKeySet.iterator();
        assertTrue(keyIter.hasNext());
        keyIter.next();
        assertThrows(UnsupportedOperationException.class, keyIter::remove);

        // values add
        Collection<Integer> sealedValues = sMap.values();
        assertThrows(UnsupportedOperationException.class, () -> sealedValues.add(3));

        // entrySet iterator remove
        Set<Map.Entry<String, Integer>> sealedEntrySet = sMap.entrySet();
        Iterator<Map.Entry<String, Integer>> entryIter = sealedEntrySet.iterator();
        assertTrue(entryIter.hasNext());
        entryIter.next();
        assertThrows(UnsupportedOperationException.class, entryIter::remove);
    }

    /**
     * Verify that the sealed flag can be toggled at runtime and that the map
     * immediately respects the new state.
     */
    @Test
    public void testToggleSealedFlagAtRuntime() {
        Map<String, Integer> backing = new HashMap<>();
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        SealableMap<String, Integer> sMap = new SealableMap<>(backing, createSealedSupplier(sealedFlag));

        // initially mutable
        sMap.put("first", 1);
        assertEquals(Integer.valueOf(1), sMap.get("first"));

        // seal it
        sealedFlag.set(true);
        assertThrows(UnsupportedOperationException.class, () -> sMap.put("second", 2));

        // unseal again
        sealedFlag.set(false);
        assertEquals(Integer.valueOf(1), sMap.put("second", 2)); // returns previous value (null) => ok
        assertEquals(Integer.valueOf(2), sMap.get("second"));
    }
}
