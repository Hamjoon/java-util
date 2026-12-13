package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SDTest {

    @Test
    public void testToString() {
        // Arrange – create a concrete null‑safe concurrent map and populate it.
        ConcurrentNullSafeHashMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);

        // Act – obtain the string representation.
        String result = map.toString();

        // Assert – the representation must be enclosed in braces,
        // contain each key‑value pair, and separate entries with ", ".
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2"),
                Matchers.containsString(", ")
        ));
    }
}
