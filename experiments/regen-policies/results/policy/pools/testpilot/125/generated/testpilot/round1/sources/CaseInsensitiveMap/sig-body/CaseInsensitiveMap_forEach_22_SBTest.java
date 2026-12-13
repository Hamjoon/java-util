package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMap_forEach_22_SBTest {

    @Test
    public void testForEach() {
        // Create a CaseInsensitiveMap and populate it with keys that differ only by case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 10);
        map.put("keytwo", 20);
        map.put("KEYTHREE", 30);

        // Capture the entries supplied to the BiConsumer
        Map<String, Integer> captured = new HashMap<>();
        BiConsumer<String, Integer> collector = captured::put;

        // Invoke forEach – the implementation should unwrap the internal
        // CaseInsensitiveString keys and pass the original keys to the consumer
        map.forEach(collector);

        // Verify that all original keys (with their original case) are present
        assertThat(captured.keySet(), containsInAnyOrder("KeyOne", "keytwo", "KEYTHREE"));
        assertThat(captured.get("KeyOne"), is(10));
        assertThat(captured.get("keytwo"), is(20));
        assertThat(captured.get("KEYTHREE"), is(30));

        // Additionally ensure that the map still behaves case‑insensitively for look‑ups
        assertEquals(Integer.valueOf(10), map.get("keyone"));
        assertEquals(Integer.valueOf(20), map.get("KEYTWO"));
        assertEquals(Integer.valueOf(30), map.get("keythree"));
    }
}
