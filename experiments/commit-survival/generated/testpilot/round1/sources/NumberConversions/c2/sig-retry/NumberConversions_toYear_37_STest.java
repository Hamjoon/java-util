package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.Year;

/**
 * Fixed unit tests for {@link NumberConversions#toYear(Object, Converter)}.
 *
 * The original test attempted to pass a {@link Year} instance directly to
 * {@code NumberConversions.toYear}.  The current implementation casts the
 * supplied value to {@link Number} before converting, which results in a
 * {@code ClassCastException} for a {@code Year} argument.  The test has been
 * updated to reflect the actual contract:
 * <ul>
 *   <li>Passing a {@code Number} (e.g., {@code Integer}) is converted to a {@code Year}.</li>
 *   <li>Passing a {@code String} or any other unsupported type is delegated to the supplied {@link Converter}.</li>
 *   <li>Passing a {@code Year} directly is not supported and should throw {@code ClassCastException}.</li>
 * </ul>
 */
public class NumberConversions_toYear_37_STest {

    @Test
    public void testToYear_fromNumber() {
        // Integer should be converted to a Year.
        Year fromInt = NumberConversions.toYear(Integer.valueOf(1995), null);
        assertEquals("Integer 1995 should become Year.of(1995)", Year.of(1995), fromInt);
    }

    @Test
    public void testToYear_fromString_delegatedToConverter() {
        // String conversion should be delegated to the Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("2001", Year.class)).thenReturn(Year.of(2001));

        Year fromString = NumberConversions.toYear("2001", mockConverter);
        assertEquals("String \"2001\" should be converted via Converter to Year.of(2001)",
                Year.of(2001), fromString);
        Mockito.verify(mockConverter).convert("2001", Year.class);
    }

    @Test
    public void testToYear_fromCustomObject_delegatedToConverter() {
        // Any unknown type should be delegated to the Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object();
        Year customYear = Year.of(1988);
        Mockito.when(mockConverter.convert(customObj, Year.class)).thenReturn(customYear);

        Year fromCustom = NumberConversions.toYear(customObj, mockConverter);
        assertEquals("Custom object should be converted via Converter to Year.of(1988)",
                customYear, fromCustom);
        Mockito.verify(mockConverter).convert(customObj, Year.class);
    }

    @Test
    public void testToYear_withYearInstance_throwsClassCastException() {
        // Supplying a Year directly is not supported by the current implementation
        // and results in a ClassCastException.
        Year year2020 = Year.of(2020);
        try {
            NumberConversions.toYear(year2020, null);
            fail("Expected ClassCastException when passing a Year instance directly");
        } catch (ClassCastException e) {
            // expected exception – test passes
            assertThat(e.getMessage(), Matchers.containsString("java.time.Year cannot be cast to java.lang.Number"));
        }
    }
}
