package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toAtomicInteger_7_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Simple numeric conversion – Integer
        AtomicInteger fromInt = LocalTimeConversions.toAtomicInteger(42, null);
        assertEquals(42, fromInt.get());

        // Simple numeric conversion – String
        AtomicInteger fromString = LocalTimeConversions.toAtomicInteger("7", null);
        assertEquals(7, fromString.get());

        // Floating‑point conversion – Double (truncates toward zero)
        AtomicInteger fromDouble = LocalTimeConversions.toAtomicInteger(3.9, null);
        assertEquals(3, fromDouble.get());

        // Conversion using a mocked Converter – custom object
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // The LocalTimeConversions.toLong implementation eventually calls
        // converter.convert(from, Long.class). We stub that call.
        Mockito.when(mockConverter.convert(customObj, Long.class)).thenReturn(99L);

        AtomicInteger fromMock = LocalTimeConversions.toAtomicInteger(customObj, mockConverter);
        assertEquals(99, fromMock.get());
    }
}
