package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_merge_17_STest {

    @Test
    public void testMerge() {
        // Create a case‑insensitive map and a mock remapping function
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> remap = mock(BiFunction.class);
        // Define the mock behaviour when it is invoked
        when(remap.apply(5, 7)).thenReturn(42);

        // 1️⃣ Merge when the key is absent – the value should be inserted unchanged
        Integer resultAbsent = map.merge("Key", 10, remap);
        assertEquals("When key is absent, merge should return the supplied value", Integer.valueOf(10), resultAbsent);
        assertThat("Map should now contain the key (case‑insensitive) with the supplied value",
                map.get("key"), is(10));
        // The remapping function must NOT have been called
        verify(remap, never()).apply(anyInt(), anyInt());

        // 2️⃣ Merge when the key is present (different case) – the remapping function should be used
        map.put("key", 5); // existing entry, lower‑case key
        Integer resultPresent = map.merge("KEY", 7, remap);
        assertEquals("When key is present, merge should return the result of the remapping function", Integer.valueOf(42), resultPresent);
        assertThat("Map should now contain the merged value for the same logical key",
                map.get("KeY"), is(42));

        // Verify that the remapping function was called exactly once with the expected arguments
        verify(remap, times(1)).apply(5, 7);
        // No further interactions should have occurred
        verifyNoMoreInteractions(remap);
    }
}
