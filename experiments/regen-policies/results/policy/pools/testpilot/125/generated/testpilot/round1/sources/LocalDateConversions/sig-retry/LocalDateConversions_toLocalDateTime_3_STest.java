package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.CompactMap;          // retained as requested
import com.cedarsoftware.util.convert.Converter; // the Converter interface
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link LocalDateConversions#toLocalDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toLocalDateTime_3_STest {

    @Test
    public void testToLocalDateTime() {
        // ----- arrange -------------------------------------------------------
        // a mock Converter that will be called only when the source object
        // cannot be handled directly by the conversion routine.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Stub the ConverterOptions to avoid NPE inside the conversion code.
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Provide a non‑null ZoneId (the actual value is irrelevant for this test).
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // an object of a type that LocalDateConversions does not recognise
        Object unknownSource = new Object();

        // the LocalDateTime we expect the mock to return
        LocalDateTime expected = LocalDateTime.of(2023, 5, 15, 12, 30, 45);

        // configure the mock: when asked to convert the unknown source to
        // LocalDateTime, return the prepared instance.
        Mockito.when(mockConverter.convert(unknownSource, LocalDateTime.class))
               .thenReturn(expected);

        // ----- act & assert ---------------------------------------------------
        // 1. Null input should yield null without invoking the converter.
        assertNull("Null source should return null",
                LocalDateConversions.toLocalDateTime(null, mockConverter));

        // 2. An unknown source type should be delegated to the Converter.
        LocalDateTime actual = LocalDateConversions.toLocalDateTime(unknownSource, mockConverter);

        // Verify that the result is exactly the instance supplied by the mock.
        assertSame("Result should be the instance returned by the mock Converter",
                expected, actual);

        // Verify that the mock's convert method was called exactly once with the
        // expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(unknownSource, LocalDateTime.class);
    }
}
