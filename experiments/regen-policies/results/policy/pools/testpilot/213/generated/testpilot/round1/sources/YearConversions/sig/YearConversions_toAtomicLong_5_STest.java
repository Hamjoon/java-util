package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;

public class YearConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLong() {
        // Create a mock Converter – it will only be used for the “unknown type” case.
        Converter mockConverter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. Null input should yield null without invoking the converter.
        // --------------------------------------------------------------------
        assertNull("Null source must return null", YearConversions.toAtomicLong(null, mockConverter));
        Mockito.verifyZeroInteractions(mockConverter);
        Mockito.reset(mockConverter);

        // --------------------------------------------------------------------
        // 2. java.time.Year should be converted directly to an AtomicLong.
        // --------------------------------------------------------------------
        Year year2025 = Year.of(2025);
        AtomicLong atomicFromYear = YearConversions.toAtomicLong(year2025, mockConverter);
        assertNotNull("Conversion from Year must not be null", atomicFromYear);
        assertEquals("AtomicLong value must match Year value", 2025L, atomicFromYear.get());
        // No conversion via the Converter should have occurred.
        Mockito.verifyZeroInteractions(mockConverter);
        Mockito.reset(mockConverter);

        // --------------------------------------------------------------------
        // 3. A Number (e.g., Integer) should be converted directly.
        // --------------------------------------------------------------------
        Integer intValue = 1999;
        AtomicLong atomicFromInt = YearConversions.toAtomicLong(intValue, mockConverter);
        assertNotNull("Conversion from Integer must not be null", atomicFromInt);
        assertEquals("AtomicLong value must match Integer value", 1999L, atomicFromInt.get());
        Mockito.verifyZeroInteractions(mockConverter);
        Mockito.reset(mockConverter);

        // --------------------------------------------------------------------
        // 4. An unknown type should be delegated to the Converter.
        // --------------------------------------------------------------------
        String stringValue = "2022";
        Mockito.when(mockConverter.convert(stringValue, Long.class)).thenReturn(2022L);
        AtomicLong atomicFromString = YearConversions.toAtomicLong(stringValue, mockConverter);
        assertNotNull("Conversion from String must not be null", atomicFromString);
        assertEquals("AtomicLong value must match converted Long value", 2022L, atomicFromString.get());
        Mockito.verify(mockConverter, Mockito.times(1)).convert(stringValue, Long.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
