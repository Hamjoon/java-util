package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toDate_13_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a dummy source object and a Converter that always returns a known epoch millis.
        final Object dummySource = new Object();
        final long expectedMillis = 1_617_283_945_123L; // arbitrary epoch milliseconds

        Converter mockConverter = new Converter() {
            @Override
            public <T> T convert(Object from, Class<T> toClass) {
                // The conversion logic inside LocalDateTimeConversions.toLong ultimately asks
                // the Converter to produce a Long (or Number). We simply return the expected value.
                if (toClass == Long.class || toClass == Number.class) {
                    @SuppressWarnings("unchecked")
                    T result = (T) Long.valueOf(expectedMillis);
                    return result;
                }
                // For any other conversion request, return null (not used in this test).
                return null;
            }
        };

        // Act: invoke the method under test.
        Date result = LocalDateTimeConversions.toDate(dummySource, mockConverter);

        // Assert: the Date should contain the exact epoch milliseconds supplied by the Converter.
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date epoch milliseconds should match the Converter's output",
                     expectedMillis, result.getTime());
    }
}
