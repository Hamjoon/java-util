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
        // Arrange: a known LocalDateTime and a mock Converter (not used by the method)
        LocalDateTime dateTime = LocalDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion method
        String result = LocalDateTimeConversions.toString(dateTime, mockConverter);

        // Assert: the result matches the ISO_LOCAL_DATE_TIME format
        String expected = dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        assertEquals("The formatted string should match ISO_LOCAL_DATE_TIME", expected, result);

        // Verify that the converter was never interacted with (method does not use it)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
