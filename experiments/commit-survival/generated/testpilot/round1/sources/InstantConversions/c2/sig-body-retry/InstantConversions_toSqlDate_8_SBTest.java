package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Date;
import java.time.Instant;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toSqlDate_8_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: create a mock Converter that will return a known Instant value
        Converter mockConverter = mock(Converter.class);
        final long expectedMillis = 1_617_283_945_123L; // arbitrary epoch millis
        Instant expectedInstant = Instant.ofEpochMilli(expectedMillis);
        when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(expectedInstant);

        // Act: invoke the method under test
        Object input = "any input object";
        Date sqlDate = InstantConversions.toSqlDate(input, mockConverter);

        // Assert: the returned java.sql.Date should contain the expected milliseconds
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("java.sql.Date should wrap the expected epoch milliseconds",
                     expectedMillis, sqlDate.getTime());

        // Verify that the converter was called exactly once with the original object and Instant.class
        verify(mockConverter, times(1)).convert(eq(input), eq(Instant.class));
    }
}
