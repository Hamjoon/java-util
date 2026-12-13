package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#toShort(Object, Converter)}.
 */
public class NumberConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // Arrange – a mock Converter (the method should ignore it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal numeric conversions
        assertEquals((short) 12345, NumberConversions.toShort(Integer.valueOf(12345), mockConverter));
        assertEquals((short) 40000, NumberConversions.toShort(Long.valueOf(40000L), mockConverter)); // overflow case
        assertEquals((short) 12, NumberConversions.toShort(Double.valueOf(12.9), mockConverter)); // truncation
        assertEquals((short) 123, NumberConversions.toShort(new BigDecimal("123.456"), mockConverter));

        // Verify that the converter was never used
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – null input should throw NullPointerException
        try {
            NumberConversions.toShort(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Act & Assert – non‑Number input should throw ClassCastException
        try {
            NumberConversions.toShort("123", mockConverter);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}
