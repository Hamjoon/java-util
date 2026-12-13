package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.Instant;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link BigDecimalConversions#toSqlDate(Object, Converter)}.
 */
public class BigDecimalConversions_toSqlDate_10_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: create a mock Converter that will return a known Instant
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant expectedInstant = Instant.ofEpochMilli(1_620_000_000_000L); // 2021‑05‑05T00:00:00Z
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Instant.class)))
               .thenReturn(expectedInstant);

        // Act: invoke the method under test
        Date result = BigDecimalConversions.toSqlDate(new Object(), mockConverter);

        // Assert: the returned java.sql.Date should contain the same epoch milli as the Instant
        assertEquals(new Date(expectedInstant.toEpochMilli()), result);
    }
}
