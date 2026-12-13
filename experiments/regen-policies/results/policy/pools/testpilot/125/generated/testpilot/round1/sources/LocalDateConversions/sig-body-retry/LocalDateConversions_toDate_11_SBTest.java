package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link LocalDateConversions#toDate(Object, Converter)}.
 */
public class LocalDateConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // Arrange: create a mock Converter and a mock ConverterOptions
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);

        // The method under test uses converter.getOptions().getZoneId(),
        // so we need to provide a non‑null options object with a valid ZoneId.
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        final long expectedMillis = 1_617_123_456_789L; // an arbitrary timestamp

        // Stub the converter to return the expectedMillis when asked to convert any object to Long
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenReturn(expectedMillis);

        // Act: invoke the method under test
        Object dummyInput = LocalDate.of(2021, 3, 15); // value is irrelevant because conversion is mocked
        Date result = LocalDateConversions.toDate(dummyInput, mockConverter);

        // Assert: the returned Date should contain the expected epoch milliseconds
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should be constructed from the mocked long value",
                     expectedMillis, result.getTime());

        // Verify that the converter was called exactly once with the correct target type
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq(dummyInput), eq(Long.class));
    }
}
