package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.Instant;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Fixed test for {@link DoubleConversions#toTimestamp(Object, Converter)}.
 *
 * The original test passed a {@code String} as the input value, which caused a
 * {@code ClassCastException} because {@code DoubleConversions} expects a
 * {@code Double} (or a {@code Number}) that it can cast to {@code double}.
 *
 * This version supplies a {@code Double} value, allowing the method under test
 * to operate correctly while still exercising the {@code Converter} mock.
 */
public class DoubleConversions_toTimestamp_10_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: mock a Converter that always returns a known Instant
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant expectedInstant = Instant.ofEpochMilli(123456789L);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Instant.class)))
               .thenReturn(expectedInstant);

        // The input must be a Double (or Number) – using a simple literal here.
        Double input = 42.0;

        // Act: invoke the method under test
        Timestamp result = DoubleConversions.toTimestamp(input, mockConverter);

        // Assert: the result should be a Timestamp built from the expected Instant
        Timestamp expectedTimestamp = Timestamp.from(expectedInstant);
        assertEquals(expectedTimestamp, result);

        // Verify that the converter was called with the correct arguments
        Mockito.verify(mockConverter).convert(input, Instant.class);
    }
}
