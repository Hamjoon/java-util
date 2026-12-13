package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#compute(Object, java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_compute_16_SDUTest {

    @Test
    public void testCompute() {
        // Create a fresh map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // ------------------------------------------------------------
        // 1. compute on a missing key – the remapping function receives null
        //    and should receive the original key (preserving case).
        // ------------------------------------------------------------
        Integer firstResult = map.compute("TeSt", (k, v) -> {
            assertNull("Existing value should be null for absent key", v);
            assertEquals("Key passed to function must retain original case", "TeSt", k);
            return 10;
        });
        assertEquals(Integer.valueOf(10), firstResult);
        // The map must now contain the entry, accessible case‑insensitively.
        assertEquals(Integer.valueOf(10), map.get("test"));
        assertTrue(map.containsKey("TEST"));

        // ------------------------------------------------------------
        // 2. compute on an existing key – the function receives the current value.
        // ------------------------------------------------------------
        Integer secondResult = map.compute("test", (k, v) -> {
            assertEquals("Existing value should be the one previously stored", Integer.valueOf(10), v);
            // The key argument reflects the exact key used in the call.
            assertEquals("Key argument must be the call‑site key", "test", k);
            return v + 5;
        });
        assertEquals(Integer.valueOf(15), secondResult);
        assertEquals(Integer.valueOf(15), map.get("TEST"));

        // ------------------------------------------------------------
        // 3. Verify that the original key (with its case) is passed to a mocked
        //    BiFunction when the key differs only by case from an existing entry.
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> mockFn = Mockito.mock(BiFunction.class);
        Mockito.when(mockFn.apply(Mockito.eq("Another"), Mockito.isNull()))
               .thenReturn(1);
        Integer thirdResult = map.compute("Another", mockFn);
        assertEquals(Integer.valueOf(1), thirdResult);
        // Verify that the mock received exactly the original key and a null value.
        Mockito.verify(mockFn).apply("Another", null);

        // ------------------------------------------------------------
        // 4. Passing a null remapping function must throw NPE (as per Map contract).
        // ------------------------------------------------------------
        try {
            map.compute("foo", null);
            fail("Expected NullPointerException when remappingFunction is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
