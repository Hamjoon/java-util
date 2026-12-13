package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#merge(Object, Object, BiFunction)}.
 */
public class CaseInsensitiveMap_merge_17_SDTest {

    @Test
    public void testMerge() {
        // Create a case‑insensitive map with String keys and Integer values.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // --------------------------------------------------------------------
        // 1. Merge when the key is absent – the supplied value should be stored
        //    and returned unchanged.
        // --------------------------------------------------------------------
        Integer absentResult = map.merge("Foo", 10, (oldVal, newVal) -> oldVal + newVal);
        assertEquals(Integer.valueOf(10), absentResult);
        // Retrieval must be case‑insensitive.
        assertEquals(Integer.valueOf(10), map.get("foo"));
        assertEquals(Integer.valueOf(10), map.get("FOO"));

        // --------------------------------------------------------------------
        // 2. Merge when the key is already present (different case) – the
        //    remapping function should be invoked with the existing and the
        //    new value, and its result stored.
        // --------------------------------------------------------------------
        map.put("Bar", 5); // existing entry with key "Bar"

        // Use a Mockito mock to verify the arguments passed to the remapping function.
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockRemap = (BiFunction<Integer, Integer, Integer>) Mockito.mock(BiFunction.class);
        // Define the mock to multiply the two values.
        Mockito.when(mockRemap.apply(Mockito.anyInt(), Mockito.anyInt()))
               .thenAnswer(invocation -> {
                   Integer oldVal = invocation.getArgument(0);
                   Integer newVal = invocation.getArgument(1);
                   return oldVal * newVal; // simple multiplication
               });

        // Merge using a key that differs only in case.
        Integer presentResult = map.merge("bAr", 3, mockRemap);

        // Verify that the mock was called exactly once with the expected arguments.
        Mockito.verify(mockRemap, Mockito.times(1)).apply(5, 3);

        // The result should be the product of 5 (existing) and 3 (new) = 15.
        assertEquals(Integer.valueOf(15), presentResult);
        // The map must now contain the merged value, accessible with any case.
        assertEquals(Integer.valueOf(15), map.get("BAR"));
        assertEquals(Integer.valueOf(15), map.get("bar"));
    }
}
