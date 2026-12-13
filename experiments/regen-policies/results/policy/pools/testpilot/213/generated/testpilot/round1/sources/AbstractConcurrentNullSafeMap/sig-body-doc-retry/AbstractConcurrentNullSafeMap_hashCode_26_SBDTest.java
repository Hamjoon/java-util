package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBDTest {

    @Test
    public void testHashCode() throws Exception {
        // Create a mock of the abstract class that calls real methods where possible
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, String> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Initialise the internal map that AbstractConcurrentNullSafeMap uses.
        // The field name in the current implementation is "internalMap".
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new ConcurrentHashMap<String, String>());

        // Populate the map with a mixture of null / non‑null keys and values
        map.put("key1", "value1");
        map.put(null, "value2");
        map.put("key3", null);
        map.put(null, null); // overwrites the previous null‑key entry with a null value

        // Compute the expected hash code according to the contract:
        // sum of (keyHash ^ valueHash) for each entry, where null contributes 0
        int expected = 0;
        Set<Map.Entry<String, String>> entries = map.entrySet();
        for (Map.Entry<String, String> e : entries) {
            int keyHash = (e.getKey() == null) ? 0 : e.getKey().hashCode();
            int valueHash = (e.getValue() == null) ? 0 : e.getValue().hashCode();
            expected += keyHash ^ valueHash;
        }

        // Verify that the real hashCode implementation produces the same result
        int actual = map.hashCode();
        assertThat(actual, is(expected));
    }
}
