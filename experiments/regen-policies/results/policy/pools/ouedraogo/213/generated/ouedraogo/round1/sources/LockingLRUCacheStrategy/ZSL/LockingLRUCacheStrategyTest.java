package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link LockingLRUCacheStrategy}.
 * The tests cover construction, basic map operations, LRU ordering,
 * capacity eviction, handling of {@code null} keys/values, and the
 * overridden {@code equals}, {@code hashCode} and {@code toString}
 * implementations.
 */
public class LockingLRUCacheStrategyTest {

    /* --------------------------------------------------------------------- */
    /* Construction and basic invariants                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorValidCapacity() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        assertEquals(5, cache.getCapacity());
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeCapacity() {
        new LockingLRUCacheStrategy<String, Integer>(-1);
    }

    /* --------------------------------------------------------------------- */
    /* put / get / removal and LRU ordering                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPutAndGetSimple() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        assertNull(cache.put("a", "A"));
        assertNull(cache.put("b", "B"));
        assertNull(cache.put("c", "C"));

        // Verify values
        assertEquals("A", cache.get("a"));
        assertEquals("B", cache.get("b"));
        assertEquals("C", cache.get("c"));
    }

    @Test
    public void testPutReplacesExistingAndMovesToHead() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("x", "1");
        cache.put("y", "2");
        cache.put("z", "3");

        // Access 'x' to make it most‑recent
        assertEquals("1", cache.get("x"));
        // Replace 'y' value; should also become most‑recent
        assertEquals("2", cache.put("y", "22"));

        // Expected order (most recent first): y, x, z
        String expected = "{y=22, x=1, z=3}";
        assertEquals(expected, cache.toString());
    }

    @Test
    public void testCapacityEviction() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        // Cache is full; next put should evict least‑recent (key 1)
        cache.put(3, "three");

        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(2));
        assertTrue(cache.containsKey(3));
        assertEquals(2, cache.size());

        // Order should be 3 (most recent), then 2
        assertEquals("{3=three, 2=two}", cache.toString());
    }

    @Test
    public void testPutAllRespectsCapacity() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        java.util.Map<Integer, String> source = new java.util.HashMap<>();
        source.put(10, "ten");
        source.put(20, "twenty");
        source.put(30, "thirty");
        source.put(40, "forty"); // will cause eviction of the least recent

        cache.putAll(source);

        // The cache can only hold 3 entries; the least‑recent (10) should be gone
        assertFalse(cache.containsKey(10));
        assertTrue(cache.containsKey(20));
        assertTrue(cache.containsKey(30));
        assertTrue(cache.containsKey(40));
        assertEquals(3, cache.size());

        // Most recent should be the last inserted (40)
        String toString = cache.toString();
        assertTrue(toString.startsWith("{40=forty"));
    }

    @Test
    public void testRemoveExistingAndNonExisting() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        // Remove existing key
        assertEquals("v1", cache.remove("k1"));
        assertFalse(cache.containsKey("k1"));
        assertEquals(1, cache.size());

        // Remove non‑existing key
        assertNull(cache.remove("missing"));
    }

    @Test
    public void testClearEmptiesCache() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("a", "A");
        cache.put("b", "B");
        assertFalse(cache.isEmpty());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        assertEquals("{}", cache.toString());
    }

    /* --------------------------------------------------------------------- */
    /* containsKey / containsValue                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testContainsKeyAndValue() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("one", 1);
        cache.put("two", 2);

        assertTrue(cache.containsKey("one"));
        assertFalse(cache.containsKey("three"));

        assertTrue(cache.containsValue(2));
        assertFalse(cache.containsValue(99));
    }

    /* --------------------------------------------------------------------- */
    /* entrySet, keySet, values order                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEntrySetOrderMatchesLRU() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C"); // order: c, b, a

        // Access 'a' -> becomes most recent
        cache.get("a"); // order: a, c, b

        java.util.Set<java.util.Map.Entry<String, String>> entries = cache.entrySet();
        java.util.Iterator<java.util.Map.Entry<String, String>> it = entries.iterator();

        java.util.Map.Entry<String, String> first = it.next();
        assertEquals("a", first.getKey());
        assertEquals("A", first.getValue());

        java.util.Map.Entry<String, String> second = it.next();
        assertEquals("c", second.getKey());

        java.util.Map.Entry<String, String> third = it.next();
        assertEquals("b", third.getKey());
    }

    @Test
    public void testKeySetAndValuesOrder() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        cache.get(2); // order now: 2,3,1

        java.util.List<Integer> keys = new java.util.ArrayList<>(cache.keySet());
        assertEquals(java.util.Arrays.asList(2, 3, 1), keys);

        java.util.List<String> values = new java.util.ArrayList<>(cache.values());
        assertEquals(java.util.Arrays.asList("two", "three", "one"), values);
    }

    /* --------------------------------------------------------------------- */
    /* equals / hashCode                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeWithPlainMap() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        cache.put("x", 10);
        cache.put("y", 20);

        java.util.Map<String, Integer> plainMap = new java.util.HashMap<>();
        plainMap.put("x", 10);
        plainMap.put("y", 20);

        assertTrue(cache.equals(plainMap));
        assertEquals(cache.hashCode(), plainMap.entrySet().hashCode());

        // Change cache order via get; equals should still be true (order independent)
        cache.get("x");
        assertTrue(cache.equals(plainMap));
    }

    @Test
    public void testEqualsWithAnotherCacheDifferentOrder() {
        LockingLRUCacheStrategy<String, String> cache1 = new LockingLRUCacheStrategy<>(3);
        cache1.put("a", "A");
        cache1.put("b", "B");
        cache1.put("c", "C");

        LockingLRUCacheStrategy<String, String> cache2 = new LockingLRUCacheStrategy<>(3);
        cache2.put("c", "C");
        cache2.put("b", "B");
        cache2.put("a", "A");

        // Both contain same mappings, order does not affect Set equality
        assertTrue(cache1.equals(cache2));
        assertEquals(cache1.hashCode(), cache2.hashCode());
    }

    @Test
    public void testEqualsNegativeCases() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k", 1);

        assertFalse(cache.equals(null));
        assertFalse(cache.equals("not a map"));
        java.util.Map<String, Integer> other = new java.util.HashMap<>();
        other.put("k", 2);
        assertFalse(cache.equals(other));
    }

    /* --------------------------------------------------------------------- */
    /* toString formatting, including self‑reference placeholder           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringSimple() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals("{two=2, one=1}", cache.toString());
    }

    @Test
    public void testToStringWithSelfReferenceAsKey() {
        LockingLRUCacheStrategy<Object, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(cache, "selfKey");
        cache.put("normal", "value");
        // Most recent is "normal" because it was inserted last
        String s = cache.toString();
        assertThat(s, Matchers.containsString("(this Collection)=selfKey"));
        // Ensure ordering is correct: normal first
        assertTrue(s.startsWith("{normal=value"));
    }

    @Test
    public void testToStringWithSelfReferenceAsValue() {
        LockingLRUCacheStrategy<String, Object> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("key", cache);
        String s = cache.toString();
        assertEquals("{key=(this Collection)}", s);
    }

    /* --------------------------------------------------------------------- */
    /* Miscellaneous behavior                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSizeAndIsEmpty() {
        LockingLRUCacheStrategy<Integer, Integer> cache = new LockingLRUCacheStrategy<>(10);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        cache.put(1, 1);
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
    }

    @Test
    public void testNullKeyAndNullValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertEquals("{nullValue=null, null=nullKey}", cache.toString());
    }
}
