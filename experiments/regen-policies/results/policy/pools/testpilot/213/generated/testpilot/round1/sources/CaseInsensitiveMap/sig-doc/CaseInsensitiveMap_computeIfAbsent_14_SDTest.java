package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.function.Function;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfAbsent(Object, java.util.function.Function)}.
 */
public class CaseInsensitiveMap_computeIfAbsent_14_SDTest {

    @Test
    public void testComputeIfAbsent() {
        // Create a case‑insensitive map and pre‑populate it with a mixed‑case key.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // --------------------------------------------------------------------
        // 1. Verify that computeIfAbsent does NOT invoke the mapping function
        //    when the key (in a different case) is already present.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> existingKeyFunction = (Function<String, Integer>) Mockito.mock(Function.class);
        Mockito.when(existingKeyFunction.apply(Mockito.anyString())).thenReturn(99); // should never be used

        Integer resultExisting = map.computeIfAbsent("kEy", existingKeyFunction);
        assertEquals("Existing key should return the stored value", Integer.valueOf(1), resultExisting);
        // mapping function must not have been called
        Mockito.verify(existingKeyFunction, Mockito.never()).apply(Mockito.anyString());

        // --------------------------------------------------------------------
        // 2. Verify that computeIfAbsent invokes the mapping function for a missing key,
        //    that the original key (preserving case) is passed to the function,
        //    and that the returned value is stored in the map.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> newKeyFunction = (Function<String, Integer>) Mockito.mock(Function.class);
        Mockito.when(newKeyFunction.apply(Mockito.anyString())).thenReturn(42);

        Integer resultNew = map.computeIfAbsent("NeWKeY", newKeyFunction);
        assertEquals("New key should return the value produced by the mapping function", Integer.valueOf(42), resultNew);

        // Capture the argument passed to the mapping function.
        ArgumentCaptor<String> argCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(newKeyFunction, Mockito.times(1)).apply(argCaptor.capture());
        assertEquals("Mapping function must receive the original key (case preserved)",
                "NeWKeY", argCaptor.getValue());

        // The newly computed entry must be retrievable case‑insensitively.
        assertEquals("Stored value must be accessible with a different case",
                Integer.valueOf(42), map.get("newkey"));
    }
}
