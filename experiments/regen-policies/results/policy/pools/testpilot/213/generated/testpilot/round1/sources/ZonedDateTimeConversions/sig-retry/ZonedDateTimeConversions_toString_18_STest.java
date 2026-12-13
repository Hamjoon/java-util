package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toString(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toString_18_STest {

    @Test
    public void testToStringNonNull() {
        // Arrange: create a ZonedDateTime instance and a mock Converter (not used by the method)
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_456_789, ZoneId.of("UTC"));
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the ZonedDateTime to a String
        String result = ZonedDateTimeConversions.toString(zdt, mockConverter);

        // Assert: the result should be the standard ISO‑8601 representation produced by ZonedDateTime.toString()
        assertEquals(zdt.toString(), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNullInput() {
        // Arrange: mock Converter (not used)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: passing a null ZonedDateTime should throw NullPointerException
        ZonedDateTimeConversions.toString(null, mockConverter);
    }
}
