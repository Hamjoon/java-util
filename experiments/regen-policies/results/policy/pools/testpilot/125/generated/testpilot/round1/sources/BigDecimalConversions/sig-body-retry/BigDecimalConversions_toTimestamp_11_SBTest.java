package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

/**
 * Tests for {@link BigDecimalConversions#toTimestamp(Object, Converter)}.
 */
public class BigDecimalConversions_toTimestamp_11_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – a Converter mock that returns the supplied BigDecimal unchanged
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal bd = new BigDecimal("1622548800.123456789"); // 2021‑06‑01T12:00:00.123456789Z
        Mockito.when(mockConverter.convert(bd, BigDecimal.class)).thenReturn(bd);

        // 1) Normal conversion: a BigDecimal representing epoch seconds with a fractional part
        Instant expectedInstant = Instant.ofEpochSecond(1622548800L, 123_456_789L);
        Timestamp expectedTimestamp = Timestamp.from(expectedInstant);

        // Act
        Timestamp actualTimestamp = BigDecimalConversions.toTimestamp(bd, mockConverter);

        // Assert
        assertNotNull("Timestamp should not be null for a valid BigDecimal", actualTimestamp);
        assertEquals("Timestamp does not match the expected value", expectedTimestamp, actualTimestamp);

        // 2) Null input should result in null output (the conversion method guards against null)
        Timestamp nullResult = BigDecimalConversions.toTimestamp(null, mockConverter);
        assertNull("Timestamp should be null when the source object is null", nullResult);
    }
}
