package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_10_SBTest {

    @Test
    public void testAddConversion() {
        // Ensure a clean state before the test runs.
        // USER_DB is package‑private static, so we can access it directly.
        LRUCache<?, ?> cache = Converter.USER_DB;
        cache.clear();

        // Create two mock Convert instances.
        @SuppressWarnings("unchecked")
        Convert<Object> conv1 = Mockito.mock(Convert.class);
        @SuppressWarnings("unchecked")
        Convert<Object> conv2 = Mockito.mock(Convert.class);
        @SuppressWarnings("unchecked")
        Convert<Object> conv3 = Mockito.mock(Convert.class);

        // 1. Add a conversion for primitive int → primitive int.
        //    The method should convert both to their wrapper types (Integer.class).
        Convert<?> previous = Converter.addConversion(int.class, int.class, conv1);
        assertNull("First insertion should return null (no previous conversion)", previous);

        // 2. Adding another conversion for the same logical types (using wrapper classes)
        //    must return the previously stored conversion (conv1).
        previous = Converter.addConversion(Integer.class, Integer.class, conv2);
        assertSame("Second insertion with same logical types should return the first conversion",
                conv1, previous);

        // 3. Adding a conversion for a different source/target pair should not interfere
        //    with the existing entry and must return null.
        previous = Converter.addConversion(String.class, String.class, conv3);
        assertNull("Insertion for a different pair should return null", previous);

        // 4. Verify that the cache now holds the expected mappings.
        //    The key is the wrapper pair (Integer, Integer) for the first two insertions.
        //    Since the cache implementation is not exposed, we simply check that a
        //    subsequent addConversion returns the most recent conversion for that pair.
        previous = Converter.addConversion(Integer.class, Integer.class, conv3);
        assertSame("After overwriting, the most recent conversion should be returned",
                conv2, previous);
    }
}
