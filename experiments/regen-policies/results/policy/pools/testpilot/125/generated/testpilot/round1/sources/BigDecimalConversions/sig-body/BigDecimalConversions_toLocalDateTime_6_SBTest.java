package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link BigDecimalConversions#toLocalDateTime(Object, Converter)}.
 */
public class BigDecimalConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a known epoch‑millisecond value represented as a BigDecimal.
        BigDecimal epochMillis = new BigDecimal("1609459200000"); // 2021‑01‑01T00:00:00Z
        Converter mockConverter = Mockito.mock(Converter.class); // not used for BigDecimal conversion

        // Act: invoke the method under test.
        LocalDateTime actual = BigDecimalConversions.toLocalDateTime(epochMillis, mockConverter);

        // Assert: the result should match the expected LocalDateTime in the system default zone.
        LocalDateTime expected = Instant.ofEpochMilli(epochMillis.longValue())
                                         .atZone(ZoneId.systemDefault())
                                         .toLocalDateTime();

        assertEquals("The converted LocalDateTime does not match the expected value.", expected, actual);
    }
}
