package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Fixed test for {@link YearConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test passed raw {@code Integer} and {@code String} values directly to
 * {@code YearConversions.toAtomicLong}.  The current implementation expects those
 * values to be converted to a {@code java.time.Year} via the supplied {@link Converter}
 * before extracting the long value.  Therefore the test is rewritten to
 * configure the mock {@link Converter} to perform those conversions and to verify
 * that the converter is invoked exactly as required.
 */
public class YearConversions_toAtomicLong_5_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a mock Converter that knows how to turn Integer and String into Year
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // Integer → Year
        Mockito.when(mockConverter.convert(Mockito.eq(Integer.valueOf(2020)), Mockito.eq(Year.class)))
               .thenReturn(Year.of(2020));

        // String → Year
        Mockito.when(mockConverter.convert(Mockito.eq("2021"), Mockito.eq(Year.class)))
               .thenReturn(Year.of(2021));

        // Act – Integer input (converted via the mock)
        AtomicLong fromInt = YearConversions.toAtomicLong(Integer.valueOf(2020), mockConverter);
        assertEquals(2020L, fromInt.get());

        // Act – String input (converted via the mock)
        AtomicLong fromString = YearConversions.toAtomicLong("2021", mockConverter);
        assertEquals(2021L, fromString.get());

        // Act – java.time.Year input (no conversion needed)
        Year year = Year.of(2022);
        AtomicLong fromYear = YearConversions.toAtomicLong(year, mockConverter);
        assertEquals(2022L, fromYear.get());

        // Verify that the mock Converter was invoked exactly for the Integer and String cases
        Mockito.verify(mockConverter).convert(Integer.valueOf(2020), Year.class);
        Mockito.verify(mockConverter).convert("2021", Year.class);
        // No conversion should be attempted for a Year instance
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
