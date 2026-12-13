package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.function.BiFunction;

public class CaseInsensitiveMap_computeIfPresent_15_SBTest {

    @Test
    public void testComputeIfPresent() {
        // Create a map with a mixed‑case key
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("TeSt", "value");

        // Capture the key that the remapping function receives
        final String[] capturedKey = new String[1];

        // Invoke computeIfPresent with a different case – the function should be called,
        // the original key ("TeSt") should be passed to it, and the value should be updated.
        String newValue = map.computeIfPresent("test", (k, v) -> {
            capturedKey[0] = k;          // should be "TeSt"
            return v + "X";              // produce a new value
        });

        // Verify the returned value and the map's new content
        assertEquals("valueX", newValue);
        assertEquals("valueX", map.get("test"));
        assertEquals("TeSt", capturedKey[0]);

        // Reset the capture and test a missing key – the function must NOT be invoked.
        capturedKey[0] = null;
        String absentResult = map.computeIfPresent("absent", (k, v) -> {
            capturedKey[0] = "should not be called";
            return "new";
        });

        // For a non‑present key computeIfPresent returns null and leaves the map unchanged.
        assertNull(absentResult);
        assertNull(capturedKey[0]);
        assertNull(map.get("absent"));
    }
}
