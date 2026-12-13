package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link SealableMap}.
 * The method simply delegates to the underlying {@code Map#equals(Object)}.
 */
public class SealableMap_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Prepare a regular map with some entries
        Map<String, Integer> regularMap = new HashMap<>();
        regularMap.put("one", 1);
        regularMap.put("two", 2);

        // Create a SealableMap and populate it with the same entries
        // SealableMap is not generic, so we use the raw type.
        SealableMap sealableMap = new SealableMap();
        sealableMap.putAll(regularMap);

        // Equality with a plain map having the same content should be true
        assertTrue("SealableMap should be equal to a regular Map with identical entries",
                sealableMap.equals(regularMap));

        // Equality with another SealableMap containing the same entries should be true
        SealableMap anotherSealable = new SealableMap();
        anotherSealable.putAll(regularMap);
        assertTrue("Two SealableMaps with identical entries should be equal",
                sealableMap.equals(anotherSealable));

        // Equality with null must be false
        assertFalse("SealableMap should not be equal to null", sealableMap.equals(null));

        // Equality with an object of a different type must be false
        assertFalse("SealableMap should not be equal to an object of a different type",
                sealableMap.equals("some string"));
    }
}
