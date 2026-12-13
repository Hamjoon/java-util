package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import java.time.LocalTime;
import org.mockito.Mockito;

public class AtomicLongConversions_toLocalTime_2_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a normal AtomicLong value and a mock Converter
        AtomicLong atomic = new AtomicLong(12_345L);
        Converter converter = Mockito.mock(Converter.class);

        // Act – call the method under test
        LocalTime actual = AtomicLongConversions.toLocalTime(atomic, converter);

        // Assert – the result must be identical to the delegated LongConversions call
        LocalTime expected = LongConversions.toLocalTime(atomic.get(), converter);
        assertEquals("AtomicLongConversions should delegate to LongConversions", expected, actual);

        // Additional check – passing a non‑AtomicLong should result in a ClassCastException
        try {
            AtomicLongConversions.toLocalTime("not an atomic", converter);
            fail("Expected ClassCastException when source object is not an AtomicLong");
        } catch (ClassCastException ignored) {
            // expected path
        }
    }
}
