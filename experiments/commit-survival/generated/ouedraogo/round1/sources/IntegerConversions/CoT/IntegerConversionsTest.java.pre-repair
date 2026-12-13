package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LongConversions;
import org.junit.Test;
import java.time.LocalTime;
import java.time.DateTimeException;

import static org.junit.Assert.*;

public class IntegerConversionsTest {

    /** -----------------------------------------------------------------------
     *  Helper – creates a minimal, functional Converter instance.
     *  The Converter API does not require any special configuration for the
     *  conversion performed in IntegerConversions, so a default ConverterOptions
     *  instance is sufficient.
     *  --------------------------------------------------------------------- */
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    // -------------------------------------------------------------------------
    //  1.  Basic functional tests – verify that the method forwards to
    //      LongConversions.toLocalTime correctly for typical values.
    // -------------------------------------------------------------------------

    @Test
    public void toLocalTime_normalPositiveMilliseconds() {
        Converter converter = createConverter();
        Integer input = 12345;                         // 12.345 seconds after midnight
        LocalTime expected = LongConversions.toLocalTime(input.longValue(), converter);
        LocalTime actual   = IntegerConversions.toLocalTime(input, converter);
        assertEquals("LocalTime should match LongConversions result for normal positive ms", expected, actual);
    }

    @Test
    public void toLocalTime_zeroMilliseconds() {
        Converter converter = createConverter();
        Integer input = 0;
        LocalTime expected = LongConversions.toLocalTime(0L, converter);
        LocalTime actual   = IntegerConversions.toLocalTime(input, converter);
        assertEquals("LocalTime for 0 ms should be 00:00", expected, actual);
        assertEquals("Zero ms should map to midnight", LocalTime.MIDNIGHT, actual);
    }

    @Test
    public void toLocalTime_negativeMilliseconds() {
        Converter converter = createConverter();
        Integer input = -1; // one millisecond before midnight (invalid for LocalTime)
        try {
            // The underlying LongConversions is expected to throw DateTimeException
            LongConversions.toLocalTime(input.longValue(), converter);
            fail("LongConversions should throw DateTimeException for negative milliseconds");
        } catch (DateTimeException ignored) {
            // expected – now verify IntegerConversions does the same
        }

        try {
            IntegerConversions.toLocalTime(input, converter);
            fail("IntegerConversions should throw DateTimeException for negative milliseconds");
        } catch (DateTimeException e) {
            // success
        }
    }

    @Test
    public void toLocalTime_millisecondsExceedingOneDay() {
        Converter converter = createConverter();
        // 25 hours in ms = 25 * 60 * 60 * 1000 = 90,000,000
        Integer input = 90_000_000;
        try {
            LongConversions.toLocalTime(input.longValue(), converter);
            fail("LongConversions should throw DateTimeException for ms > 24h");
        } catch (DateTimeException ignored) {
            // expected
        }

        try {
            IntegerConversions.toLocalTime(input, converter);
            fail("IntegerConversions should throw DateTimeException for ms > 24h");
        } catch (DateTimeException e) {
            // success
        }
    }

    // -------------------------------------------------------------------------
    //  2.  Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void toLocalTime_nullFromArgument() {
        Converter converter = createConverter();
        IntegerConversions.toLocalTime(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void toLocalTime_nullConverterArgument() {
        Integer input = 123;
        IntegerConversions.toLocalTime(input, null);
    }

    @Test(expected = ClassCastException.class)
    public void toLocalTime_fromNotAnInteger() {
        Converter converter = createConverter();
        // Passing a String instead of an Integer should cause a ClassCastException
        IntegerConversions.toLocalTime("not an integer", converter);
    }

    // -------------------------------------------------------------------------
    //  3.  Verify that the method really casts the Object to Integer before
    //      converting – using an Integer subclass (autoboxed) works, but a
    //      different Number type does not.
    // -------------------------------------------------------------------------

    @Test
    public void toLocalTime_integerSubclassWorks() {
        Converter converter = createConverter();
        // Anonymous subclass of Integer – still passes the instanceof check
        Integer input = new Integer(5000) {
            // no additional behaviour
        };
        LocalTime expected = LongConversions.toLocalTime(input.longValue(), converter);
        LocalTime actual   = IntegerConversions.toLocalTime(input, converter);
        assertEquals(expected, actual);
    }

    @Test(expected = ClassCastException.class)
    public void toLocalTime_longObjectFailsCast() {
        Converter converter = createConverter();
        Long notAnInteger = Long.valueOf(5000L);
        IntegerConversions.toLocalTime(notAnInteger, converter);
    }
}
