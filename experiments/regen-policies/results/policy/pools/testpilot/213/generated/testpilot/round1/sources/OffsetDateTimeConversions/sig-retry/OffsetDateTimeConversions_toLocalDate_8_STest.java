package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.LocalDate;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalDate_8_STest {

    @Test
    public void testToLocalDate() {
        // Arrange: create an OffsetDateTime instance and a mock Converter that returns a non‑null options object
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 15, 10, 20, 30, 0, ZoneOffset.ofHours(2));
        LocalDate expected = LocalDate.of(2023, 5, 15);

        // Mock the Converter and its options so that getZoneId() does not throw NPE
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the conversion method
        Object result = OffsetDateTimeConversions.toLocalDate(odt, mockConverter);

        // Assert: result should be a LocalDate equal to the expected date
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be a LocalDate", result instanceof LocalDate);
        assertEquals("Converted LocalDate does not match expected value", expected, result);
    }
}
