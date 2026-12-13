package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.sql.Date;

import static org.junit.Assert.*;

public class BigDecimalConversions_toSqlDate_11_STest {

    @Test
    public void testToSqlDate() {
        // Arrange – a mock Converter (should not be used for numeric conversion)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a BigDecimal representing epoch milliseconds
        BigDecimal epochMillis = new BigDecimal("1622505600000"); // 2021‑06‑01 00:00:00 UTC
        Date expected = new Date(1622505600000L);
        Date actual = BigDecimalConversions.toSqlDate(epochMillis, mockConverter);

        // Assert – the conversion yields the correct java.sql.Date
        assertEquals("The converted java.sql.Date should match the expected value", expected, actual);

        // Verify – the mock Converter was never invoked (numeric path should be taken)
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional check – null input should return null
        assertNull("Null input must produce null output", BigDecimalConversions.toSqlDate(null, mockConverter));
    }
}
