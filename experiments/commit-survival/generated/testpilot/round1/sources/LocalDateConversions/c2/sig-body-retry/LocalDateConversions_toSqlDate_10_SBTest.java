package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

import java.sql.Date;
import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toSqlDate(Object, Converter)}.
 */
public class LocalDateConversions_toSqlDate_10_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: mock a Converter that returns a known long value when asked to convert to Long
        Converter mockConverter = Mockito.mock(Converter.class);
        final long expectedMillis = 1_617_123_456_789L; // arbitrary epoch‑millis value
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenReturn(expectedMillis);

        // Use a LocalDate as the source value, because the conversion logic expects a LocalDate
        LocalDate sourceDate = LocalDate.of(2021, 3, 1);

        // Act: invoke the method under test
        Date sqlDate = LocalDateConversions.toSqlDate(sourceDate, mockConverter);

        // Assert: the returned java.sql.Date contains the exact millis supplied by the mock
        assertNotNull("Resulting Date should not be null", sqlDate);
        assertEquals("The sql Date should wrap the long value returned by the converter",
                     expectedMillis, sqlDate.getTime());

        // Verify that the converter was called exactly once with the expected target type
        Mockito.verify(mockConverter, Mockito.times(1)).convert(any(), eq(Long.class));
    }
}
