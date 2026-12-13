package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_merge_17_SUTest {

    @Test
    public void testMerge() {
        // ---------- 1. merge on existing key (different case) ----------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 5);                     // initial entry
        map.merge("kEy", 3, Integer::sum);     // should sum 5 + 3 = 8

        assertEquals("Merged value should be 8", Integer.valueOf(8), map.get("KEY"));
        assertEquals("Map should still contain a single entry", 1, map.size());

        // ---------- 2. merge on absent key ----------
        CaseInsensitiveMap<String, Integer> absentMap = new CaseInsensitiveMap<>();
        absentMap.merge("NewKey", 7, Integer::sum); // key not present, value stored as‑is

        assertEquals("Value for newly added key should be 7", Integer.valueOf(7), absentMap.get("newkey"));
        assertTrue("Map should contain the new key (case‑insensitive)", absentMap.containsKey("NEWKEY"));
        assertEquals("Map size should be 1 after adding a new entry", 1, absentMap.size());

        // ---------- 3. merge that returns null (removes the entry) ----------
        CaseInsensitiveMap<String, Integer> removalMap = new CaseInsensitiveMap<>();
        removalMap.put("Remove", 10);

        // Use a Mockito mock to verify the remapping function is invoked with correct arguments
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockRemapper = mock(BiFunction.class);
        when(mockRemapper.apply(10, 5)).thenReturn(null); // returning null should delete the entry

        removalMap.merge("remove", 5, mockRemapper);

        // Verify interaction
        verify(mockRemapper, times(1)).apply(10, 5);
        // Verify removal
        assertFalse("Key should be removed when remapping function returns null", removalMap.containsKey("REMOVE"));
        assertEquals("Map should be empty after removal", 0, removalMap.size());
    }
}
