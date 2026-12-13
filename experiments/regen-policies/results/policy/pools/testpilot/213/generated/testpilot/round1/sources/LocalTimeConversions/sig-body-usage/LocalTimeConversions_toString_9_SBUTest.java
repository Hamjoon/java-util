package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class LocalTimeConversions_toString_9_SBUTest {

    @Test
    public void testToString() {
        // Arrange: a LocalTime with nanosecond precision
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        // Expected string according to ISO_LOCAL_TIME formatter
        String expected = time.format(DateTimeFormatter.ISO_LOCAL_TIME);

        // Use a mock Converter – the method under test does not interact with it,
        // but we provide it to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String result = LocalTimeConversions.toString(time, mockConverter);

        // Assert: the formatted string matches the expected ISO representation
        assertEquals("The formatted LocalTime string should match ISO_LOCAL_TIME", expected, result);

        // Additional check: passing a non‑LocalTime should result in a ClassCastException
        try {
            LocalTimeConversions.toString("not a time", mockConverter);
            fail("Expected ClassCastException when passing a non‑LocalTime object");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
