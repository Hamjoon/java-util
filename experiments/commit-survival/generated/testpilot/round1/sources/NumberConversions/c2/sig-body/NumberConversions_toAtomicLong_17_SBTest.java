package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicLong;

public class NumberConversions_toAtomicLong_17_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a mock Converter that knows how to turn a String into a Long
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", Long.class)).thenReturn(456L);

        // Act – convert a String; the mock should be invoked
        AtomicLong fromString = NumberConversions.toAtomicLong("123", mockConverter);

        // Assert – the AtomicLong contains the value supplied by the mock
        assertNotNull(fromString);
        assertEquals(456L, fromString.get());
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("123", Long.class);

        // Act – convert a Long directly; the mock should NOT be used
        AtomicLong fromLong = NumberConversions.toAtomicLong(789L, mockConverter);

        // Assert – the AtomicLong reflects the original Long value
        assertNotNull(fromLong);
        assertEquals(789L, fromLong.get());
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.eq(789L), Mockito.any());
    }
}
