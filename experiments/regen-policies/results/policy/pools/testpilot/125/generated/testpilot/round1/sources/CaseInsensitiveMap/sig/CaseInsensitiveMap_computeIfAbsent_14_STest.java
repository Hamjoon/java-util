package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfAbsent(Object, java.util.function.Function)}.
 */
public class CaseInsensitiveMap_computeIfAbsent_14_STest {

    @Test
    public void testComputeIfAbsent() {
        // -------------------------------------------------
        // 1. When the key is absent the mapping function should be invoked
        //    and its result stored in the map (case‑insensitively).
        // -------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        @SuppressWarnings("unchecked")
        Function<String, Integer> absentFn = (Function<String, Integer>) Mockito.mock(Function.class);
        Mockito.when(absentFn.apply("TeSt")).thenReturn(2);

        Integer absentResult = map.computeIfAbsent("TeSt", absentFn);
        assertEquals(Integer.valueOf(2), absentResult);
        // The value must be retrievable with any case variation of the key.
        assertEquals(Integer.valueOf(2), map.get("test"));
        assertEquals(Integer.valueOf(2), map.get("TEST"));
        // Mapping function must have been called exactly once with the original key.
        Mockito.verify(absentFn, Mockito.times(1)).apply("TeSt");

        // -------------------------------------------------
        // 2. When the key is already present the mapping function must NOT be invoked
        //    and the existing value must be returned unchanged.
        // -------------------------------------------------
        map.put("Key", 1);

        @SuppressWarnings("unchecked")
        Function<String, Integer> presentFn = (Function<String, Integer>) Mockito.mock(Function.class);
        // No stubbing – if it is called the test will fail.

        Integer presentResult = map.computeIfAbsent("kEy", presentFn);
        assertEquals(Integer.valueOf(1), presentResult);
        // Verify that the function was never called.
        Mockito.verify(presentFn, Mockito.never()).apply(Mockito.anyString());
        // The stored value must still be accessible with any case.
        assertEquals(Integer.valueOf(1), map.get("KEY"));
        assertEquals(Integer.valueOf(1), map.get("key"));
    }
}
