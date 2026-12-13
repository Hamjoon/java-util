package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

import static org.junit.Assert.*;

public class BigDecimalConversions_toTimestamp_11_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – a known Instant that we expect to be wrapped in a Timestamp
        Instant expectedInstant = Instant.parse("2023-03-15T12:34:56Z");

        // Mock a Converter that will return the expected Instant for any BigDecimal input
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(BigDecimal.class), Mockito.eq(Instant.class)))
               .thenReturn(expectedInstant);

        // Act – invoke the method under test with a BigDecimal source
        BigDecimal source = new BigDecimal("12345");
        Timestamp result = BigDecimalConversions.toTimestamp(source, mockConverter);

        // Assert – the Timestamp should not be null and must represent the same instant
        assertNotNull("Timestamp should not be null", result);
        assertEquals("Timestamp epoch millis should match the expected instant",
                     expectedInstant.toEpochMilli(), result.getTime());

        // Additional check: passing null should result in a null Timestamp (no conversion attempted)
        Timestamp nullResult = BigDecimalConversions.toTimestamp(null, mockConverter);
        assertNull("Timestamp should be null when the source object is null", nullResult);
    }
}
