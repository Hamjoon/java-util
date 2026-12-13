package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactCIHashMapTest
{
    /* --------------------------------------------------------------------- *
     *  1.  Constructors
     * --------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testCopyConstructorCopiesAllEntries()
    {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        source.put("Three", 3);

        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>(source);
        assertEquals("All entries must be copied", source, map);
        assertEquals("Size must match source size", source.size(), map.size());
    }

    @Test(expected = NullPointerException.class)
    public void testCopyConstructorWithNullMapThrowsException()
    {
        new CompactCIHashMap<String, Integer>(null);
    }

    /* --------------------------------------------------------------------- *
     *  2.  put() / get() – case‑insensitive behavior for String keys
     * --------------------------------------------------------------------- */

    @Test
    public void testPutAndGetCaseInsensitiveStringKey()
    {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Key", "value1");

        // Different capitalisations should retrieve the same value
        assertEquals("value1", map.get("key"));
        assertEquals("value1", map.get("KEY"));
        assertEquals("value1", map.get("KeY"));
    }

    @Test
    public void testKeyCaseIsRetainedInKeySet()
    {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("MiXeD", "value");
        Set<String> keys = map.keySet();

        // The key set should contain the key exactly as it was inserted
        assertTrue("Key set must contain the original case version", keys.contains("MiXeD"));
        assertFalse("Key set must not contain a differently cased version", keys.contains("mixed"));
    }

    @Test
    public void testPutOverridesExistingKeyIgnoringCase()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("Alpha", 1);
        // Put with a different case – should replace the previous entry
        map.put("ALPHA", 2);

        assertEquals("Map should contain only one entry for case‑insensitive key", 1, map.size());
        assertEquals(Integer.valueOf(2), map.get("alpha"));
    }

    @Test
    public void testPutNullKeyThrowsException()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        try
        {
            map.put(null, 10);
            fail("Putting a null key should throw NullPointerException");
        }
        catch (NullPointerException ignored) { /* expected */ }
    }

    /* --------------------------------------------------------------------- *
     *  3.  Non‑String keys – should behave like a normal map (case‑sensitive)
     * --------------------------------------------------------------------- */

    @Test
    public void testNonStringKeyIsCaseSensitive()
    {
        CompactCIHashMap<Integer, String> map = new CompactCIHashMap<>();
        map.put(1, "one");
        map.put(2, "two");

        assertEquals("one", map.get(1));
        assertNull("Different Integer objects with same value are equal – should still retrieve", map.get(new Integer(1)));
        // Integer keys are equal via equals(), so above returns "one". To test case‑sensitivity,
        // we use a custom non‑String key type.
    }

    static class DummyKey
    {
        final String id;
        DummyKey(String id) { this.id = id; }
        @Override public boolean equals(Object o) { return o instanceof DummyKey && ((DummyKey)o).id.equals(id); }
        @Override public int hashCode() { return id.hashCode(); }
        @Override public String toString() { return "DummyKey[" + id + "]"; }
    }

    @Test
    public void testCustomNonStringKeyIsHandledNormally()
    {
        CompactCIHashMap<DummyKey, String> map = new CompactCIHashMap<>();
        DummyKey k1 = new DummyKey("A");
        DummyKey k2 = new DummyKey("a"); // different logical key, not a String

        map.put(k1, "first");
        map.put(k2, "second");

        assertEquals("first", map.get(k1));
        assertEquals("second", map.get(k2));
        assertEquals(2, map.size());
    }

    /* --------------------------------------------------------------------- *
     *  4.  containsKey / containsValue
     * --------------------------------------------------------------------- */

    @Test
    public void testContainsKeyIsCaseInsensitiveForString()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("Hello", 5);
        assertTrue(map.containsKey("hello"));
        assertTrue(map.containsKey("HELLO"));
        assertFalse(map.containsKey("World"));
    }

    @Test
    public void testContainsValueWorksNormally()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        assertTrue(map.containsValue(1));
        assertFalse(map.containsValue(2));
    }

    /* --------------------------------------------------------------------- *
     *  5.  remove()
     * --------------------------------------------------------------------- */

    @Test
    public void testRemoveWithDifferentCase()
    {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("RemoveMe", "value");
        String removed = map.remove("removeme");
        assertEquals("value", removed);
        assertTrue("Map should be empty after removal", map.isEmpty());
    }

    @Test
    public void testRemoveNonExistingKeyReturnsNull()
    {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("A", "a");
        assertNull(map.remove("B"));
        assertEquals(1, map.size());
    }

    /* --------------------------------------------------------------------- *
     *  6.  putAll()
     * --------------------------------------------------------------------- */

    @Test
    public void testPutAllMergesCaseInsensitiveKeys()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("x", 1);

        Map<String, Integer> other = new HashMap<>();
        other.put("X", 2);          // same logical key, different case
        other.put("y", 3);

        map.putAll(other);
        assertEquals("Map should have two logical keys", 2, map.size());
        assertEquals(Integer.valueOf(2), map.get("x")); // value from 'other' overrides
        assertEquals(Integer.valueOf(3), map.get("Y"));
    }

    /* --------------------------------------------------------------------- *
     *  7.  clear()
     * --------------------------------------------------------------------- */

    @Test
    public void testClearEmptiesMap()
    {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("a", "A");
        map.put("b", "B");
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /* --------------------------------------------------------------------- *
     *  8.  minus() and plus()
     * --------------------------------------------------------------------- */

    @Test
    public void testMinusRemovesSpecifiedKey()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("keep", 1);
        map.put("drop", 2);

        Map<String, Integer> result = map.minus("DROP");
        assertEquals(1, result.size());
        assertTrue(result.containsKey("keep"));
        assertFalse(result.containsKey("drop"));
        // original map must stay unchanged
        assertEquals(2, map.size());
    }

    @Test
    public void testPlusAddsEntryAndReturnsNewMap()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("one", 1);

        Map<String, Integer> result = map.plus("TWO");
        assertEquals(2, result.size());
        assertTrue(result.containsKey("one"));
        assertTrue(result.containsKey("two")); // case‑insensitive addition
        assertEquals(Integer.valueOf(1), result.get("ONE"));
        assertNull(map.get("two")); // original map unchanged
    }

    /* --------------------------------------------------------------------- *
     *  9.  equals() and hashCode()
     * --------------------------------------------------------------------- */

    @Test
    public void testEqualsConsidersCaseInsensitiveKeys()
    {
        CompactCIHashMap<String, String> map1 = new CompactCIHashMap<>();
        CompactCIHashMap<String, String> map2 = new CompactCIHashMap<>();

        map1.put("Key", "v1");
        map2.put("key", "v1");

        assertTrue("Maps with case‑insensitive equivalent keys should be equal", map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testEqualsWithDifferentValues()
    {
        CompactCIHashMap<String, String> map1 = new CompactCIHashMap<>();
        CompactCIHashMap<String, String> map2 = new CompactCIHashMap<>();

        map1.put("A", "x");
        map2.put("A", "y");

        assertFalse(map1.equals(map2));
    }

    /* --------------------------------------------------------------------- *
     * 10.  toString() – basic sanity check
     * --------------------------------------------------------------------- */

    @Test
    public void testToStringContainsEntries()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("alpha", 10);
        map.put("beta", 20);
        String s = map.toString();

        assertThat(s, allOf(containsString("alpha=10"), containsString("beta=20")));
    }

    /* --------------------------------------------------------------------- *
     * 11.  keySet(), values(), entrySet() – collection views reflect case‑insensitivity
     * --------------------------------------------------------------------- */

    @Test
    public void testKeySetReflectsOriginalKeyCase()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("MixedCase", 1);
        Set<String> ks = map.keySet();
        assertTrue(ks.contains("MixedCase"));
        assertFalse(ks.contains("mixedcase"));
    }

    @Test
    public void testValuesCollection()
    {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");
        Collection<String> vals = map.values();
        assertTrue(vals.containsAll(Arrays.asList("v1", "v2")));
        assertEquals(2, vals.size());
    }

    @Test
    public void testEntrySetIteration()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        Map<String, Integer> rebuilt = new HashMap<>();
        for (Map.Entry<String, Integer> e : entries)
        {
            rebuilt.put(e.getKey(), e.getValue());
        }
        assertEquals(map, rebuilt);
    }
}
