package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_merge_17_SBDUTest {

    @Test
    public void testMerge() {
        // 1. Simple merge when key is absent
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.merge("Player", 10, Integer::sum);
        assertEquals(Integer.valueOf(10), map.get("player")); // case‑insensitive get
        assertEquals(Integer.valueOf(10), map.get("PLAYER"));

        // 2. Merge with existing key using a different case – should sum values
        map.merge("PLAYER", 5, Integer::sum);
        assertEquals(Integer.valueOf(15), map.get("player"));

        // 3. Verify that a custom BiFunction is invoked with the correct arguments
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockRemapper = (BiFunction<Integer, Integer, Integer>) mock(BiFunction.class);
        when(mockRemapper.apply(15, 7)).thenReturn(22);

        map.merge("PlAyEr", 7, mockRemapper);
        verify(mockRemapper, times(1)).apply(15, 7);
        assertEquals(Integer.valueOf(22), map.get("player"));

        // 4. If the remapping function returns null, the entry should be removed
        map.merge("PLAYER", 1, (oldVal, newVal) -> null);
        assertFalse(map.containsKey("player"));
        assertFalse(map.containsKey("PLAYER"));
    }
}
