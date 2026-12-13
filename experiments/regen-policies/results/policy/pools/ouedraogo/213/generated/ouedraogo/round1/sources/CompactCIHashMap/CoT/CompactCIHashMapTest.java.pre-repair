package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;

/**
 * JUnit‑4 test suite for {@link CompactCIHashMap}.  The tests cover:
 * <ul>
 *   <li>All public constructors of {@code CompactCIHashMap}</li>
 *   <li>Inherited {@code Map} operations that are affected by the case‑insensitive behavior</li>
 *   <li>Edge‑cases such as {@code null} keys, duplicate keys differing only by case,
 *       non‑String keys, and the copy‑constructor handling of {@code null}</li>
 * </ul>
 */
public class CompactCIHashMapTest
{
    /* --------------------------------------------------------------------- */
    /* 1.  Public constructors                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testConstructorFromMapCopiesEntriesAndPreservesCaseInsensitivity()
    {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>(source);

        // basic copy
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("One"));
        assertEquals(Integer.valueOf(2), map.get("Two"));

        // case‑insensitive lookup
        assertEquals(Integer.valueOf(1), map.get("ONE"));
        assertTrue(map.containsKey("tWo"));
        assertTrue(map.containsKey("two"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorFromNullMapThrowsNPE()
    {
        // CompactMap constructor is expected to NPE on a null argument
        new CompactCIHashMap<String, Integer>(null);
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Basic put / get behavior (case‑insensitive)                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPutAndGetAreCaseInsensitive()
    {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();

        map.put("Key", "value1");
        // Different case should retrieve the same entry
        assertEquals("value1", map.get("key"));
        assertEquals("value1", map.get("KEY"));
        assertTrue(map.containsKey("kEy"));
    }

    @Test
    public void testPutWithDifferentCaseOverwritesPreviousEntry()
    {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();

        map.put("Name", "Alice");
        // put with different case – should replace the existing entry
        map.put("nAmE", "Bob");

        assertEquals(1, map.size());
        assertEquals("Bob", map.get("NAME"));
        assertEquals("Bob", map.get("name"));
    }

    @Test
    public void testRemoveIsCaseInsensitive()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("Count", 10);

        Integer removed = map.remove("cOUNT");
        assertEquals(Integer.valueOf(10), removed);
        assertTrue(map.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge cases                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNullKeyBehavior()
    {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        // The underlying implementation (CaseInsensitiveMap) does NOT allow null keys.
        // Therefore an NPE is expected when attempting to put a null key.
        try
        {
            map.put(null, "nullValue");
            fail("Expected NullPointerException when putting a null key");
        }
        catch (NullPointerException expected)
        {
            // expected path
        }

        // Retrieval of a null key should also NPE
        try
        {
            map.get(null);
            fail("Expected NullPointerException when getting a null key");
        }
        catch (NullPointerException expected)
        {
            // expected path
        }
    }

    @Test
    public void testNonStringKeyIsHandledNormally()
    {
        CompactCIHashMap<Integer, String> map = new CompactCIHashMap<>();
        map.put(42, "answer");
        assertEquals("answer", map.get(42));
        assertTrue(map.containsKey(42));

        // Non‑String keys are not subject to case conversion – using a different
        // type (e.g., Long) must not interfere.
        map.put(100L, "long");
        assertEquals("long", map.get(100L));
        assertEquals(2, map.size());
    }

    @Test
    public void testPutAllCopiesCaseInsensitiveBehavior()
    {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, String> other = new HashMap<>();
        other.put("Alpha", "A");
        other.put("Beta", "B");

        map.putAll(other);
        assertEquals(2, map.size());
        assertEquals("A", map.get("ALPHA"));
        assertEquals("B", map.get("beta"));
    }

    @Test
    public void testClearAndIsEmpty()
    {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("X", 1);
        map.put("Y", 2);
        assertFalse(map.isEmpty());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testDuplicateKeysInSourceMapResultInSingleEntry()
    {
        // Build a source map that contains two keys differing only by case.
        Map<String, Integer> source = new HashMap<>();
        source.put("Key", 1);
        source.put("kEy", 2); // duplicate case‑insensitive key

        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>(source);
        // The later entry should win (as per Map.put semantics)
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(2), map.get("KEY"));
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Verify internal configuration (indirect)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigIndicatesCaseInsensitive()
    {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, Object> cfg = map.getConfig();
        assertTrue("Config should contain CASE_SENSITIVE set to false",
                cfg.containsKey(CompactMap.CASE_SENSITIVE) &&
                Boolean.FALSE.equals(cfg.get(CompactMap.CASE_SENSITIVE)));
    }
}
