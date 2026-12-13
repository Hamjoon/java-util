package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMap_forEach_22_SBDUTest {

    @Test
    public void testForEach() {
        // Arrange: create a map with distinct keys that differ in case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("beta", 2);
        map.put("Gamma", 3);

        // Act: collect the entries supplied to the BiConsumer
        List<String> observedKeys = new ArrayList<>();
        List<Integer> observedValues = new ArrayList<>();
        map.forEach((k, v) -> {
            observedKeys.add(k);
            observedValues.add(v);
        });

        // Assert: the forEach supplied the original keys (not the internal case‑insensitive wrapper)
        assertThat(observedKeys, containsInAnyOrder("Alpha", "beta", "Gamma"));
        assertThat(observedValues, containsInAnyOrder(1, 2, 3));

        // Additional sanity check: the map is case‑insensitive for look‑ups
        assertEquals(Integer.valueOf(1), map.get("ALPHA"));
        assertEquals(Integer.valueOf(2), map.get("BETA"));
        assertEquals(Integer.valueOf(3), map.get("gamma"));
    }
}
