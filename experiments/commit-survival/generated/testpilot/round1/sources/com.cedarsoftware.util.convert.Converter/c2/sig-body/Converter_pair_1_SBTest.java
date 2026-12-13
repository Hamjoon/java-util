package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.AbstractMap;

public class Converter_pair_1_SBTest {

    @Test
    public void testPair() {
        // Create a pair entry using the static method
        Map.Entry<Class<?>, Class<?>> entry = Converter.pair(String.class, Integer.class);

        // Verify that the entry is not null
        assertNotNull("The returned entry should not be null", entry);

        // Verify that the key and value are exactly the classes we passed in
        assertEquals("Key should be String.class", String.class, entry.getKey());
        assertEquals("Value should be Integer.class", Integer.class, entry.getValue());

        // Verify that the entry is an instance of SimpleImmutableEntry (immutable)
        assertTrue("Entry should be an instance of SimpleImmutableEntry",
                entry instanceof AbstractMap.SimpleImmutableEntry);

        // Attempt to modify the entry – should throw UnsupportedOperationException
        try {
            entry.setValue(Double.class);
            fail("Calling setValue on SimpleImmutableEntry should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }
    }
}
