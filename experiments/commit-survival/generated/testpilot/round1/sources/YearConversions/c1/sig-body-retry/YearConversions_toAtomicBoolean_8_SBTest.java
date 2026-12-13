package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Fixed unit test for {@link YearConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test passed a {@link String} as the source value, which caused a
 * {@code ClassCastException} because {@code YearConversions} expects a {@link Year}
 * (or {@code null}) as the source.  The test now supplies proper {@code Year}
 * instances and uses separate mock {@link Converter} instances for each scenario
 * to avoid stubbing conflicts.
 */
public class YearConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // --------------------------------------------------------------------
        // 1️⃣ Non‑zero int → true
        // --------------------------------------------------------------------
        Converter mockConverterTrue = Mockito.mock(Converter.class);
        // any Year (or any object) will be converted to the int 7
        Mockito.when(mockConverterTrue.convert(any(), eq(Integer.class))).thenReturn(7);

        Year sourceYear = Year.of(2022); // any valid Year
        AtomicBoolean resultTrue = YearConversions.toAtomicBoolean(sourceYear, mockConverterTrue);

        assertNotNull("Result should never be null", resultTrue);
        assertThat("AtomicBoolean should be true for non‑zero int", resultTrue.get(), is(true));

        // --------------------------------------------------------------------
        // 2️⃣ Zero int → false
        // --------------------------------------------------------------------
        Converter mockConverterZero = Mockito.mock(Converter.class);
        Mockito.when(mockConverterZero.convert(any(), eq(Integer.class))).thenReturn(0);

        Year sourceYearZero = Year.of(1999);
        AtomicBoolean resultFalse = YearConversions.toAtomicBoolean(sourceYearZero, mockConverterZero);

        assertNotNull("Result should never be null", resultFalse);
        assertThat("AtomicBoolean should be false for zero int", resultFalse.get(), is(false));

        // --------------------------------------------------------------------
        // 3️⃣ Null source → conversion still delegated, result based on int returned
        // --------------------------------------------------------------------
        Converter mockConverterNull = Mockito.mock(Converter.class);
        // Specific stub for a null source; any other source would still return 0
        Mockito.when(mockConverterNull.convert(eq(null), eq(Integer.class))).thenReturn(0);

        AtomicBoolean resultNull = YearConversions.toAtomicBoolean(null, mockConverterNull);

        assertNotNull("Result should never be null", resultNull);
        assertThat("AtomicBoolean should be false when source is null and conversion yields 0",
                resultNull.get(), is(false));
    }
}
