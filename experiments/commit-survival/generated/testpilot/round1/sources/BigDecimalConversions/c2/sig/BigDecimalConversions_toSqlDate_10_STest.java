package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.sql.Date;

/**
 * Tests for {@link BigDecimalConversions#toSqlDate(Object, Converter)}.
 */
public class BigDecimalConversions_toSqlDate_10_STest {

    @Test
    public void testToSqlDate() {
        // Arrange: a known epoch millisecond value and a BigDecimal wrapping it.
        long expectedMillis = 1622505600000L; // 2021‑06‑01 00:00:00 UTC
        BigDecimal source = new BigDecimal(expectedMillis);

        // A mock Converter – the conversion logic for a BigDecimal should not need it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test.
        Date sqlDate = BigDecimalConversions.toSqlDate(source, mockConverter);

        // Assert: the result is a non‑null java.sql.Date with the exact same epoch millis.
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("The sqlDate should represent the same instant as the source BigDecimal",
                     expectedMillis, sqlDate.getTime());

        // Verify that the mock Converter was never consulted.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
