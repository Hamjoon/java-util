package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class BooleanConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLong() {
        // -----------------------------------------------------------------
        // 1. Direct conversion of Boolean values (no Converter needed)
        // -----------------------------------------------------------------
        AtomicLong fromTrue = BooleanConversions.toAtomicLong(Boolean.TRUE, null);
        assertNotNull("Conversion of Boolean.TRUE should not be null", fromTrue);
        assertEquals("Boolean.TRUE should convert to AtomicLong with value 1", 1L, fromTrue.get());

        AtomicLong fromFalse = BooleanConversions.toAtomicLong(Boolean.FALSE, null);
        assertNotNull("Conversion of Boolean.FALSE should not be null", fromFalse);
        assertEquals("Boolean.FALSE should convert to AtomicLong with value 0", 0L, fromFalse.get());

        // -----------------------------------------------------------------
        // 2. Direct conversion of a Number (no Converter needed)
        // -----------------------------------------------------------------
        AtomicLong fromNumber = BooleanConversions.toAtomicLong(42, null);
        assertNotNull("Conversion of Number should not be null", fromNumber);
        assertEquals("Number 42 should convert to AtomicLong with value 42", 42L, fromNumber.get());

        // -----------------------------------------------------------------
        // 3. Conversion of an unsupported type – should delegate to Converter
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(123L);
        // The mock is instructed to return the expected AtomicLong when asked
        Mockito.when(mockConverter.convert("123", AtomicLong.class)).thenReturn(expected);

        AtomicLong fromString = BooleanConversions.toAtomicLong("123", mockConverter);
        // The result must be exactly the object the mock returned
        assertSame("Unsupported type should be delegated to the Converter", expected, fromString);
        // Verify that the mock was called with the correct arguments
        Mockito.verify(mockConverter).convert("123", AtomicLong.class);

        // -----------------------------------------------------------------
        // 4. Null source value – should return null (regardless of Converter)
        // -----------------------------------------------------------------
        AtomicLong fromNull = BooleanConversions.toAtomicLong(null, mockConverter);
        assertNull("Null source should result in null output", fromNull);
    }
}
