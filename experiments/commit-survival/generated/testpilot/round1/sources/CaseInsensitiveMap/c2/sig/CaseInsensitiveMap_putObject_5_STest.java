package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putObject_5_STest {

    @Test
    public void testPutObject() {
        // Create a fresh map
        CaseInsensitiveMap map = new CaseInsensitiveMap();

        // 1. Put a String key with mixed case and verify retrieval with a different case
        Object firstReturn = map.putObject("FooBar", "first");
        assertNull("First insertion should return null (no previous value)", firstReturn);
        assertEquals("first", map.get("foobar"));
        assertEquals("first", map.get("FOOBAR"));
        assertEquals("first", map.get("FoObAr"));

        // 2. Put another value with a key that differs only by case and verify the returned previous value
        Object secondReturn = map.putObject("FOObAr", "second");
        assertEquals("first", secondReturn);
        assertEquals("second", map.get("foobar"));

        // 3. Verify that non‑String keys are stored and retrieved unchanged
        Integer intKey = 42;
        Object thirdReturn = map.putObject(intKey, "answer");
        assertNull(thirdReturn);
        assertEquals("answer", map.get(42));
        assertEquals("answer", map.get(intKey));

        // 4. Ensure that a null key is handled (the implementation treats null as a normal key)
        Object nullPrev = map.putObject(null, "nullValue");
        assertNull(nullPrev);
        assertEquals("nullValue", map.get(null));

        // 5. Overwrite the null key and verify the previous value is returned
        Object nullPrev2 = map.putObject(null, "newNullValue");
        assertEquals("nullValue", nullPrev2);
        assertEquals("newNullValue", map.get(null));
    }
}
