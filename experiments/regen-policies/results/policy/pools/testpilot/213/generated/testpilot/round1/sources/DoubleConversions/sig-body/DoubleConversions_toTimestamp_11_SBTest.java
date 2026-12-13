package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Instant;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link DoubleConversions#toTimestamp(Object, Converter)}.
 */
public class DoubleConversions_toTimestamp_11_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange
        Object source = new Object();                     // the value to be converted
        Instant expectedInstant = Instant.ofEpochSecond(1_600_000_000L); // a known instant
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter so that DoubleConversions.toTimestamp will receive the expected instant
        Mockito.when(mockConverter.convert(eq(source), eq(Instant.class)))
               .thenReturn(expectedInstant);

        // Act
        Timestamp result = DoubleConversions.toTimestamp(source, mockConverter);

        // Assert
        Timestamp expectedTimestamp = Timestamp.from(expectedInstant);
        assertEquals("Timestamp should be created from the Instant returned by the converter",
                     expectedTimestamp, result);

        // Verify that the converter was invoked exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq(source), eq(Instant.class));
    }
}
