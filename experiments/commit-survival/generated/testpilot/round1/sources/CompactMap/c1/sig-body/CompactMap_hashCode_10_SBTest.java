package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CompactMap_hashCode_10_SBTest {

    @Test
    public void testHashCode() {
        // ----- EMPTY MAP -----
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty CompactMap should have hashCode 0", 0, empty.hashCode());

        // ----- SINGLE ENTRY -----
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("key", 42);
        int expectedSingle = Objects.hashCode("key") ^ Objects.hashCode(42);
        assertEquals("Single‑entry CompactMap hashCode mismatch", expectedSingle, single.hashCode());

        // ----- MULTIPLE ENTRIES (array backing) -----
        CompactMap<String, Integer> multi = new CompactMap<>();
        multi.put("a", 1);
        multi.put("b", 2);
        int expectedMulti = (Objects.hashCode("a") ^ Objects.hashCode(1))
                          + (Objects.hashCode("b") ^ Objects.hashCode(2));
        assertEquals("Multi‑entry CompactMap hashCode mismatch", expectedMulti, multi.hashCode());

        // ----- MAP BACKING (delegates to underlying Map) -----
        Map<String, Integer> backing = new HashMap<>();
        backing.put("c", 3);
        backing.put("d", 4);
        CompactMap<String, Integer> fromMap = new CompactMap<>(backing);
        assertEquals("CompactMap constructed from a Map should delegate hashCode", backing.hashCode(), fromMap.hashCode());
    }
}
