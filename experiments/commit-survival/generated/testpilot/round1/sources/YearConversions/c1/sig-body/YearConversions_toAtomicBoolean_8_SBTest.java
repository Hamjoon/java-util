package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

public class YearConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange – a mock Converter that will return the int we specify
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ When the underlying conversion yields a non‑zero int, the result must be true
        Mockito.when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(7);
        AtomicBoolean resultTrue = YearConversions.toAtomicBoolean("any non‑numeric value", mockConverter);
        assertNotNull("Result should never be null", resultTrue);
        assertThat("AtomicBoolean should be true for non‑zero int", resultTrue.get(), is(true));

        // 2️⃣ When the underlying conversion yields zero, the result must be false
        Mockito.when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(0);
        AtomicBoolean resultFalse = YearConversions.toAtomicBoolean("zero value", mockConverter);
        assertNotNull("Result should never be null", resultFalse);
        assertThat("AtomicBoolean should be false for zero int", resultFalse.get(), is(false));

        // 3️⃣ When the source object is null, the conversion is still delegated to the Converter.
        //    We make the mock return 0 for a null source, expecting false.
        Mockito.when(mockConverter.convert(eq(null), eq(Integer.class))).thenReturn(0);
        AtomicBoolean resultNull = YearConversions.toAtomicBoolean(null, mockConverter);
        assertNotNull("Result should never be null", resultNull);
        assertThat("AtomicBoolean should be false when source is null and conversion yields 0", resultNull.get(), is(false));
    }
}
