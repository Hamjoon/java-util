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
public class ZonedDateTimeConversions_toString_15_SUTest {

    @Test
    public void testToString() {
        // Arrange – a concrete ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));

        // Arrange – a mock Converter that pretends to convert the ZonedDateTime to a String
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(zdt, String.class))
               .thenReturn("2023-05-10T12:30:45Z[UTC]");

        // Act – invoke the method under test
        String actual = ZonedDateTimeConversions.toString(zdt, mockConverter);

        // Assert – the mock conversion result is returned unchanged
        assertEquals("2023-05-10T12:30:45Z[UTC]", actual);

        // Also verify that the method returns null when the source object is null
        assertNull(ZonedDateTimeConversions.toString(null, mockConverter));

        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(zdt, String.class);
    }
}
