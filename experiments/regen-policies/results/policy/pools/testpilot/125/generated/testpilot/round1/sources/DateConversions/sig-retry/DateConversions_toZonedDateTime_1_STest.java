package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Fixed test for {@link DateConversions#toZonedDateTime(Object, Converter)}.
 *
 * The original test passed a {@code String} which caused a
 * {@code ClassCastException} inside the implementation (the method tried to
 * cast the argument to {@code java.util.Date}).  To exercise the code path that
 * delegates to the supplied {@link Converter} we pass an object that is *not*
 * a {@code Date}, {@code Calendar}, or {@code ZonedDateTime}.  This forces the
 * method to invoke {@code converter.convert(...)} where we can verify the
 * interaction with the mock.
 */
public class DateConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime_usesConverterForNonDateInput() {
        // Arrange: a mock Converter that knows how to convert a dummy object
        Converter mockConverter = Mockito.mock(Converter.class);
        Object dummyInput = new Object(); // not a Date, Calendar, or ZonedDateTime
        ZonedDateTime expected = ZonedDateTime.of(2023, 5, 10, 12, 30, 0, 0, ZoneId.of("UTC"));

        // Configure the mock to return the expected ZonedDateTime when called
        Mockito.when(mockConverter.convert(Mockito.eq(dummyInput), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expected);

        // Act: invoke the static method under test
        ZonedDateTime actual = DateConversions.toZonedDateTime(dummyInput, mockConverter);

        // Assert: the result is exactly what the mock supplied
        assertEquals("The ZonedDateTime returned should be the one supplied by the mock Converter",
                     expected, actual);

        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(dummyInput, ZonedDateTime.class);
    }
}
