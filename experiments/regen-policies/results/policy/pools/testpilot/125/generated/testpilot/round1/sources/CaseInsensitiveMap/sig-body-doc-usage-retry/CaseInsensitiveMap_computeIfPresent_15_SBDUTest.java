package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.function.BiFunction;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfPresent(Object, BiFunction)}.
 */
public class CaseInsensitiveMap_computeIfPresent_15_SBDUTest {

    @Test
    public void testComputeIfPresent() {
        // Arrange – a map with a single entry, key in mixed case.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // Act – computeIfPresent with a different‑case key.
        final String[] capturedKey = new String[1]; // to capture the key seen by the remapping function
        Integer newValue = map.computeIfPresent("kEy", (k, v) -> {
            capturedKey[0] = k;          // should be the original key supplied to computeIfPresent
            return v + 10;               // simple transformation
        });

        // Assert – the function was invoked, the original key was passed, and the map was updated.
        assertEquals(Integer.valueOf(11), newValue);
        assertEquals(Integer.valueOf(11), map.get("KEY")); // case‑insensitive lookup works
        assertEquals("kEy", capturedKey[0]);               // original key, not a normalized version

        // Act – computeIfPresent on a missing key; the remapping function must NOT be called.
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> mockFunction = Mockito.mock(BiFunction.class);
        Integer absentResult = map.computeIfPresent("absent", mockFunction);

        // Assert – result is null and the mock function had zero interactions.
        assertNull(absentResult);
        // In newer Mockito versions, verifyZeroInteractions has been replaced by verifyNoInteractions.
        Mockito.verifyNoInteractions(mockFunction);
    }
}
