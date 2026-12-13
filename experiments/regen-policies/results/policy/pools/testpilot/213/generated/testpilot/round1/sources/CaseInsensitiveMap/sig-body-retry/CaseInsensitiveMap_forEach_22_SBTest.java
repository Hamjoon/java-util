package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Tests the {@code forEach(BiConsumer<? super K, ? super V>)} implementation of
 * {@link CaseInsensitiveMap}. The test verifies that:
 * <ul>
 *   <li>All entries are visited exactly once.</li>
 *   <li>The keys supplied to the consumer are the original (non‑wrapped) keys.</li>
 * </ul>
 */
public class CaseInsensitiveMap_forEach_22_SBTest {

    @Test
    public void testForEach() {
        // Arrange: create a map with a few distinct keys (different cases)
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("THREE", 3);

        // Act: collect keys and values supplied to the BiConsumer
        List<String> observedKeys = new ArrayList<>();
        List<Integer> observedValues = new ArrayList<>();

        BiConsumer<String, Integer> collector = (k, v) -> {
            observedKeys.add(k);
            observedValues.add(v);
        };
        map.forEach(collector);

        // Assert: all entries are present (order is not guaranteed)
        assertThat(observedKeys, Matchers.containsInAnyOrder("One", "Two", "THREE"));
        assertThat(observedValues, Matchers.containsInAnyOrder(1, 2, 3));

        // Additionally ensure that none of the keys are the internal wrapper type
        for (String key : observedKeys) {
            assertFalse("Key should not be a CaseInsensitiveString wrapper",
                    key.getClass().equals(CaseInsensitiveMap.CaseInsensitiveString.class));
        }
    }
}
