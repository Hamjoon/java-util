package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

public class CaseInsensitiveMap_forEach_22_SBDTest {

    @Test
    public void testForEach() {
        // Arrange: create a map with both String and non‑String keys
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 10);
        map.put("Beta", 20);
        map.put(100, 30);               // non‑String key

        // Act: capture the entries supplied to the BiConsumer
        List<Object> capturedKeys = new ArrayList<>();
        List<Integer> capturedValues = new ArrayList<>();
        BiConsumer<Object, Integer> consumer = (k, v) -> {
            capturedKeys.add(k);
            capturedValues.add(v);
        };
        map.forEach(consumer);

        // Assert: the original String keys are returned (case preserved)
        // and the non‑String key is also returned unchanged.
        assertThat(capturedKeys, containsInAnyOrder("Alpha", "Beta", 100));
        assertThat(capturedValues, containsInAnyOrder(10, 20, 30));
    }
}
