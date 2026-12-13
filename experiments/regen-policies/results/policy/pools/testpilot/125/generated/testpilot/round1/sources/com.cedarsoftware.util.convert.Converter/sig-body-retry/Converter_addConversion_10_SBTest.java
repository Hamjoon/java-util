package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_10_SBTest {

    @Test
    public void testAddConversion() throws Exception {
        // --------------------------------------------------------------------
        // 1. Reset the internal USER_DB cache (private static field) via reflection.
        // --------------------------------------------------------------------
        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        LRUCache<?, ?> cache = (LRUCache<?, ?>) userDbField.get(null);
        cache.clear();

        // --------------------------------------------------------------------
        // 2. Create a Converter instance (addConversion is an instance method).
        // --------------------------------------------------------------------
        Converter converter = new Converter();

        // --------------------------------------------------------------------
        // 3. Create three mock Convert instances.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<Object> conv1 = Mockito.mock(Convert.class);
        @SuppressWarnings("unchecked")
        Convert<Object> conv2 = Mockito.mock(Convert.class);
        @SuppressWarnings("unchecked")
        Convert<Object> conv3 = Mockito.mock(Convert.class);

        // --------------------------------------------------------------------
        // 4. Add a conversion for primitive int → primitive int.
        //    The method should treat both as their wrapper type (Integer.class).
        // --------------------------------------------------------------------
        Convert<?> previous = converter.addConversion(int.class, int.class, conv1);
        assertNull("First insertion should return null (no previous conversion)", previous);

        // --------------------------------------------------------------------
        // 5. Adding another conversion for the same logical types (using wrapper classes)
        //    must return the previously stored conversion (conv1).
        // --------------------------------------------------------------------
        previous = converter.addConversion(Integer.class, Integer.class, conv2);
        assertSame("Second insertion with same logical types should return the first conversion",
                conv1, previous);

        // --------------------------------------------------------------------
        // 6. Adding a conversion for a different source/target pair should not interfere
        //    with the existing entry and must return null.
        // --------------------------------------------------------------------
        previous = converter.addConversion(String.class, String.class, conv3);
        assertNull("Insertion for a different pair should return null", previous);

        // --------------------------------------------------------------------
        // 7. Verify that the cache now holds the expected mappings.
        //    Adding again for Integer → Integer should return the most recent conversion (conv2).
        // --------------------------------------------------------------------
        previous = converter.addConversion(Integer.class, Integer.class, conv3);
        assertSame("After overwriting, the most recent conversion should be returned",
                conv2, previous);
    }
}
