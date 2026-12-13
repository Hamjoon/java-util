package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toInt(Object, Converter)}.
 */
public class NumberConversions_toInt_5_SBTest {

    @Test
    public void testToInt() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal Number conversions
        assertEquals(42, NumberConversions.toInt(Integer.valueOf(42), mockConverter));
        assertEquals(-7, NumberConversions.toInt(Long.valueOf(-7L), mockConverter));
        assertEquals(3, NumberConversions.toInt(Double.valueOf(3.9), mockConverter)); // truncates
        assertEquals(0, NumberConversions.toInt(Float.valueOf(0.0f), mockConverter));
        assertEquals(123456789, NumberConversions.toInt(new java.math.BigDecimal("123456789.987"), mockConverter));
        assertEquals(-1, NumberConversions.toInt(new java.math.BigInteger("-1"), mockConverter));

        // Act & Assert – overflow handling (intValue() simply drops high-order bits)
        assertEquals((int)0xFFFFFFFFL, NumberConversions.toInt(Long.valueOf(0xFFFFFFFFL), mockConverter));

        // Act & Assert – non‑Number argument should throw ClassCastException
        try {
            NumberConversions.toInt("not a number", mockConverter);
            fail("Expected ClassCastException for non‑Number argument");
        } catch (ClassCastException e) {
            // expected
        }

        // Act & Assert – null argument should throw NullPointerException
        try {
            NumberConversions.toInt(null, mockConverter);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
