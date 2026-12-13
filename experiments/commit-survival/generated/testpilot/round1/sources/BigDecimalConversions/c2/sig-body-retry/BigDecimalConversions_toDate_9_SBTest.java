package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import java.util.Date;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toDate(Object, Converter)}.
 */
public class BigDecimalConversions_toDate_9_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a known epoch‑second value (2021‑01‑01T00:00:00Z)
        // BigDecimalConversions.toDate interprets the number as seconds,
        // so we provide the epoch seconds and expect the resulting Date
        // to represent the equivalent milliseconds.
        BigDecimal epochSeconds = new BigDecimal("1609459200"); // 2021‑01‑01T00:00:00Z in seconds
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the BigDecimal to a java.util.Date
        Date result = BigDecimalConversions.toDate(epochSeconds, mockConverter);

        // Assert: the conversion yields the expected instant in milliseconds
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should represent the supplied epoch seconds converted to milliseconds",
                     1609459200000L, result.getTime());
    }
}
