package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toOffsetDateTime(Object, Converter)}.
 */
public class BigDecimalConversions_toOffsetDateTime_8_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a BigDecimal representing epoch milliseconds.
        BigDecimal epochMillis = new BigDecimal("1622548800123"); // 2021-06-01T12:00:00.123Z
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochMilli(epochMillis.longValue()), ZoneOffset.UTC);

        // The Converter argument is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(epochMillis, mockConverter);

        // Assert
        assertEquals("The converted OffsetDateTime should match the expected UTC instant", expected, actual);
    }
}
