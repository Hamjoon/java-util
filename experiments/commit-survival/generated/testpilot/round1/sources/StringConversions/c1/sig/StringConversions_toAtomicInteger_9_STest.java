package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toAtomicInteger(Object, Converter)}.
 */
public class StringConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Convert from a numeric String
        AtomicInteger fromString = StringConversions.toAtomicInteger("123", null);
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match the numeric String", 123, fromString.get());

        // 2. Convert from an Integer instance
        AtomicInteger fromInteger = StringConversions.toAtomicInteger(456, null);
        assertNotNull("Conversion from Integer should not be null", fromInteger);
        assertEquals("AtomicInteger value should match the Integer input", 456, fromInteger.get());

        // 3. Null input should yield null result
        assertNull("Conversion of null should return null", StringConversions.toAtomicInteger(null, null));

        // 4. Invalid numeric String should throw NumberFormatException
        try {
            StringConversions.toAtomicInteger("notANumber", null);
            fail("Expected NumberFormatException for non‑numeric String");
        } catch (NumberFormatException ignored) {
            // Expected path
        }

        // 5. Use a mocked Converter for a custom type
        class CustomType {}
        CustomType custom = new CustomType();

        Converter mockConverter = Mockito.mock(Converter.class);
        // When the mock is asked to convert the custom object to Integer, return 7
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(7);

        AtomicInteger fromCustom = StringConversions.toAtomicInteger(custom, mockConverter);
        assertNotNull("Conversion via mock Converter should not be null", fromCustom);
        assertEquals("AtomicInteger value should reflect the mock Converter's result", 7, fromCustom.get());
    }
}
