package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toDate(Object, Converter)}.
 */
public class StringConversions_toDate_24_STest {

    @Test
    public void testToDate() {
        // Arrange – create a mock Converter that knows how to turn a specific String into a Date
        Converter mockConverter = Mockito.mock(Converter.class);
        Date expectedDate = new Date(0L); // epoch start

        // The Converter implementation expects a non‑null ConverterOptions; provide a stub.
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // The zone is not relevant for this test, but it must be non‑null to avoid NPE.
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Define the mock behaviour: when asked to convert the exact string, return the expected Date
        Mockito.when(mockConverter.convert("1970-01-01T00:00:00Z", Date.class))
               .thenReturn(expectedDate);

        // Act – call the method under test with a value the mock can handle
        Date actualDate = StringConversions.toDate("1970-01-01T00:00:00Z", mockConverter);

        // Assert – the conversion result should be the Date supplied by the mock
        assertEquals("The converted date should match the mock's return value", expectedDate, actualDate);

        // Act – call the method with a null source value
        Date nullResult = StringConversions.toDate(null, mockConverter);

        // Assert – a null source should result in a null return and must not invoke the converter
        assertNull("Converting a null source should return null", nullResult);
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.any());
    }
}
