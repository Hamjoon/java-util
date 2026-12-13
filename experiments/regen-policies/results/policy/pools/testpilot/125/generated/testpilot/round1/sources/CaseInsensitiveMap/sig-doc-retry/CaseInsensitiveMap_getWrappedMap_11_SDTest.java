package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#getWrappedMap()}.
 */
public class CaseInsensitiveMap_getWrappedMap_11_SDTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and add a couple of entries with different cases
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Foo", 10);
        ciMap.put("bar", 20);

        // Retrieve the underlying wrapped map (cast to a mutable raw map for test purposes)
        @SuppressWarnings("unchecked")
        Map<Object, Object> wrapped = (Map<Object, Object>) ciMap.getWrappedMap();

        // Basic sanity checks
        assertNotNull("Wrapped map should not be null", wrapped);
        assertEquals("Wrapped map should contain the same number of entries as the outer map", 2, wrapped.size());

        // Verify that the keys stored inside the wrapped map are CaseInsensitiveString instances
        for (Object key : wrapped.keySet()) {
            assertThat("Key should be a CaseInsensitiveString",
                    key.getClass().getSimpleName(),
                    Matchers.equalTo("CaseInsensitiveString"));
        }

        // Verify that the values are present
        assertTrue("Wrapped map should contain value 10", wrapped.containsValue(10));
        assertTrue("Wrapped map should contain value 20", wrapped.containsValue(20));

        // -----------------------------------------------------------------
        // Mutate the wrapped map directly and ensure the outer map sees the change.
        // -----------------------------------------------------------------
        try {
            // The internal key type is com.cedarsoftware.util.CaseInsensitiveString.
            Class<?> cisClass = Class.forName("com.cedarsoftware.util.CaseInsensitiveString");
            java.lang.reflect.Constructor<?> ctor = cisClass.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            Object cisKey = ctor.newInstance("Baz");

            // Put a new entry via the wrapped map
            wrapped.put(cisKey, 30);
        } catch (Exception e) {
            fail("Failed to create CaseInsensitiveString via reflection: " + e);
        }

        // The outer map should now be able to retrieve the newly added entry using any case
        assertEquals("Outer map should reflect changes made to the wrapped map",
                Integer.valueOf(30), ciMap.get("baz"));
    }
}
