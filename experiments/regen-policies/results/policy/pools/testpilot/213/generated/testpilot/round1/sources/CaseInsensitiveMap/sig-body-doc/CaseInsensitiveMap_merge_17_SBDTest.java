package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_merge_17_SBDTest {

    @Test
    public void testMerge() {
        // Create a case‑insensitive map and put an initial entry using mixed case.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value1");

        // Define a simple remapping function that concatenates the old and new values.
        BiFunction<String, String, String> concat = (oldVal, newVal) -> oldVal + "+" + newVal;

        // Merge using a different case for the same logical key.
        String mergedResult = map.merge("kEy", "value2", concat);

        // The function should have been applied and the map should now contain the merged value.
        assertEquals("value1+value2", mergedResult);
        assertEquals("value1+value2", map.get("KEY")); // retrieval is case‑insensitive

        // Merge a key that does not yet exist – the remapping function must NOT be invoked.
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> mockRemapper = mock(BiFunction.class);
        when(mockRemapper.apply(anyString(), anyString())).thenReturn("shouldNotBeUsed");

        String newKeyResult = map.merge("anotherKey", "first", mockRemapper);

        // Since the key was absent, the supplied value is stored unchanged.
        assertEquals("first", newKeyResult);
        assertEquals("first", map.get("ANOTHERKEY"));

        // Verify that the mock remapping function was never called for the absent key case.
        verifyZeroInteractions(mockRemapper);
    }
}
