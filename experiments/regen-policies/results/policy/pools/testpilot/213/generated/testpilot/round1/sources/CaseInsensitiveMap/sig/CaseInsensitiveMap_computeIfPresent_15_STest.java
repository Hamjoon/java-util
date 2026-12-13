package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.function.BiFunction;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfPresent(Object, java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_computeIfPresent_15_STest {

    @Test
    public void testComputeIfPresent() {
        // -----------------------------------------------------------------
        // 1. When the key is present the remapping function must be invoked
        //    and its result stored under the *same* logical key (case‑insensitive).
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);                     // original case

        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> presentFn = (BiFunction<String, Integer, Integer>) Mockito.mock(BiFunction.class);
        Mockito.when(presentFn.apply(Mockito.anyString(), Mockito.eq(1))).thenReturn(2);

        Integer presentResult = map.computeIfPresent("kEy", presentFn); // different case

        // The function should have been called exactly once.
        Mockito.verify(presentFn, Mockito.times(1)).apply(Mockito.anyString(), Mockito.eq(1));

        // The returned value must be the function's result.
        assertEquals(Integer.valueOf(2), presentResult);

        // The map must now contain the new value, accessible with any case.
        assertEquals(Integer.valueOf(2), map.get("KEY"));
        assertEquals(Integer.valueOf(2), map.get("key"));
        assertEquals(Integer.valueOf(2), map.get("KeY"));

        // -----------------------------------------------------------------
        // 2. When the key is absent the remapping function must NOT be invoked
        //    and the method must return null.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> absentFn = (BiFunction<String, Integer, Integer>) Mockito.mock(BiFunction.class);

        Integer absentResult = map.computeIfPresent("missing", absentFn);

        // Function must never be called.
        Mockito.verify(absentFn, Mockito.never()).apply(Mockito.anyString(), Mockito.any());

        // Result must be null and the map unchanged.
        assertNull(absentResult);
        assertEquals(1, map.size()); // only the original logical key remains
        assertEquals(Integer.valueOf(2), map.get("key")); // value unchanged from previous step
    }
}
