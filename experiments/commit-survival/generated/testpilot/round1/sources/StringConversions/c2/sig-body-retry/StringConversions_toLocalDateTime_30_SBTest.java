package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalDateTime;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringConversions_toLocalDateTime_30_SBTest {

    @Test
    public void testToLocalDateTimeFromString() {
        // Arrange – a string representation of a date‑time and a mock Converter (not used by the method)
        String dateTimeString = "2021-05-20T15:30:45";
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – convert the string to a LocalDateTime
        LocalDateTime result = StringConversions.toLocalDateTime(dateTimeString, mockConverter);

        // Assert – the result should match the expected LocalDateTime
        LocalDateTime expected = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
        assertThat(result, is(expected));
    }

    @Test
    public void testToLocalDateTimeFromNull() {
        // Arrange – a null source and a mock Converter
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – convert a null source
        LocalDateTime result = StringConversions.toLocalDateTime(null, mockConverter);

        // Assert – null input must yield null output
        assertNull(result);
    }
}
