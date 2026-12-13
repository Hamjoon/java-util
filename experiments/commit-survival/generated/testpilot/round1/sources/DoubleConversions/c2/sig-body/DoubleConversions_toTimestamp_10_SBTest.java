package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.Instant;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

public class DoubleConversions_toTimestamp_10_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: mock a Converter that always returns a known Instant
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant expectedInstant = Instant.ofEpochMilli(123456789L);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Instant.class)))
               .thenReturn(expectedInstant);

        Object input = "anyObject";

        // Act: invoke the method under test
        Timestamp result = DoubleConversions.toTimestamp(input, mockConverter);

        // Assert: the result should be a Timestamp built from the expected Instant
        Timestamp expectedTimestamp = Timestamp.from(expectedInstant);
        assertEquals(expectedTimestamp, result);

        // Verify that the converter was called with the correct arguments
        Mockito.verify(mockConverter).convert(input, Instant.class);
    }
}
