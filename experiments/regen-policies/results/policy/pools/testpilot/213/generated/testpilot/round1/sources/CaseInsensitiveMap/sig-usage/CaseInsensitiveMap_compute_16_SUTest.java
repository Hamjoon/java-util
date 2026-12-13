package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#compute(Object, java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_compute_16_SUTest {

    @Test
    public void testCompute() {
        // --------------------------------------------------------------------
        // 1. compute on a missing key – the remapping function receives null value
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        Integer resultMissing = map.compute("TeSt", (k, v) -> {
            // key should be exactly the argument we passed (preserve case)
            assertEquals("TeSt", k);
            // because the key is absent, the current value is null
            assertNull(v);
            return 42;
        });

        // compute must return the new value
        assertEquals(Integer.valueOf(42), resultMissing);
        // the map must now contain the entry, case‑insensitively
        assertEquals(Integer.valueOf(42), map.get("test"));
        assertTrue(map.containsKey("TEST"));

        // --------------------------------------------------------------------
        // 2. compute on an existing key with a different case – function sees old value
        // --------------------------------------------------------------------
        map.put("Hello", 5);

        Integer resultExisting = map.compute("HELLO", (k, v) -> {
            assertEquals("HELLO", k);
            assertEquals(Integer.valueOf(5), v);
            // add 3 to the existing value
            return v + 3;
        });

        assertEquals(Integer.valueOf(8), resultExisting);
        // value must be updated and still reachable with any case
        assertEquals(Integer.valueOf(8), map.get("hello"));
        assertEquals(Integer.valueOf(8), map.get("HeLLo"));

        // --------------------------------------------------------------------
        // 3. compute that returns null – entry must be removed
        // --------------------------------------------------------------------
        map.put("RemoveMe", 100);
        Integer resultNull = map.compute("removeme", (k, v) -> null);
        assertNull(resultNull);
        // key must no longer be present (any case)
        assertFalse(map.containsKey("REMOVEme"));
        assertNull(map.get("RemoveMe"));

        // --------------------------------------------------------------------
        // 4. Verify that the BiFunction is invoked with the exact arguments using Mockito
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> mockFn = Mockito.mock(BiFunction.class);
        // When called with key "Key" and a null current value, return 1
        Mockito.when(mockFn.apply(Mockito.eq("Key"), Mockito.isNull())).thenReturn(1);

        Integer resultMock = map.compute("Key", mockFn);
        assertEquals(Integer.valueOf(1), resultMock);
        // Verify the interaction
        Mockito.verify(mockFn, Mockito.times(1)).apply("Key", null);
        // The map must now contain the new entry
        assertEquals(Integer.valueOf(1), map.get("key"));
    }
}
