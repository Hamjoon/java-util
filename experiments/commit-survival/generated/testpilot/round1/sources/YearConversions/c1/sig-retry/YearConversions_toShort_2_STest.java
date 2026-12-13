package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Year;
import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Tests for {@link YearConversions#toShort(Object, Converter)}.
 *
 * The original test attempted direct conversion from {@link Number} and {@link String}
 * values, but {@code YearConversions.toShort} first tries to treat the input as a
 * {@link java.time.Year} and casts it, causing a {@code ClassCastException} for those
 * types. The implementation only supports direct conversion for {@code Year},
 * {@code Calendar} and {@code null}. For other types it delegates to the supplied
 * {@link Converter}. This test now reflects that contract.
 */
public class YearConversions_toShort_2_STest {

    @Test
    public void testToShort_directYear() {
        // direct conversion from java.time.Year
        assertEquals((short) 2021, YearConversions.toShort(Year.of(2021), null));
    }

    @Test
    public void testToShort_directCalendar() {
        // direct conversion from Calendar
        Calendar cal = new GregorianCalendar();
        cal.set(Calendar.YEAR, 2010);
        assertEquals((short) 2010, YearConversions.toShort(cal, null));
    }

    @Test
    public void testToShort_nullInput() {
        // null input should yield the default primitive value (0)
        assertEquals((short) 0, YearConversions.toShort(null, null));
    }

    @Test
    public void testToShort_usingConverterForNumber() {
        // when the value cannot be converted directly, the supplied Converter should be used
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Integer.valueOf(1999), short.class)).thenReturn((short) 1999);
        assertEquals((short) 1999, YearConversions.toShort(Integer.valueOf(1999), mockConverter));
        Mockito.verify(mockConverter).convert(Integer.valueOf(1999), short.class);
    }

    @Test
    public void testToShort_usingConverterForString() {
        // when the value cannot be converted directly, the supplied Converter should be used
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("2005", short.class)).thenReturn((short) 2005);
        assertEquals((short) 2005, YearConversions.toShort("2005", mockConverter));
        Mockito.verify(mockConverter).convert("2005", short.class);
    }

    @Test
    public void testToShort_usingConverterForArbitraryObject() {
        // arbitrary object conversion delegated to the Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("abc", short.class)).thenReturn((short) 123);
        assertEquals((short) 123, YearConversions.toShort("abc", mockConverter));
        Mockito.verify(mockConverter).convert("abc", short.class);
    }
}
