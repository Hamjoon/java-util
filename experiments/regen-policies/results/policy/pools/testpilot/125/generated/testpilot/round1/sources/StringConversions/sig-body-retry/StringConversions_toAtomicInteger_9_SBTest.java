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
public class StringConversions_toAtomicInteger_9_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Simple numeric types
        AtomicInteger fromInt = StringConversions.toAtomicInteger(5, null);
        assertEquals(5, fromInt.get());

        AtomicInteger fromString = StringConversions.toAtomicInteger("42", null);
        assertEquals(42, fromString.get());

        // Null input should be treated as zero
        AtomicInteger fromNull = StringConversions.toAtomicInteger(null, null);
        assertEquals(0, fromNull.get());

        // Use a mock Converter to handle a custom object
        class CustomObj {}
        CustomObj custom = new CustomObj();

        // Converter is a raw type, so we mock it as such
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(7);

        AtomicInteger fromCustom = StringConversions.toAtomicInteger(custom, mockConverter);
        assertEquals(7, fromCustom.get());

        // Invalid numeric string should cause NumberFormatException
        try {
            StringConversions.toAtomicInteger("notANumber", null);
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException ignored) {
            // expected
        }
    }
}
