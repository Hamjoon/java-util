package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerEntry_10_SUTest {

    @Test
    public void testLowerEntry() {
        // Arrange: create a map with a known ordering
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");
        map.put(7, "seven");

        // Act & Assert: key exactly present – lower entry should be the greatest key < 5
        Map.Entry<Integer, String> lower = map.lowerEntry(5);
        assertNotNull("lowerEntry(5) should not be null", lower);
        assertEquals(Integer.valueOf(3), lower.getKey());
        assertEquals("three", lower.getValue());

        // Act & Assert: key not present but between existing keys – lower entry should still be 3
        lower = map.lowerEntry(4);
        assertNotNull("lowerEntry(4) should not be null", lower);
        assertEquals(Integer.valueOf(3), lower.getKey());
        assertEquals("three", lower.getValue());

        // Act & Assert: key equal to the smallest entry – there is no lower entry
        lower = map.lowerEntry(1);
        assertNull("lowerEntry(1) should be null because there is no smaller key", lower);

        // Act & Assert: key smaller than any entry – should return null
        lower = map.lowerEntry(0);
        assertNull("lowerEntry(0) should be null because map has```java
package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerEntry_10_SUTest {

    @Test
    public void testLowerEntry() {
        // Arrange: create a map with a known ordering
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");
        map.put(7, "seven");

        // Act & Assert: key exactly present – lower entry should be the greatest key < 5
        Map.Entry<Integer, String> lower = map.lowerEntry(5);
        assertNotNull("lowerEntry(5) should not be null", lower);
        assertEquals(Integer.valueOf(3), lower.getKey());
        assertEquals("three", lower.getValue());

        // Act & Assert: key not present but between existing keys – lower entry should still be 3
        lower = map.lowerEntry(4);
        assertNotNull("lowerEntry(4) should not be null", lower);
        assertEquals(Integer.valueOf(3), lower.getKey());
        assertEquals("three", lower.getValue());

        // Act & Assert: key equal to the smallest entry – there is no lower entry
        lower = map.lowerEntry(1);
        assertNull("lowerEntry(1) should be null because there is no smaller key", lower);

        // Act & Assert: key smaller than any entry – should return null
        lower = map.lowerEntry(0);
        assertNull("lowerEntry(0) should be null because map has no keys < 0", lower);

        // Act & Assert: null key – the implementation treats null as the highest possible key,
        // so the lower entry should be the greatest existing entry (key 7)
        lower = map.lowerEntry(null);
        assertNotNull("lowerEntry(null) should not be null (null‑safe behavior)", lower);
        assertEquals(Integer.valueOf(7), lower.getKey());
        assertEquals("seven", lower.getValue());
    }
}
