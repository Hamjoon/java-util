package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toAtomicInteger_7_STest {

    @Test
    public void testToAtomicInteger() {
        // ----- Scenario 1: direct conversion from LocalTime -----
        LocalTime lt = LocalTime.of(1, 2, 3);               // 01:02:03
        // Expected seconds of day: 1*3600 + 2*60 + 3 = 3723
        AtomicInteger fromLocalTime = LocalTimeConversions.toAtomicInteger(lt, null);
        assertNotNull("Result should not be null for a valid LocalTime", fromLocalTime);
        assertEquals("AtomicInteger value should represent seconds of day", 3723, fromLocalTime.get());

        // ----- Scenario 2: fallback conversion using a Converter mock -----
        Converter mockConverter = Mockito.mock(Converter.class);
        String stringInput = "123";
        AtomicInteger expectedAtomic = new AtomicInteger(123);
        // Configure the mock to return the expected AtomicInteger when asked
        Mockito.when(mockConverter.convert(stringInput, AtomicInteger.class)).thenReturn(expectedAtomic);

        AtomicInteger fromString = LocalTimeConversions.toAtomicInteger(stringInput, mockConverter);
        // The method should delegate to the mock converter and return the exact instance
        assertSame("Result should be the exact instance returned by the mock converter", expectedAtomic, fromString);
    }
}
