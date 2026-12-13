package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.Instant;

/**
 * Tests for {@link BigDecimalConversions#toSqlDate(Object, Converter)}.
 */
public class BigDecimalConversions_toSqlDate_10_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a BigDecimal source object (the method expects a BigDecimal) and a mock Converter
        // that returns a known Instant.
        BigDecimal source = new BigDecimal("12345");   // value is irrelevant for the test
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant expectedInstant = Instant.ofEpochMilli(1_622_548_800_000L); // 2021‑07‑01T00:00:00Z

        // The BigDecimalConversions implementation calls converter.convert(source, Instant.class)
        // to obtain the Instant that will be turned into a java.sql.Date.
        Mockito.when(mockConverter.convert(source, Instant.class)).thenReturn(expectedInstant);

        // Act: invoke the method under test.
        Date sqlDate = BigDecimalConversions.toSqlDate(source, mockConverter);

        // Assert: the returned java.sql.Date must represent the same epoch‑millis as the Instant.
        assertEquals(new Date(expectedInstant.toEpochMilli()), sqlDate);

        // Verify that the converter was used exactly as expected.
        Mockito.verify(mockConverter).convert(source, Instant.class);
    }
}
