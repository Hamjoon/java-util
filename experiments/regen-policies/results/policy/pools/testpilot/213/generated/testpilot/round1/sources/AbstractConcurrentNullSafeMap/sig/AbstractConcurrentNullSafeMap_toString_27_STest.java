package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_STest {

    /**
     * Concrete implementation of the abstract class that supplies a backing {@link ConcurrentHashMap}.
     */
    private static class ConcreteMap extends AbstractConcurrentNullSafeMap<String, String> {
        @Override
        protected ConcurrentMap<String, String> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testToString() {
        ConcreteMap map = new ConcreteMap();

        // Populate the map with normal, null‑key and null‑value entries.
        map.put("a", "1");
        map.put(null, "nullKey");
        map.put("nullValue", null);

        // Invoke toString – it must not throw and must contain a representation of all entries.
        String result = map.toString();

        // Verify the general format and that each entry appears (order is not guaranteed).
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("a=1"),
                Matchers.containsString("null=nullKey"),
                Matchers.containsString("nullValue=null")
        ));
    }
}
