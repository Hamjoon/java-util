package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.Calendar;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCalendar(Object, Converter)}.
 */
public class StringConversions_toCalendar_28_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a source object that cannot be parsed as a date string
        String source = "this‑is‑not‑a‑date";

        // Expected Calendar that the mock Converter will return
        Calendar expected = Calendar.getInstance();
        expected.setTimeInMillis(123_456_789L);

        // Mock a Converter that will be asked to perform the conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, Calendar.class)).thenReturn(expected);

        // Act: invoke the method under test
        Calendar result = StringConversions.toCalendar(source, mockConverter);

        // Assert: the result should be exactly the Calendar supplied by the mock
        assertSame(
                "The Calendar returned by toCalendar should be the one provided by the Converter",
                expected,
                result
        );

        // Verify that the Converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Calendar.class);
    }
}
