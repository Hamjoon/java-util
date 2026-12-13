package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toAtomicBoolean(Object, Converter)}.
 */
public class NumberConversions_toAtomicBoolean_19_STest {

    @Test
    public void testToAtomicBoolean() {
        // Create a mock Converter – it will be used only for the custom case.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Direct conversion from a Boolean value.
        AtomicBoolean fromBoolean = NumberConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        assertNotNull("Conversion from Boolean.TRUE should not be null", fromBoolean);
        assertTrue("AtomicBoolean should be true for Boolean.TRUE", fromBoolean.get());

        // 2. Conversion from a Number (0 -> false, non‑zero -> true).
        AtomicBoolean fromZero = NumberConversions.toAtomicBoolean(0, mockConverter);
        assertNotNull("Conversion from Integer 0 should not be null", fromZero);
        assertFalse("AtomicBoolean should be false for numeric zero", fromZero.get());

        AtomicBoolean fromNonZero = NumberConversions.toAtomicBoolean(42, mockConverter);
        assertNotNull("Conversion from non‑zero Integer should not be null", fromNonZero);
        assertTrue("AtomicBoolean should be true for non‑zero numeric value", fromNonZero.get());

        // 3. Conversion from a String representation.
        AtomicBoolean fromStringTrue = NumberConversions.toAtomicBoolean("true", mockConverter);
        assertNotNull("Conversion from string \"true\" should not be null", fromStringTrue);
        assertTrue("AtomicBoolean should be true for string \"true\"", fromStringTrue.get());

        AtomicBoolean fromStringFalse = NumberConversions.toAtomicBoolean("false", mockConverter);
        assertNotNull("Conversion from string \"false\" should not be null", fromStringFalse);
        assertFalse("AtomicBoolean should be false for string \"false\"", fromStringFalse.get());

        // 4. Custom conversion via the supplied Converter.
        //   When the object cannot be handled directly, NumberConversions should delegate to the Converter.
        Mockito.when(mockConverter.convert(Mockito.eq("custom"), Mockito.eq(AtomicBoolean.class)))
               .thenReturn(new AtomicBoolean(true));

        AtomicBoolean fromCustom = NumberConversions.toAtomicBoolean("custom", mockConverter);
        assertNotNull("Conversion via custom Converter should not be null", fromCustom);
        assertTrue("Custom Converter should produce true AtomicBoolean", fromCustom.get());

        // Verify that the mock Converter was indeed invoked for the custom case.
        Mockito.verify(mockConverter).convert("custom", AtomicBoolean.class);
    }
}
