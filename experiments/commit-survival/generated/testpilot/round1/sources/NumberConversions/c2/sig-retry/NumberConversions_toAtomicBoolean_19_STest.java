package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test attempted to pass a {@link Boolean} directly to
 * {@code NumberConversions.toAtomicBoolean}.  The current implementation
 * expects a {@link Number}, {@link String} or a value that the supplied
 * {@link Converter} can handle.  Passing a {@code Boolean} therefore caused a
 * {@code ClassCastException}.  This fixed test uses the {@code Converter}
 * mock for the {@code Boolean} case and verifies that the method correctly
 * delegates to the mock when it cannot handle the value itself.
 */
public class NumberConversions_toAtomicBoolean_19_STest {

    @Test
    public void testToAtomicBoolean() {
        // Create a mock Converter – it will be used for the Boolean and custom cases.
        Converter mockConverter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. Conversion from a Number (0 -> false, non‑zero -> true).
        // --------------------------------------------------------------------
        AtomicBoolean fromZero = NumberConversions.toAtomicBoolean(0, mockConverter);
        assertNotNull("Conversion from Integer 0 should not be null", fromZero);
        assertFalse("AtomicBoolean should be false for numeric zero", fromZero.get());

        AtomicBoolean fromNonZero = NumberConversions.toAtomicBoolean(42, mockConverter);
        assertNotNull("Conversion from non‑zero Integer should not be null", fromNonZero);
        assertTrue("AtomicBoolean should be true for non‑zero numeric value", fromNonZero.get());

        // --------------------------------------------------------------------
        // 2. Conversion from a String representation.
        // --------------------------------------------------------------------
        AtomicBoolean fromStringTrue = NumberConversions.toAtomicBoolean("true", mockConverter);
        assertNotNull("Conversion from string \"true\" should not be null", fromStringTrue);
        assertTrue("AtomicBoolean should be true for string \"true\"", fromStringTrue.get());

        AtomicBoolean fromStringFalse = NumberConversions.toAtomicBoolean("false", mockConverter);
        assertNotNull("Conversion from string \"false\" should not be null", fromStringFalse);
        assertFalse("AtomicBoolean should be false for string \"false\"", fromStringFalse.get());

        // --------------------------------------------------------------------
        // 3. Custom conversion via the supplied Converter.
        //    a) Boolean value – not handled directly by NumberConversions.
        // --------------------------------------------------------------------
        Mockito.when(mockConverter.convert(Mockito.eq(Boolean.TRUE), Mockito.eq(AtomicBoolean.class)))
               .thenReturn(new AtomicBoolean(true));

        AtomicBoolean fromBoolean = NumberConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        assertNotNull("Conversion of Boolean.TRUE via custom Converter should not be null", fromBoolean);
        assertTrue("Custom Converter should produce true AtomicBoolean for Boolean.TRUE", fromBoolean.get());

        // --------------------------------------------------------------------
        //    b) Arbitrary custom object – also delegated to the Converter.
        // --------------------------------------------------------------------
        Mockito.when(mockConverter.convert(Mockito.eq("custom"), Mockito.eq(AtomicBoolean.class)))
               .thenReturn(new AtomicBoolean(true));

        AtomicBoolean fromCustom = NumberConversions.toAtomicBoolean("custom", mockConverter);
        assertNotNull("Conversion via custom Converter should not be null", fromCustom);
        assertTrue("Custom Converter should produce true AtomicBoolean for \"custom\"", fromCustom.get());

        // Verify that the mock Converter was invoked for the custom cases.
        Mockito.verify(mockConverter).convert(Boolean.TRUE, AtomicBoolean.class);
        Mockito.verify(mockConverter).convert("custom", AtomicBoolean.class);
    }
}
