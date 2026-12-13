package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toDate_13_SBTest {

    @Test
    public void testToDate() {
        // Arrange: use a real Converter with default options.
        // The source object is a Long containing the expected epoch milliseconds.
        final long expectedMillis = 1_617_283_945_123L; // arbitrary epoch milliseconds
        final Object source = Long.valueOf(expectedMillis);

        Converter converter = new Converter(new ConverterOptions());

        // Act: invoke the method under test.
        Date result = LocalDateTimeConversions.toDate(source, converter);

        // Assert: the Date should contain the exact epoch milliseconds supplied.
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date epoch milliseconds should match the Converter's output",
                     expectedMillis, result.getTime());
    }
}
