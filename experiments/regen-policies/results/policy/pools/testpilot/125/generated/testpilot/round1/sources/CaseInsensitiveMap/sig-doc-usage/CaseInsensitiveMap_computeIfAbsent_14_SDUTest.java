package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.Function;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_computeIfAbsent_14_SDUTest {

    @Test
    public void testComputeIfAbsent() {
        // Create the map under test
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // Mock a mapping function
        @SuppressWarnings("unchecked")
        Function<String, Integer> mappingFunction = mock(Function.class);
        when(mappingFunction.apply("Key")).thenReturn(42);

        // First call – key absent, function should be invoked
        Integer result1 = map.computeIfAbsent("Key", mappingFunction);
        assertEquals(Integer.valueOf(42), result1);
        // Verify the function received the original key (case preserved)
        verify(mappingFunction, times(1)).apply("Key");
        // The value must be stored and retrievable case‑insensitively
        assertEquals(Integer.valueOf(42), map.get("key"));
        assertEquals(Integer.valueOf(42), map.get("KEY"));

        // Reset interactions to test the second call
        reset(mappingFunction);

        // Second call – same logical key but different case, function must NOT be invoked
        Integer result2 = map.computeIfAbsent("kEy", mappingFunction);
        assertEquals(Integer.valueOf(42), result2);
        // No interaction with the mapping function this time
        verifyZeroInteractions(mappingFunction);

        // Ensure the map still contains only one entry
        assertEquals(1, map.size());
    }
}
