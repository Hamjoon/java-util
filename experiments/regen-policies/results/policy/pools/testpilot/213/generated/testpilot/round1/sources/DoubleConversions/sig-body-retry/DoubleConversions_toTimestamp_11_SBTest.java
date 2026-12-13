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
    public void testToTimestamp_WithDoubleSource() {
        // Arrange
        Double source = 1_600_000_000d; // epoch seconds as a Double
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Timestamp result = DoubleConversions.toTimestamp(source, mockConverter);

        // Assert
        Timestamp expectedTimestamp = Timestamp.from(Instant.ofEpochSecond(1_600_000_000L));
        assertEquals("Timestamp should be created from the Double epoch seconds value",
                     expectedTimestamp, result);

        // The converter should not be invoked because the source is already a Double
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
