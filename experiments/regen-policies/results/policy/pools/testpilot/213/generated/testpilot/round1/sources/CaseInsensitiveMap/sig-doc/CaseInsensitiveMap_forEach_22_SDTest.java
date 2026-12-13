package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code forEach(BiConsumer<? super K, ? super V>)} method of {@link CaseInsensitiveMap}.
 * The test verifies that the {@code BiConsumer} receives the original key strings (preserving case)
 * and that all entries are visited exactly once.
 */
public class CaseInsensitiveMap_forEach_22_SDTest {

    @Test
    public void testForEach() {
        // Arrange: create a case‑insensitive map with mixed‑case keys
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("keytwo", "value2");
        map.put("ANOTHER", "value3");

        // Act: capture the keys and values supplied to the BiConsumer
        List<String> capturedKeys = new ArrayList<>();
        List<String> capturedValues = new ArrayList<>();
        BiConsumer<String, String> collector = (k, v) -> {
            capturedKeys.add(k);
            capturedValues.add(v);
        };
        map.forEach(collector);

        // Assert: the original keys (with original case) are delivered to the consumer
        assertThat("All original keys should be present (order not significant)",
                capturedKeys, Matchers.containsInAnyOrder("KeyOne", "keytwo", "ANOTHER"));
        // Assert: the corresponding values are delivered
        assertThat("All values should be present (order not significant)",
                capturedValues, Matchers.containsInAnyOrder("value1", "value2", "value3"));

        // Additional sanity check: retrieving via a different case still works,
        // but the forEach consumer still reports the original key case.
        assertEquals("value1", map.get("KEYONE"));
        assertEquals("value2", map.get("KEYTWO"));
        assertEquals("value3", map.get("another"));
    }
}
