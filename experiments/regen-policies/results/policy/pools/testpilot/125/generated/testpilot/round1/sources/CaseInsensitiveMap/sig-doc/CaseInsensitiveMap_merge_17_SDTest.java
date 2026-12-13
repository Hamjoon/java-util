package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_merge_17_SDTest {

    @Test
    public void testMerge() {
        // Create a case‑insensitive map and put an initial entry.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "Value1");

        // --------------------------------------------------------------------
        // 1) Merge with an existing key (different case) – the remapping function
        //    must be invoked and the resulting value stored under the original key.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> mergeFn = mock(BiFunction.class);
        when(mergeFn.apply(anyString(), anyString()))
                .thenAnswer(invocation -> {
                    String oldV = invocation.getArgument(0);
                    String newV = invocation.getArgument(1);
                    return oldV + "+" + newV;
                });

        String mergedValue = map.merge("key", "Value2", mergeFn);

        // Verify the function was called exactly once with the expected arguments.
        verify(mergeFn, times(1)).apply("Value1", "Value2");
        // The map should still contain a single entry (case‑insensitive key).
        assertEquals(1, map.size());
        // The stored value must be the result of the remapping function.
        assertEquals("Value1+Value2", mergedValue);
        assertEquals("Value1+Value2", map.get("KEY"));
        assertTrue(map.containsKey("kEy"));

        // --------------------------------------------------------------------
        // 2) Merge with a non‑existent key – the remapping function must NOT be
        //    invoked and the supplied value should be inserted as‑is.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> unusedFn = mock(BiFunction.class);
        // No stubbing needed; we only care that it is never called.

        String newValue = map.merge("Another", "First", unusedFn);

        // The function should never have been invoked.
        verifyNoInteractions(unusedFn);
        // A new entry must have been added.
        assertEquals(2, map.size());
        // The returned value is the value that was supplied.
        assertEquals("First", newValue);
        // Retrieval must be case‑insensitive.
        assertEquals("First", map.get("another"));
        assertTrue(map.containsKey("ANOTHER"));
    }
}
