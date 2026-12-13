package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_merge_17_SBUTest {

    @Test
    public void testMerge() {
        // --- basic merge with existing key (case‑insensitive) ---
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);

        // merge using a different case for the key; should sum 1 + 2 = 3
        Integer mergedValue = map.merge("FOO", 2, Integer::sum);
        assertEquals(Integer.valueOf(3), mergedValue);
        // the stored value must be reachable via any case variation
        assertEquals(Integer.valueOf(3), map.get("foo"));
        assertEquals(Integer.valueOf(3), map.get("FOO"));

        // --- merge with a key that is not present ---
        Integer absentMerge = map.merge("Bar", 5, Integer::sum);
        assertEquals(Integer.valueOf(5), absentMerge);
        assertEquals(Integer.valueOf(5), map.get("bar"));
        assertTrue(map.containsKey("BAR"));

        // --- verify that the remapping function is NOT invoked when the key is absent ---
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockFn = Mockito.mock(BiFunction.class);
        // When the function is called it would return 0, but it should never be called.
        Mockito.when(mockFn.apply(Mockito.anyInt(), Mockito.anyInt())).thenReturn(0);

        Integer resultWithoutFnCall = map.merge("Baz", 10, mockFn);
        assertEquals(Integer.valueOf(10), resultWithoutFnCall);
        // Ensure the mock function was never applied because the key was absent.
        Mockito.verify(mockFn, Mockito.never()).apply(Mockito.anyInt(), Mockito.anyInt());

        // --- final state checks ---
        // After the three distinct keys (Foo, Bar, Baz) the map should contain exactly three entries.
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(10), map.get("baz"));
    }
}
