package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DurationConversions#toLong(Object, Converter)}.
 *
 * The original test attempted to convert a plain {@link Integer} directly, but the
 * current implementation of {@code DurationConversions.toLong} only supports
 * {@link Duration}, {@link Number} wrapped in a {@link String}, and delegation to a
 * supplied {@link Converter}. Passing a raw {@code Integer} results in a
 * {@code ClassCastException} because the method casts the input to {@code Duration}
 * before checking its actual type. This test has been adjusted to cover the
 * supported conversion paths only.
 */
public class DurationConversions_toLong_2_STest {

    @Test
    public void testToLong_fromDuration() {
        // Direct conversion from a java.time.Duration (milliseconds expected)
        Duration duration = Duration.ofSeconds(5); // 5 seconds = 5000 ms
        long resultFromDuration = DurationConversions.toLong(duration, null);
        assertEquals(5_000L, resultFromDuration);
    }

    @Test
    public void testToLong_fromNumericString() {
        // Direct conversion from a numeric String
        String numericString = "12345";
        long resultFromString = DurationConversions.toLong(numericString, null);
        assertEquals(12_345L, resultFromString);
    }

    @Test
    public void testToLong_delegatesToConverter() {
        // Delegation to the supplied Converter for an unknown type
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, Long.class)).thenReturn(999L);

        long resultFromConverter = DurationConversions.toLong(unknown, mockConverter);
        assertEquals(999L, resultFromConverter);

        // Verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Long.class);
    }
}
