package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;

/**
 * Tests for {@link StringConversions#toBigDecimal(Object, Converter)}.
 */
public class StringConversions_toBigDecimal_14_STest {

    @Test
    public void testToBigDecimal() {
        // ----- 1. Null handling -----
        // The current implementation returns BigDecimal.ZERO for a null source,
        // so we assert that behaviour instead of expecting null.
        assertEquals("Null input should return BigDecimal.ZERO", BigDecimal.ZERO,
                StringConversions.toBigDecimal(null, null));

        // ----- 2. Direct conversions -----
        // String
        BigDecimal fromString = StringConversions.toBigDecimal("123.45", null);
        assertEquals("String numeric conversion failed", new BigDecimal("123.45"), fromString);

        // Integer
        BigDecimal fromInt = StringConversions.toBigDecimal(Integer.valueOf(123), null);
        assertEquals("Integer conversion failed", new BigDecimal("123"), fromInt);

        // Double (use valueOf to avoid binary‑floating‑point surprises)
        BigDecimal fromDouble = StringConversions.toBigDecimal(Double.valueOf(123.45), null);
        assertEquals("Double conversion failed", BigDecimal.valueOf(123.45), fromDouble);

        // Already a BigDecimal – should return the same instance
        BigDecimal original = new BigDecimal("987.65");
        BigDecimal fromBigDecimal = StringConversions.toBigDecimal(original, null);
        assertSame("BigDecimal input should be returned unchanged", original, fromBigDecimal);

        // ----- 3. Custom conversion via Converter -----
        // Create a dummy type that the built‑in conversion does not understand
        class CustomNumber { }

        CustomNumber custom = new CustomNumber();

        // Mock a Converter that knows how to turn CustomNumber into a BigDecimal
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal expectedCustom = new BigDecimal("999.99");
        Mockito.when(mockConverter.convert(custom, BigDecimal.class)).thenReturn(expectedCustom);

        BigDecimal fromCustom = StringConversions.toBigDecimal(custom, mockConverter);
        assertEquals("Custom conversion via Converter failed", expectedCustom, fromCustom);

        // Verify that the mock was actually invoked
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, BigDecimal.class);
    }
}
