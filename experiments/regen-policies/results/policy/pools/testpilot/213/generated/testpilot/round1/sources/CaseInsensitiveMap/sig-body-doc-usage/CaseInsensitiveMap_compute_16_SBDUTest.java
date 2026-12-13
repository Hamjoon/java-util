package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_compute_16_SBDUTest {

    @Test
    public void testCompute() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 5);

        // 1️⃣ Compute with a different case – the BiFunction must receive the original key
        Integer result1 = map.compute("kEy", (k, v) -> {
            assertEquals("kEy", k);                     // original key preserved
            assertEquals(Integer.valueOf(5), v);        // existing value found case‑insensitively
            return v + 1;                               // increment
        });
        assertEquals(Integer.valueOf(6), result1);
        // The stored value is updated and can be retrieved with any case
        assertEquals(Integer.valueOf(6), map.get("KEY"));
        assertEquals(Integer.valueOf(6), map.get("key"));

        // 2️⃣ Compute where the existing value is null
        map.put("NullKey", null);
        Integer result2 = map.compute("nullkey", (k, v) -> {
            assertEquals("nullkey", k);
            assertNull(v);                               // value is null
            return 10;                                   // replace null with 10
        });
        assertEquals(Integer.valueOf(10), result2);
        assertEquals(Integer.valueOf(10), map.get("NULLKEY"));

        // 3️⃣ Compute for a key that is not present – BiFunction receives null as the value
        Integer result3 = map.compute("Absent", (k, v) -> {
            assertEquals("Absent", k);
            assertNull(v);                               // no previous mapping
            return 42;                                   // create new mapping
        });
        assertEquals(Integer.valueOf(42), result3);
        assertEquals(Integer.valueOf(42), map.get("absent"));
    }
}
