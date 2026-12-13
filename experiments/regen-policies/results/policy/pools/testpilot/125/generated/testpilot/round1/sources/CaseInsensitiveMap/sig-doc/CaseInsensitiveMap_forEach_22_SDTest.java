package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code forEach(BiConsumer<? super K, ? super V>)} method of {@link CaseInsensitiveMap}.
 */
public class CaseInsensitiveMap_forEach_22_SDTest {

    @Test
    public void testForEach() {
        // Arrange – create a map with keys that differ only by case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);
        map.put("KEYTHREE", 3);

        // Act – collect the keys and values supplied to the BiConsumer
        List<String> observedKeys = new ArrayList<>();
        List<Integer> observedValues = new ArrayList<>();

        map.forEach((k, v) -> {
            observedKeys.add(k);
            observedValues.add(v);
        });

        // Assert – the original key strings (with original case) are passed to the consumer
        assertThat(observedKeys, Matchers.containsInAnyOrder("KeyOne", "keyTwo", "KEYTHREE"));
        assertThat(observedValues, Matchers.containsInAnyOrder(1, 2, 3));

        // Additional sanity checks – the map is still case‑insensitive for look‑ups
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(2), map.get("KEYTWO"));
        assertEquals(Integer.valueOf(3), map.get("keythree"));

        // Verify that a null action results in a NullPointerException
        try {
            map.forEach(null);
            fail("Expected NullPointerException when action is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
