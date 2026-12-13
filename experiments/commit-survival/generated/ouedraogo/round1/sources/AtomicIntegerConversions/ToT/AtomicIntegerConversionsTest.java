package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LongConversions;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AtomicIntegerConversionsTest {

    /** --------------------------------------------------------------------
     *  Helper to create a minimal, functional Converter instance.
     *  The real Converter implementation only needs a non‑null
     *  ConverterOptions object for the methods we invoke.
     *  ----------------------------------------------------------------- */
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    // --------------------------------------------------------------------
    //  Tests for AtomicIntegerConversions.toAtomicInteger(...)
    // --------------------------------------------------------------------

    @Test
    public void toAtomicInteger_ShouldCopyValueAndNotReturnSameInstance() {
        AtomicInteger source = new AtomicInteger(42);
        Converter converter = newConverter();

        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, converter);

        // The returned AtomicInteger must have the same int value…
        assertEquals(source.intValue(), result.intValue());
        // …but must be a different object (defensive copy).
        assertThat(result, not(sameInstance(source)));
    }

    @Test
    public void toAtomicInteger_NullInput_ShouldThrowNullPointerException() {
        Converter converter = newConverter();
        try {
            AtomicIntegerConversions.toAtomicInteger(null, converter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected – the method dereferences the casted object.
        }
    }

    @Test
    public void toAtomicInteger_WrongTypeInput_ShouldThrowClassCastException() {
        Converter converter = newConverter();
        Object notAnAtomic = "I am not an AtomicInteger";
        try {
            AtomicIntegerConversions.toAtomicInteger(notAnAtomic, converter);
            fail("Expected ClassCastException when source is not an AtomicInteger");
        } catch (ClassCastException expected) {
            // expected – the cast (AtomicInteger) from fails.
        }
    }

    // --------------------------------------------------------------------
    //  Tests for AtomicIntegerConversions.toLocalTime(...)
    // --------------------------------------------------------------------

    @Test
    public void toLocalTime_ZeroSeconds_ShouldReturnMidnight() {
        AtomicInteger source = new AtomicInteger(0);
        Converter converter = newConverter();

        LocalTime expected = LongConversions.toLocalTime(0L, converter);
        LocalTime result = AtomicIntegerConversions.toLocalTime(source, converter);

        assertEquals(expected, result);
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    public void toLocalTime_PositiveSeconds_ShouldConvertCorrectly() {
        // 1 hour = 3600 seconds → 01:00:00
        AtomicInteger source = new AtomicInteger(3600);
        Converter converter = newConverter();

        LocalTime expected = LongConversions.toLocalTime(3600L, converter);
        LocalTime result = AtomicIntegerConversions.toLocalTime(source, converter);

        assertEquals(expected, result);
        assertEquals(LocalTime.of(1, 0), result);
    }

    @Test
    public void toLocalTime_NegativeSeconds_ShouldDelegateAndReturnResult() {
        // -1 second should be handled the same way LongConversions does.
        AtomicInteger source = new AtomicInteger(-1);
        Converter converter = newConverter();

        LocalTime expected = LongConversions.toLocalTime(-1L, converter);
        LocalTime result = AtomicIntegerConversions.toLocalTime(source, converter);

        assertEquals(expected, result);
    }

    @Test
    public void toLocalTime_NullInput_ShouldThrowNullPointerException() {
        Converter converter = newConverter();
        try {
            AtomicIntegerConversions.toLocalTime(null, converter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected – the cast fails.
        }
    }

    @Test
    public void toLocalTime_WrongTypeInput_ShouldThrowClassCastException() {
        Converter converter = newConverter();
        Object notAnAtomic = Integer.valueOf(123);
        try {
            AtomicIntegerConversions.toLocalTime(notAnAtomic, converter);
            fail("Expected ClassCastException when source is not an AtomicInteger");
        } catch (ClassCastException expected) {
            // expected – the cast (AtomicInteger) from fails.
        }
    }
}
