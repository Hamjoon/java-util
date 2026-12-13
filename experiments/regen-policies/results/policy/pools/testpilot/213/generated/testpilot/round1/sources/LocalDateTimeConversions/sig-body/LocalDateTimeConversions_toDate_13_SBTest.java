package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.util.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDate_13_SBTest {

    @Test
    public void testToDate() {
        // Arrange: create a mock Converter that pretends to convert any input to a known epoch millisecond value.
        Converter mockConverter = mock(Converter.class);
        final long expectedMillis = 1_622_548_800_000L; // corresponds to 2021‑07‑01T00:00:00Z
        // The real implementation of toLong eventually calls converter.convert(..., Long.class).
        // We stub that call to return the expected epoch milliseconds.
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(expectedMillis);

        // Act: invoke the method under test.
        Date result = LocalDateTimeConversions.toDate("ignored input", mockConverter);

        // Assert: the returned Date should represent the stubbed epoch milliseconds.
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should be constructed from the long value supplied by the mock converter",
                     new Date(expectedMillis), result);
        // Additionally verify that the converter was asked to convert to Long exactly once.
        verify(mockConverter, times(1)).convert(any(), eq(Long.class));
    }
}
