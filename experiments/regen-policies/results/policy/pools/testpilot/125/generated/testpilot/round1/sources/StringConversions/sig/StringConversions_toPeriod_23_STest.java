package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Period;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toPeriod(Object, Converter)}.
 */
public class StringConversions_toPeriod_23_STest {

    @Test
    public void testToPeriod() {
        // 1. Convert an ISO‑8601 period string.
        Period isoPeriod = StringConversions.toPeriod("P2Y3M4D", null);
        assertEquals("ISO‑8601 string should be parsed correctly", Period.of(2, 3, 4), isoPeriod);

        // 2. Pass an already‑converted Period – the same instance should be returned.
        Period original = Period.of(5, 6, 7);
        Period same = StringConversions.toPeriod(original, null);
        assertSame("When the source is already a Period the same instance must be returned", original, same);

        // 3. Use a mock Converter for a non‑String source (e.g., Integer).
        //    The mock is programmed to return a Period of 10 days for this specific conversion.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(Period.class), Mockito.eq(123)))
               .thenReturn(Period.ofDays(10));

        Period fromMock = StringConversions.toPeriod(123, mockConverter);
        assertEquals("Mock converter should supply the Period", Period.ofDays(10), fromMock);
    }
}
