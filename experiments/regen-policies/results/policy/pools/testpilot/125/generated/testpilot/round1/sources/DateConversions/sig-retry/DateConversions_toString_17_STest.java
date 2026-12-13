package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.text.SimpleDateFormat;
import java.util.Date;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toString(Object, Converter)}.
 *
 * The original test used a plain {@code Object} as the source value, which caused a
 * {@code ClassCastException} because {@code DateConversions.toString} expects the
 * source to be a {@code java.util.Date} (or {@code null}).  This fixed version supplies
 * a real {@code Date} instance and verifies that the conversion is performed by the
 * {@code DateConversions} implementation itself – the supplied {@link Converter}
 * should *not* be invoked for a {@code Date} source.
 */
public class DateConversions_toString_17_STest {

    @Test
    public void testToString_WithDate() throws Exception {
        // Arrange – a mock Converter (should never be used) and a known Date instance
        Converter mockConverter = Mockito.mock(Converter.class);
        Date sampleDate = new Date(0L); // epoch start, deterministic value

        // The format used by DateConversions (the library uses ISO‑8601 with milliseconds)
        SimpleDateFormat isoFormatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
        String expected = isoFormatter.format(sampleDate);

        // Act – call the method under test
        String result = DateConversions.toString(sampleDate, mockConverter);

        // Assert – the result must match the expected ISO‑8601 representation
        assertEquals("The formatted date string is not as expected", expected, result);

        // Verify that the mock Converter was never consulted for a Date source
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(String.class));
    }

    @Test
    public void testToString_WithNull() {
        // Arrange – a mock Converter (should never be used)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – call the method under test with a null source
        String nullResult = DateConversions.toString(null, mockConverter);

        // Assert – a null source should result in a null return value
        assertNull("Result should be null when source is null", nullResult);

        // Verify that the mock Converter was never asked to convert a null value
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.isNull(), Mockito.eq(String.class));
    }
}
