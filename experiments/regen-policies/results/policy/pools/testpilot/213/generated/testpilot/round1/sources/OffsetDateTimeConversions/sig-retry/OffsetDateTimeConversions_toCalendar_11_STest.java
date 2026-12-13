package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class OffsetDateTimeConversions_toCalendar_11_STest {

    @Test
    public void testToCalendar() {
        // Arrange: create a known OffsetDateTime instance
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 0,             // hour, minute, second, nano
                ZoneOffset.UTC);           // UTC offset

        // Expected Calendar that the mock Converter should return
        Calendar expected = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        expected.set(2023, Calendar.MAY, 10, 15, 30, 45);
        expected.set(Calendar.MILLISECOND, 0);

        // Mock a Converter that simply returns the expected Calendar when asked
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the conversion itself
        Mockito.when(mockConverter.convert(offsetDateTime, Calendar.class))
               .thenReturn(expected);

        // Stub the options used inside OffsetDateTimeConversions.toCalendar()
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the method under test
        Calendar actual = OffsetDateTimeConversions.toCalendar(offsetDateTime, mockConverter);

        // Assert: the returned Calendar is exactly the one supplied by the mock
        assertSame("The Calendar returned should be the one provided by the Converter", expected, actual);

        // Verify that the Converter was called with the correct arguments
        Mockito.verify(mockConverter).convert(offsetDateTime, Calendar.class);
        // Verify that the options were accessed (optional, but ensures no NPE)
        Mockito.verify(mockConverter).getOptions();
        Mockito.verify(mockOptions).getTimeZone();
    }
}
