package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class Converter_convertToAtomicBoolean_42_STest {

    @Test
    public void testConvertToAtomicBoolean() {
        // Convert from Boolean true
        AtomicBoolean fromBoolean = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull("Conversion from Boolean.TRUE should not be null", fromBoolean);
        assertTrue("AtomicBoolean value should be true for Boolean.TRUE", fromBoolean.get());

        // Convert from String "false"
        AtomicBoolean fromString = Converter.convertToAtomicBoolean("false");
        assertNotNull("Conversion from \"false\" should not be null", fromString);
        assertFalse("AtomicBoolean value should be false for string \"false\"", fromString.get());

        // Convert from numeric 1 (truthy)
        AtomicBoolean fromNumber = Converter.convertToAtomicBoolean(1);
        assertNotNull("Conversion from numeric 1 should not be null", fromNumber);
        assertTrue("AtomicBoolean value should be true for numeric 1", fromNumber.get());

        // Convert from null (should return null)
        AtomicBoolean fromNull = Converter.convertToAtomicBoolean(null);
        assertNull("Conversion from null should return null", fromNull);

        // Convert from an existing AtomicBoolean (should preserve the boolean value)
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean fromAtomic = Converter.convertToAtomicBoolean(original);
        assertNotNull("Conversion from an AtomicBoolean should not be null", fromAtomic);
        // The implementation creates a new instance, so we verify the logical value rather than identity.
        assertEquals("Converted AtomicBoolean should have the same boolean value as the original",
                     original.get(), fromAtomic.get());
    }
}
