package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveMap_putObject_5_STest {

    @Test
    public void testPutObject() {
        // Create a fresh map
        CaseInsensitiveMap map = new CaseInsensitiveMap();

        // 1. Insert a String key with mixed case – expect no previous value (null)
        Object previous = map.putObject("TeStKey", "first");
        assertNull("First insertion should return null", previous);
        // Verify that the value can be retrieved with any case variation
        assertEquals("first", map.get("testkey"));
        assertEquals("first", map.get("TESTKEY"));
        assertEquals("first", map.get("TeStKeY"));

        // 2. Insert the same logical key with a different case – expect the previous value
        Object previous2 = map.putObject("testkey", "second");
        assertEquals("first", previous2);
        // The map should now hold the new value, accessible via any case
        assertEquals("second", map.get("TESTKEY"));
        assertEquals("second", map.get("TeStKeY"));

        // 3. Ensure that a non‑String key is treated normally (case‑insensitivity does not apply)
        Object prevInt = map.putObject(42, "answer");
        assertNull(prevInt);
        assertEquals("answer", map.get(42));

        // Updating the same non‑String key should return the old value
        Object prevInt2 = map.putObject(42, "new answer");
        assertEquals("answer", prevInt2);
        assertEquals("new answer", map.get(42));

        // 4. Verify that a null key is accepted (behaviour of underlying map) and behaves like a normal key
        Object prevNull = map.putObject(null, "nullValue");
        assertNull(prevNull);
        assertEquals("nullValue", map.get(null));

        // Updating the null key should return the previous value
        Object prevNull2 = map.putObject(null, "newNullValue");
        assertEquals("nullValue", prevNull2);
        assertEquals("newNullValue", map.get(null));

        // Final size check – should be 3 distinct logical keys: the case‑insensitive string key, the integer key, and the null key
        assertEquals(3, map.size());
    }
}
