package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_getOrDefault_14_STest {

    @Test
    public void testGetOrDefault() {
        // Arrange – use the concrete implementation provided by the library
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // Normal key present
        map.put("present", 42);
        // Normal key absent
        String absentKey = "absent";

        // Act & Assert
        // 1. Existing key returns its associated value
        assertThat(map.getOrDefault("present", 99), is(42));

        // 2. Missing key returns the supplied default value
        assertThat(map.getOrDefault(absentKey, 99), is(99));

        // 3. Default value may be null and is returned when key is missing
        assertThat(map.getOrDefault("anotherMissing", null), nullValue());

        // 4. Null keys are supported – put a null key and retrieve it
        map.put(null, 7);
        assertThat(map.getOrDefault(null, 0), is(7));

        // 5. After removing the null key, the default is returned again
        map.remove(null);
        assertThat(map.getOrDefault(null, 0), is(0));
    }
}
