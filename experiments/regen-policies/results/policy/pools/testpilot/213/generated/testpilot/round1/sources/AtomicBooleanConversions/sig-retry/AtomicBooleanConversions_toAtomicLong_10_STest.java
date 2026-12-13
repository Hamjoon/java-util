package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link AtomicBooleanConversions#toAtomicLong(Object, Converter)}.
 */
public class AtomicBooleanConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // --------------------------------------------------------------------
        // Direct conversions that do not require a Converter instance
        // --------------------------------------------------------------------
        // AtomicBoolean true → 1
        AtomicLong fromAtomicTrue = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(true), null);
        assertNotNull("Conversion of AtomicBoolean(true) should not be null", fromAtomicTrue);
        assertEquals("AtomicBoolean(true) should become AtomicLong with value 1", 1L, fromAtomicTrue.get());

        // AtomicBoolean false → 0
        AtomicLong fromAtomicFalse = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(false), null);
        assertNotNull("Conversion of AtomicBoolean(false) should not be null", fromAtomicFalse);
        assertEquals("AtomicBoolean(false) should become AtomicLong with value 0", 0L, fromAtomicFalse.get());

        // Number (Long) → same value
        AtomicLong fromNumber = AtomicBooleanConversions.toAtomicLong(42L, null);
        assertNotNull("Conversion of a Number should not be null", fromNumber);
        assertEquals("Number 42L should become AtomicLong with value 42", 42L, fromNumber.get());

        // --------------------------------------------------------------------
        // Conversion that requires delegating to a supplied Converter
        // --------------------------------------------------------------------
        // Mock a Converter that knows how to turn a String into an AtomicLong
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", AtomicLong.class)).thenReturn(new AtomicLong(123L));

        AtomicLong fromString = AtomicBooleanConversions.toAtomicLong("123", mockConverter);
        assertNotNull("Conversion of a String via the mock Converter should not be null", fromString);
        assertEquals("String \"123\" should become AtomicLong with value 123", 123L, fromString.get());

        // Verify that the mock Converter was actually invoked
        Mockito.verify(mockConverter).convert("123", AtomicLong.class);

        // --------------------------------------------------------------------
        // Edge case: null input should yield null result
        // --------------------------------------------------------------------
        AtomicLong fromNull = AtomicBooleanConversions.toAtomicLong(null, null);
        assertNull("Conversion of null should return null", fromNull);
    }
}
