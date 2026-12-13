package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.time.Instant;
import java.math.BigDecimal;

/**
 * Tests for {@link BigDecimalConversions#toTimestamp(Object, Converter)}.
 */
public class BigDecimalConversions_toTimestamp_12_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a mock Converter that will return a known Instant
        BigDecimal source = new BigDecimal("12345"); // any BigDecimal value – it will be ignored by the mock
        Instant expectedInstant = Instant.parse("2023-01-01T12:34:56Z");
        Timestamp expectedTimestamp = Timestamp.from(expectedInstant);

        Converter mockConverter = Mockito.mock(Converter.class);
        // The toInstant implementation eventually calls converter.convert(..., Instant.class)
        Mockito.when(mockConverter.convert(Mockito.eq(source), Mockito.eq(Instant.class)))
               .thenReturn(expectedInstant);

        // Act: invoke the method under test
        Timestamp actual = BigDecimalConversions.toTimestamp(source, mockConverter);

        // Assert: the returned Timestamp must match the one built from the expected Instant
        assertEquals("Timestamp should be created from the Instant supplied by the Converter",
                     expectedTimestamp, actual);
    }
}
