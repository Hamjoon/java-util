package com.cedarsoftware.util;

import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_compute_20_SBTest {

    @Test
    public void testCompute() {
        // Create a concrete instance of the abstract class, supplying a backing ConcurrentMap
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {};

        // 1. compute with a null key – the function should receive a null key and a null old value
        String nullKeyResult = map.compute(null, (k, v) -> {
            assertThat(k, nullValue());
            assertThat(v, nullValue());
            return "nullKeyValue";
        });
        assertThat(nullKeyResult, is("nullKeyValue"));
        assertTrue(map.containsKey(null));
        assertThat(map.get(null), is("nullKeyValue"));

        // 2. compute on a missing key – the function receives null as the old value
        final String[] capturedOldValue = new String[1];
        String firstResult = map.compute("a", (k, v) -> {
            capturedOldValue[0] = v;          // should be null
            return "first";
        });
        assertThat(firstResult, is("first"));
        assertThat(capturedOldValue[0], nullValue());
        assertThat(map.get("a"), is("first"));

        // 3. compute on an existing key – the function receives the current value
        final String[] capturedKey = new String[1];
        final String[] capturedValue = new String[1];
        String updatedResult = map.compute("a", (k, v) -> {
            capturedKey[0] = k;
            capturedValue[0] = v;
            return v + "X";
        });
        assertThat(updatedResult, is("firstX"));
        assertThat(capturedKey[0], is("a"));
        assertThat(capturedValue[0], is("first"));
        assertThat(map.get("a"), is("firstX"));

        // 4. compute that returns null – the entry must be removed
        String removalResult = map.compute("a", (k, v) -> null);
        assertThat(removalResult, nullValue());
        assertFalse(map.containsKey("a"));

        // 5. compute on an absent key where the remapping function returns null – map stays unchanged
        String absentResult = map.compute("b", (k, v) -> null);
        assertThat(absentResult, nullValue());
        assertFalse(map.containsKey("b"));
    }
}
