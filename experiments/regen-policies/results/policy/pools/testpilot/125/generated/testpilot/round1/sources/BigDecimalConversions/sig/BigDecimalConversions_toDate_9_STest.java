package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Tests for {@link BigDecimalConversions#toDate(Object, Converter)}.
 */
public class BigDecimalConversions_toDate_9_STest {

    @Test
    public void testToDate() {
        // Arrange
        // A known epoch‑millisecond value (2021‑06‑01T00:00:00Z)
        BigDecimal bd = new BigDecimal("1622548800000");
        Date expected = new Date(1622548800000L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Date resultFromBigDecimal = BigDecimalConversions.toDate(bd, mockConverter);
        Date resultFromNull = BigDecimalConversions.toDate(null, mockConverter);
        Date now = new Date();
        Date resultFromDate = BigDecimalConversions.toDate(now, mockConverter);

        // Assert
        // BigDecimal should be converted to a Date with the same epoch milliseconds
        assertEquals("BigDecimal should be converted to the correct Date", expected, resultFromBigDecimal);

        // Null input should yield null
        assertNull("Null input should return null", resultFromNull);

        // Passing a Date should return the same instance (no conversion)
        assertSame("Passing a Date should return the same instance", now, resultFromDate);

        // The mock Converter must not be invoked for any of the above cases
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
