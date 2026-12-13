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
        assertEquals(new AtomicLong(1L), fromTrue);

        AtomicLong fromFalse = BooleanConversions.toAtomicLong(Boolean.FALSE, null);
        assertEquals(new AtomicLong(0L), fromFalse);

        // -----------------------------------------------------------------
        // 2. Direct conversion of a Number (no Converter needed)
        // -----------------------------------------------------------------
        AtomicLong fromNumber = BooleanConversions.toAtomicLong(42, null);
        assertEquals(new AtomicLong(42L), fromNumber);

        // -----------------------------------------------------------------
        // 3. Conversion of an unsupported type – should delegate to Converter
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(123L);
        // The mock is instructed to return the expected AtomicLong when asked
        Mockito.when(mockConverter.convert("123", AtomicLong.class)).thenReturn(expected);

        AtomicLong fromString = BooleanConversions.toAtomicLong("123", mockConverter);
        // The result must be exactly the object the mock returned
        assertSame(expected, fromString);
        // Verify that the mock was called with the correct arguments
        Mockito.verify(mockConverter).convert("123", AtomicLong.class);

        // -----------------------------------------------------------------
        // 4. Null source value – should return null (regardless of Converter)
        // -----------------------------------------------------------------
        AtomicLong fromNull = BooleanConversions.toAtomicLong(null, mockConverter);
        assertNull(fromNull);
    }
}
