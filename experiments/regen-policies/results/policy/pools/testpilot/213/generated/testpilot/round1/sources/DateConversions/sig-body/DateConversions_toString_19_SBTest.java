package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.lang.reflect.Field;

/**
 * Tests the {@code DateConversions.toString(Object, Converter)} method.
 */
public class DateConversions_toString_19_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: a known Date (epoch) and a mock Converter (not used by the method)
        Date epochDate = new Date(0L);               // 1970-01-01T00:00:00Z
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String actual = DateConversions.toString(epochDate, mockConverter);

        // Obtain the private static formatter used by DateConversions via reflection
        Field fmtField = DateConversions.class.getDeclaredField("MILLIS_FMT");
        fmtField.setAccessible(true);
        DateTimeFormatter formatter = (DateTimeFormatter) fmtField.get(null);

        // Compute the expected string using the same formatter
        Instant instant = epochDate.toInstant();
        String expected = formatter.format(instant);

        // Assert: the returned string matches the expected format
        assertEquals("Formatted date string does not match expected value", expected, actual);

        // Verify that the Converter mock was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
