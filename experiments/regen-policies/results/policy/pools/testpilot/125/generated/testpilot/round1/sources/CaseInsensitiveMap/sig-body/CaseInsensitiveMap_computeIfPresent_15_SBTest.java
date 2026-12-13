package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_computeIfPresent_15_SBTest {

    @Test
    public void testComputeIfPresent() {
        // --------------------------------------------------------------------
        // 1) Verify that a present key (ignoring case) triggers the remapping
        //    function and updates the map with the new value.
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);                     // original entry, mixed case

        BiFunction<String, Integer, Integer> incByTen = (k, v) -> v + 10;
        Integer newValue = map.computeIfPresent("kEy", incByTen); // different case

        assertEquals("computeIfPresent should return the new value", Integer.valueOf(11), newValue);
        // The underlying entry must have been updated; any case works for get().
        assertEquals("Map should contain the updated value for the original key",
                Integer.valueOf(11), map.get("KEY"));

        // --------------------------------------------------------------------
        // 2) Verify that a missing key does NOT invoke the remapping function
        //    and returns null.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> mockBiFunction = mock(BiFunction.class);

        Integer missingResult = map.computeIfPresent("AbsentKey", mockBiFunction);

        assertNull("computeIfPresent should return null when the key is absent", missingResult);
        // The mock must have zero interactions because the function should never be called.
        verifyZeroInteractions(mockBiFunction);
    }
}
