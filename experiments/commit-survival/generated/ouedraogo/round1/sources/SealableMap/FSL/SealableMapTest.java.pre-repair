package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive tests for {@link SealableMap}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic delegation of read‑only operations to the wrapped map.</li>
 *   <li>Mutating operations when the map is unsealed.</li>
 *   <li>Mutating operations when the map is sealed – they must throw {@link UnsupportedOperationException}.</li>
 *   <li>Behaviour of the view collections {@code keySet()}, {@code values()} and {@code entrySet()}
 *       with respect to the sealed state.</li>
 *   <li>Equality, hash‑code and {@code toString()} delegation.</li>
 *   <li>Wrapping an existing map (no copy semantics).</li>
 * </ul>
 *
 * The {@code Supplier<Boolean>} used to control the sealed state is backed by an {@link AtomicBoolean}
 * so the tests can toggle the state at will without resorting to mocks.
 */
public class SealableMapTest {

    /** Helper to create a mutable/immutable supplier controlled by an AtomicBoolean. */
    private static Supplier<Boolean> sealedSupplier(AtomicBoolean flag) {
        return () -> flag.get();
    }

    /** Creates a fresh, empty SealableMap that is initially unsealed. */
    private static <K, V> SealableMap<K, V> newUnsealedMap(AtomicBoolean flag) {
        return new SealableMap<>(sealedSupplier(flag));
    }

    /** Creates a SealableMap that wraps the supplied map. */
    private static <K, V> SealableMap<K, V> wrapMap(Map<K, V> backing, AtomicBoolean flag) {
        return new SealableMap<>(backing, sealedSupplier(flag));
    }

    /* --------------------------------------------------------------
     *  Basic read‑only delegation tests
     * -------------------------------------------------------------- */
    @Test
    public void testReadOnlyOperationsDelegateToBackingMap() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableMap<String, Integer> map = newUnsealedMap(sealed);

        // Populate via put (allowed because map is unsealed)
        map.put("one", 1);
        map.put("two", 2);

        // Size / isEmpty
        assertEquals(2, map.size());
        assertFalse(map.isEmpty());

        // containsKey / containsValue
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(2));

        // get
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertNull(map.get("missing"));

        // keySet, values, entrySet reflect current content
        Set<String> keys = map.keySet();
        assertEquals(new HashSet<>(Arrays.asList("one", "two")), keys);

        Collection<Integer> values = map.values();
        assertTrue(values.containsAll(Arrays.asList(1, 2)));
        assertEquals(2, values.size());

        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        Map<String, Integer> reconstructed = new HashMap<>();
        for (Map.Entry<String, Integer> e : entries) {
            reconstructed.put(e.getKey(), e.getValue());
        }
        assertEquals(map, reconstructed);
    }

    @Test
    public void testEqualsHashCodeAndToStringDelegate() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        Map<String, String> backing = new HashMap<>();
        backing.put("a", "A");
        backing.put("b", "B");

        SealableMap<String, String> map = wrapMap(backing, sealed);

        // equals should be true when compared to the backing map
        assertTrue(map.equals(backing));
        assertTrue(backing.equals(map));

        // hashCode must match the backing map's hashCode
        assertEquals(backing.hashCode(), map.hashCode());

        // toString must be identical
        assertEquals(backing.toString(), map.toString());
    }

    /* --------------------------------------------------------------
     *  Mutating operations when the map is unsealed
     * -------------------------------------------------------------- */
    @Test
    public void testMutatingOperationsAllowedWhenUnsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableMap<String, String> map = newUnsealedMap(sealed);

        // put
        assertNull(map.put("k1", "v1"));
        assertEquals("v1", map.get("k1"));

        // putAll
        Map<String, String> other = new HashMap<>();
        other.put("k2", "v2");
        other.put("k3", "v3");
        map.putAll(other);
        assertEquals(3, map.size());
        assertTrue(map.containsKey("k3"));

        // remove
        assertEquals("v2", map.remove("k2"));
        assertFalse(map.containsKey("k2"));

        // clear
        map.clear();
        assertTrue(map.isEmpty());
    }

    /* --------------------------------------------------------------
     *  Mutating operations when the map is sealed – must throw
     * -------------------------------------------------------------- */
    @Test
    public void testMutatingOperationsRejectedWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true); // start sealed
        SealableMap<String, String> map = newUnsealedMap(sealed);

        // pre‑populate while still sealed – should fail
        try {
            map.put("x", "y");
            fail("Expected UnsupportedOperationException for put while sealed");
        } catch (UnsupportedOperationException ignored) { }

        // Unseal, add an entry, then seal again
        sealed.set(false);
        map.put("x", "y");
        sealed.set(true);

        // put
        try {
            map.put("a", "b");
            fail("Expected UnsupportedOperationException for put while sealed");
        } catch (UnsupportedOperationException ignored) { }

        // remove
        try {
            map.remove("x");
            fail("Expected UnsupportedOperationException for remove while sealed");
        } catch (UnsupportedOperationException ignored) { }

        // putAll
        try {
            map.putAll(Collections.singletonMap("c", "d"));
            fail("Expected UnsupportedOperationException for putAll while sealed");
        } catch (UnsupportedOperationException ignored) { }

        // clear
        try {
            map.clear();
            fail("Expected UnsupportedOperationException for clear while sealed");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* --------------------------------------------------------------
     *  View collections – keySet()
     * -------------------------------------------------------------- */
    @Test
    public void testKeySetModificationRespectsSealedState() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableMap<String, Integer> map = newUnsealedMap(sealed);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Set<String> keys = map.keySet();

        // Unsealed – removal via Set.remove works
        assertTrue(keys.remove("b"));
        assertFalse(map.containsKey("b"));
        assertEquals(2, map.size());

        // Seal the map – further removal must fail
        sealed.set(true);
        try {
            keys.remove("a");
            fail("Expected UnsupportedOperationException when removing from keySet while sealed");
        } catch (UnsupportedOperationException ignored) { }

        // Iterator.remove must also respect the sealed flag
        Iterator<String> it = keys.iterator();
        assertTrue(it.hasNext());
        it.next(); // advance to first element ("c")
        try {
            it.remove();
            fail("Expected UnsupportedOperationException when iterator.remove() on sealed keySet");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* --------------------------------------------------------------
     *  View collections – values()
     * -------------------------------------------------------------- */
    @Test
    public void testValuesCollectionModificationRespectsSealedState() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableMap<String, String> map = newUnsealedMap(sealed);
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.put("k3", "v3");

        Collection<String> values = map.values();

        // Unsealed – remove a value
        assertTrue(values.remove("v2"));
        assertFalse(map.containsValue("v2"));
        assertEquals(2, map.size());

        // Seal and attempt removal via iterator
        sealed.set(true);
        Iterator<String> it = values.iterator();
        assertTrue(it.hasNext());
        it.next(); // point to some remaining value
        try {
            it.remove();
            fail("Expected UnsupportedOperationException when iterator.remove() on sealed values collection");
        } catch (UnsupportedOperationException ignored) { }

        // Direct remove should also be blocked
        try {
            values.remove("v1");
            fail("Expected UnsupportedOperationException when removing from values while sealed");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* --------------------------------------------------------------
     *  View collections – entrySet()
     * -------------------------------------------------------------- */
    @Test
    public void testEntrySetModificationRespectsSealedState() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableMap<String, Integer> map = newUnsealedMap(sealed);
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        // Unsealed – remove an entry via Set.remove
        Map.Entry<String, Integer> toRemove = null;
        for (Map.Entry<String, Integer> e : entries) {
            if (e.getKey().equals("two")) {
                toRemove = e;
                break;
            }
        }
        assertNotNull(toRemove);
        assertTrue(entries.remove(toRemove));
        assertFalse(map.containsKey("two"));
        assertEquals(2, map.size());

        // Seal and try to remove via iterator
        sealed.set(true);
        Iterator<Map.Entry<String, Integer>> it = entries.iterator();
        assertTrue(it.hasNext());
        it.next(); // advance
        try {
            it.remove();
            fail("Expected UnsupportedOperationException when iterator.remove() on sealed entrySet");
        } catch (UnsupportedOperationException ignored) { }

        // Direct Set.remove should also fail
        try {
            entries.remove(entries.iterator().next());
            fail("Expected UnsupportedOperationException when removing from entrySet while sealed");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* --------------------------------------------------------------
     *  Verify that wrapping an external map does not copy data
     * -------------------------------------------------------------- */
    @Test
    public void testWrappingExistingMapReflectsExternalChanges() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        Map<String, String> external = new LinkedHashMap<>();
        external.put("x", "X");
        external.put("y", "Y");

        SealableMap<String, String> map = wrapMap(external, sealed);

        // The SealableMap sees the entries that were already in the external map
        assertEquals(2, map.size());
        assertEquals("X", map.get("x"));

        // Mutate the external map directly while unsealed – changes must be visible through SealableMap
        external.put("z", "Z");
        assertEquals(3, map.size());
        assertEquals("Z", map.get("z"));

        // Seal the map and try to mutate via SealableMap – should fail
        sealed.set(true);
        try {
            map.put("a", "A");
            fail("Expected UnsupportedOperationException when putting while sealed");
        } catch (UnsupportedOperationException ignored) { }

        // However, external map can still be changed directly (the wrapper only prevents its own mutators)
        external.put("a", "A");
        assertEquals("A", map.get("a"));
    }

    /* --------------------------------------------------------------
     *  Toggle sealed state back and forth
     * -------------------------------------------------------------- */
    @Test
    public void testSealUnsealMultipleTimes() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableMap<Integer, String> map = newUnsealedMap(sealed);

        // First insertion while unsealed
        map.put(1, "one");
        assertEquals(1, map.size());

        // Seal – mutation blocked
        sealed.set(true);
        try {
            map.put(2, "two");
            fail("Expected UnsupportedOperationException while sealed");
        } catch (UnsupportedOperationException ignored) { }

        // Unseal again – mutation allowed
        sealed.set(false);
        map.put(2, "two");
        assertEquals(2, map.size());

        // Seal again – view collections become immutable
        sealed.set(true);
        Set<Integer> keySet = map.keySet();
        try {
            keySet.add(3);
            fail("Expected UnsupportedOperationException when adding to keySet while sealed");
        } catch (UnsupportedOperationException ignored) { }

        // Unseal – view collections become mutable again
        sealed.set(false);
        assertTrue(keySet.add(3));
        assertTrue(map.containsKey(3));
    }
}
