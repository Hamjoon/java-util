package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicLong;

public class BooleanConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLong() {
        // Mock converter that will be used for delegating conversion of unsupported types (e.g., Integer, String)
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong stubFromInteger = new AtomicLong(42L);
        AtomicLong stubFromString  = new AtomicLong(123L);

        // Define the behaviour of the mock for the two delegations we expect
        Mockito.when(mockConverter.convert(Integer.valueOf(42), AtomicLong.class)).thenReturn(stubFromInteger);
        Mockito.when(mockConverter.convert("123", AtomicLong.class)).thenReturn(stubFromString);

        // 1. Boolean true → AtomicLong(1)
        AtomicLong resultTrue = BooleanConversions.toAtomicLong(Boolean.TRUE, mockConverter);
        assertNotNull(resultTrue);
        assertEquals(1L, resultTrue.get());

        // 2. Boolean false → AtomicLong(0)
        AtomicLong resultFalse = BooleanConversions.toAtomicLong(Boolean.FALSE, mockConverter);
        assertNotNull(resultFalse);
        assertEquals(0L, resultFalse.get());

        // 3. Number (Integer) → delegated to Converter
        AtomicLong resultNumber = BooleanConversions.toAtomicLong(Integer.valueOf(42), mockConverter);
        assertSame(stubFromInteger, resultNumber);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Integer.valueOf(42), AtomicLong.class);

        // 4. String that is not directly handled → delegated to Converter
        AtomicLong resultString = BooleanConversions.toAtomicLong("123", mockConverter);
        assertSame(stubFromString, resultString);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("123", AtomicLong.class);

        // 5. Null input should return null and never touch the converter
        Converter nullMock = Mockito.mock(Converter.class);
        AtomicLong resultNull = BooleanConversions.toAtomicLong(null, nullMock);
        assertNull(resultNull);
        Mockito.verifyNoInteractions(nullMock);
    }
}
