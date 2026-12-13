package com.cedarsoftware.util;

import org.junit.Test;
import java.util.concurrent.ConcurrentHashMap;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_getOrDefault_14_STest {

    @Test
    public void testGetOrDefault() {
        // -----------------------------------------------------------------
        // Use an anonymous concrete subclass of the abstract implementation.
        // The protected constructor of AbstractConcurrentNullSafeMap accepts a
        // ConcurrentMap that will be used internally.  By supplying a
        // ConcurrentHashMap we obtain a fully‑functional map without needing
        // any external concrete class.
        // -----------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) { };

        // 1. Normal key present
        map.put("present", 42);
        // 2. Normal key absent
        String absentKey = "absent";

        // ---------------------------------------------------------------
        // Act & Assert
        // ---------------------------------------------------------------
        // Existing key returns its associated value
        assertThat(map.getOrDefault("present", 99), is(42));

        // Missing key returns the supplied default value
        assertThat(map.getOrDefault(absentKey, 99), is(99));

        // Default value may be null and is returned when key is missing
        assertThat(map.getOrDefault("anotherMissing", null), nullValue());

        // Null keys are supported – put a null key and retrieve it
        map.put(null, 7);
        assertThat(map.getOrDefault(null, 0), is(7));

        // After removing the null key, the default is returned again
        map.remove(null);
        assertThat(map.getOrDefault(null, 0), is(0));
    }
}
