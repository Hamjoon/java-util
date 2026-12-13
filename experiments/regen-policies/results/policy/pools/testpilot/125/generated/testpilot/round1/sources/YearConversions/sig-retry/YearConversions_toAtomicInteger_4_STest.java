package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class YearConversions_toAtomicInteger_4_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. null input currently throws NullPointerException (method does not guard against null)
        try {
            YearConversions.toAtomicInteger(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected behaviour
        }

        // 2. java.time.Year should be converted to an AtomicInteger with the same year value
        Year year = Year.of(2021);
        AtomicInteger fromYear = YearConversions.toAtomicInteger(year, null);
        assertNotNull(fromYear);
        assertEquals(2021, fromYear.get());

        // 3. Integer input should be converted to an AtomicInteger with the same int value
        Integer intVal = 1995;
        AtomicInteger fromInt = YearConversions.toAtomicInteger(intVal, null);
        assertNotNull(fromInt);
        assertEquals(1995, fromInt.get());

        // 4. String input representing a number should be parsed and converted
        String strVal = "2000";
        AtomicInteger fromString = YearConversions.toAtomicInteger(strVal, null);
        assertNotNull(fromString);
        assertEquals(2000, fromString.get());

        // 5. An existing AtomicInteger should be returned unchanged (same instance)
        AtomicInteger original = new AtomicInteger(123);
        AtomicInteger fromAtomic = YearConversions.toAtomicInteger(original, null);
        assertSame("Existing AtomicInteger should be returned as‑is", original, fromAtomic);

        // 6. For an unsupported type, the provided Converter should be invoked and its result returned
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicInteger fallbackResult = new AtomicInteger(777);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(AtomicInteger.class)))
               .thenReturn(fallbackResult);

        Object unknown = new Object();
        AtomicInteger fromConverter = YearConversions.toAtomicInteger(unknown, mockConverter);
        assertSame("Result should come from the mock Converter", fallbackResult, fromConverter);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(unknown, AtomicInteger.class);
    }
}
