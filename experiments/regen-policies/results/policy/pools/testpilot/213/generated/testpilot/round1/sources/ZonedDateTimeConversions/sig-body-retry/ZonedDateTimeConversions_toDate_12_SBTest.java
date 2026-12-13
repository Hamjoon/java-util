package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link ZonedDateTimeConversions#toDate(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toDate_12_SBTest {

    @Test
    public void testToDate() {
        // Arrange: create a mock Converter that will return a known epoch‑millis value
        Converter mockConverter = Mockito.mock(Converter.class);
        Object source = "anyObject";                     // the actual value is irrelevant for the mock
        long expectedMillis = 1_640_995_200_000L;        // 2022‑01‑01T00:00:00Z in epoch millis

        // The internal implementation of toDate calls ZonedDateTimeConversions.toLong(...),
        // which in turn delegates to Converter.convert(Object, Class<T>).
        // Note the correct argument order: first the source object, then the target class.
        Mockito.when(mockConverter.convert(source, Long.class))
               .thenReturn(Long.valueOf(expectedMillis));

        // Act: invoke the method under test
        Date result = ZonedDateTimeConversions.toDate(source, mockConverter);

        // Assert: the returned Date must represent the same instant as the mocked long value
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should be constructed from the mocked epoch millis",
                     new Date(expectedMillis), result);
    }
}
