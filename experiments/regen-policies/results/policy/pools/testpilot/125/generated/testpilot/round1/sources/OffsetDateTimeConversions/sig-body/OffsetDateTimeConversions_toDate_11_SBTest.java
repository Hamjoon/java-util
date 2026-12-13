package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests the {@code OffsetDateTimeConversions.toDate(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a known epoch‑millisecond value and a simple Converter that returns it unchanged.
        final long expectedMillis = 1_609_459_200_000L; // 2021‑01‑01T00:00:00Z
        Converter stubConverter = new Converter() {
            @Override
            public <T> T convert(Object from, Class<T> toClass) {
                // The real OffsetDateTimeConversions.toLong implementation eventually asks the
                // converter to produce a Long. We simply return the expected value when that happens.
                if (toClass == Long.class) {
                    @SuppressWarnings("unchecked")
                    T result = (T) Long.valueOf(expectedMillis);
                    return result;
                }
                throw new IllegalArgumentException("Unsupported conversion");
            }
        };

        // Act: invoke the method under test.
        Date result = OffsetDateTimeConversions.toDate(expectedMillis, stubConverter);

        // Assert: the returned Date must represent the same instant as the expected milliseconds.
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should be constructed from the long value returned by toLong",
                     expectedMillis, result.getTime());
    }
}
