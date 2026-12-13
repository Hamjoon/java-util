package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link CompactSet#getConfig()}.
 */
public class CompactSet_getConfig_22_SBDTest {

    @Test
    public void testGetConfig() throws Exception {
        // Create a real CompactSet instance (default constructor is sufficient for the test)
        CompactSet<String> set = new CompactSet<>();

        // Mock the internal CompactMap that backs the CompactSet
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> mockMap = (CompactMap<String, Object>) Mockito.mock(CompactMap.class);

        // Prepare a fake configuration map that the mock will return
        Map<String, Object> underlyingConfig = new LinkedHashMap<>();
        underlyingConfig.put(CompactMap.COMPACT_SIZE, 42);
        underlyingConfig.put(CompactMap.CASE_SENSITIVE, Boolean.TRUE);
        // Use any ordering value that exists in the library; INSERTION is a common one
        underlyingConfig.put(CompactMap.ORDERING, CompactMap.Ordering.INSERTION);

        // Stub the mock to return the prepared configuration
        Mockito.when(mockMap.getConfig()).thenReturn(underlyingConfig);

        // Inject the mock into the CompactSet instance via reflection
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, mockMap);

        // Call the method under test
        Map<String, Object> config = set.getConfig();

        // Verify that the returned map contains exactly the three expected entries
        assertEquals("Config map should contain exactly three entries", 3, config.size());
        assertEquals("COMPACT_SIZE value mismatch", 42, config.get(CompactMap.COMPACT_SIZE));
        assertEquals("CASE_SENSITIVE value mismatch", Boolean.TRUE, config.get(CompactMap.CASE_SENSITIVE));
        assertEquals("ORDERING value mismatch", CompactMap.Ordering.INSERTION, config.get(CompactMap.ORDERING));

        // Verify that the map is unmodifiable
        try {
            config.put("anyKey", "anyValue");
            fail("Expected UnsupportedOperationException when modifying the config map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Additionally, ensure that the map returned is not the same instance as the underlying map
        assertNotSame("Returned config map should be a new unmodifiable map", underlyingConfig, config);
    }
}
