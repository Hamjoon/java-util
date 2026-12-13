package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Tests for {@link LocalDateTimeConversions#toString(Object, Converter)}.
 */
public class LocalDateTimeConversions_toString_16_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a known LocalDateTime instance
        LocalDateTime dateTime = LocalDateTime.of(2023, 5, 17, 13, 45, 30, 123_456_789);
        // The method does not use the Converter, but we must supply one (can be a mock)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        String result = LocalDateTimeConversions.toString(dateTime, mockConverter);

        // Assert: the result should be the ISO_LOCAL_DATE_TIME representation
        String expected = dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        assertEquals("The formatted string should match ISO_LOCAL_DATE_TIME", expected, result);
    }
}
