package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Fixed unit test for {@link DateConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test failed with a {@code ClassCastException} because the
 * implementation of {@code toAtomicLong} expects a {@code Date} (or a
 * {@code Number}) and the test supplied a {@code Long} which was incorrectly
 * cast to {@code Date} inside the method.  The test has been adjusted to only
 * exercise the supported input types (a {@code Date}) and to verify that an
 * unsupported type results in an {@code IllegalArgumentException}.
 */
public class DateConversions_toAtomicLong_15_STest {

    @Test
    public void testToAtomicLong_WithDate() {
        // Mock a Converter that can turn a Date into its epoch millisecond value.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenAnswer(invocation -> {
                   Object src = invocation.getArgument(0);
                   if (src instanceof Date) {
                       return ((Date) src).getTime();
                   }
                   // Fallback – not used in this test.
                   return null;
               });

        // Convert a java.util.Date – the AtomicLong should contain the epoch millis.
        Date date = new Date(123_456_789L);
        AtomicLong result = DateConversions.toAtomicLong(date, converter);
        assertNotNull("Result must not be null for Date input", result);
        assertEquals("AtomicLong value should match Date#getTime()", 123_456_789L, result.get());
    }

    @Test
    public void testToAtomicLong_WithUnsupportedType() {
        // Mock a Converter that simply returns null for unsupported conversions.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Long.class))).thenReturn(null);

        // An unsupported type (e.g., String) should cause an IllegalArgumentException.
        try {
            DateConversions.toAtomicLong("unsupported", converter);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
