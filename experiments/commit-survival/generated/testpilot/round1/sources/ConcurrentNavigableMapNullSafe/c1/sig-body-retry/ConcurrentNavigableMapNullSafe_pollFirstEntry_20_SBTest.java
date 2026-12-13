package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests the {@code pollFirstEntry()} method of {@link ConcurrentNavigableMapNullSafe}.
 * The test verifies:
 * <ul>
 *   <li>The first (lowest) entry is returned and removed from the map.</li>
 *   <li>Subsequent calls return the next entry in order.</li>
 *   <li>When the map is empty the method returns {@code null}.</li>
 * </ul>
 */
public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_SBTest {

    @Test
    public void testPollFirstEntry() {
        // Arrange: create a ConcurrentNavigableMapNullSafe backed by a real ConcurrentSkipListMap
        ConcurrentSkipListMap<String, Integer> backing = new ConcurrentSkipListMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);

        // Explicit type arguments are required because the class does not support the diamond operator
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<String, Integer>(backing);

        // Act & Assert: first poll should return the smallest key ("a")
        Map.Entry<String, Integer> first = map.pollFirstEntry();
        assertThat(first, Matchers.notNullValue());
        assertThat(first.getKey(), Matchers.equalTo("a"));
        assertThat(first.getValue(), Matchers.equalTo(1));
        // The entry must have been removed from the map
        assertFalse(map.containsKey("a"));
        assertThat(map.size(), Matchers.equalTo(2));

        // Act & Assert: second poll should return the next key ("b")
        Map.Entry<String, Integer> second = map.pollFirstEntry();
        assertThat(second, Matchers.notNullValue());
        assertThat(second.getKey(), Matchers.equalTo("b"));
        assertThat(second.getValue(), Matchers.equalTo(2));
        assertFalse(map.containsKey("b"));
        assertThat(map.size(), Matchers.equalTo(1));

        // Act & Assert: third poll should return the last key ("c")
        Map.Entry<String, Integer> third = map.pollFirstEntry();
        assertThat(third, Matchers.notNullValue());
        assertThat(third.getKey(), Matchers.equalTo("c"));
        assertThat(third.getValue(), Matchers.equalTo(3));
        assertFalse(map.containsKey("c"));
        assertThat(map.isEmpty(), Matchers.is(true));

        // Act & Assert: polling an empty map must return null
        Map.Entry<String, Integer> empty = map.pollFirstEntry();
        assertThat(empty, Matchers.nullValue());
    }
}
