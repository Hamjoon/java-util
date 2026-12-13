package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfPresent(Object, java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_computeIfPresent_15_STest {

    @Test
    public void testComputeIfPresent() {
        // --------------------------------------------------------------------
        // 1. Verify that the remapping function is applied when the key is present
        //    (case‑insensitively) and that the map is updated with the new value.
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value");                     // original entry (mixed case)

        // Use a simple lambda that upper‑cases the existing value.
        String newValue = map.computeIfPresent("kEy", (k, v) -> v.toUpperCase());

        assertEquals("VALUE", newValue);            // function result
        assertEquals("VALUE", map.get("KEY"));      // map reflects the new value
        assertEquals("VALUE", map.get("key"));      // case‑insensitivity holds

        // --------------------------------------------------------------------
        // 2. Verify that when the key is absent the remapping function is NOT
        //    invoked and the method returns null.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> mockFunction = Mockito.mock(BiFunction.class);

        String absentResult = map.computeIfPresent("missing", mockFunction);

        assertNull(absentResult);                   // no mapping, so null is returned
        // The mock must never have been called because the key does not exist.
        Mockito.verify(mockFunction, Mockito.never())
               .apply(Mockito.anyString(), Mockito.anyString());

        // Ensure the map still contains only the original entry (now with the updated value).
        assertEquals(1, map.size());
        assertEquals("VALUE", map.get("Key"));
    }
}
