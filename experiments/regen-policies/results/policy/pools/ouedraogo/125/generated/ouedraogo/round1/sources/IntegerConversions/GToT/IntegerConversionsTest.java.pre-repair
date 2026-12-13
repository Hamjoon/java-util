package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerConversionsTest {

    /*** PUBLIC METHOD LIST ***/
    // static LocalTime toLocalTime(Object from, Converter converter)

    /*** BASIC FUNCTIONAL TEST ***/
    @Test
    public void basicConversion_ofZeroMilliseconds_returnsMidnight() {
        Converter converter = new Converter(new ConverterOptions());
        Integer ms = 0;
        LocalTime result = IntegerConversions.toLocalTime(ms, converter);
        assertEquals(LocalTime.ofNanoOfDay(0L), result);
    }

    /*** EDGE‑CASE & EXCEPTION TESTS ***/

    @Test(expected = NullPointerException.class)
    public void conversionFailsWhenFromIsNull() {
        Converter converter = new Converter(new ConverterOptions());
        IntegerConversions.toLocalTime(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void conversionFailsWhenFromIsNotInteger() {
        Converter converter = new Converter(new ConverterOptions());
        IntegerConversions.toLocalTime("1234", converter);
    }

    @Test(expected = NullPointerException.class)
    public void conversionFailsWhenConverterIsNull() {
        Integer ms = 1000;
        IntegerConversions.toLocalTime(ms, null);
    }

    @Test(expected = java.time.DateTimeException.class)
    public void conversionFailsForNegativeMilliseconds() {
        Converter converter = new Converter(new ConverterOptions());
        Integer ms = -1;
        IntegerConversions.toLocalTime(ms, converter);
    }

    @Test(expected = java.time.DateTimeException.class)
    public void conversionFailsForMillisecondsEqualToOneDay() {
        Converter converter = new Converter(new ConverterOptions());
        // 24 hours = 86_400_000 ms
        Integer ms = 86_400_000;
        IntegerConversions.toLocalTime(ms, converter);
    }

    @Test
    public void conversionWorksForTypicalPositiveValue() {
        Converter converter = new Converter(new ConverterOptions());
        Integer ms = 1234;                     // 1.234 seconds
        LocalTime expected = LocalTime.ofNanoOfDay(ms.longValue() * 1_000_000L);
        LocalTime actual   = IntegerConversions.toLocalTime(ms, converter);
        assertEquals(expected, actual);
    }
}
