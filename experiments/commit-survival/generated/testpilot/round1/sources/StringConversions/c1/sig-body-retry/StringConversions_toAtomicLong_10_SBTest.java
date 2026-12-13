package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter that knows how to convert a String to Long
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert("42", Long.class)).thenReturn(42L);
        when(mockConverter.convert("99", Long.class)).thenReturn(99L);
        when(mockConverter.convert(null, Long.class)).thenReturn(0L);

        // Act – convert a numeric String
        AtomicLong fromString = StringConversions.toAtomicLong("42", mockConverter);
        // Act – convert a numeric value supplied as a String (the method expects a String)
        AtomicLong fromLong   = StringConversions.toAtomicLong("99", mockConverter);
        // Act – convert a null reference
        AtomicLong fromNull   = StringConversions.toAtomicLong(null, mockConverter);

        // Assert – values are as expected
        assertEquals(42L, fromString.get());
        assertEquals(99L, fromLong.get());
        assertEquals(0L, fromNull.get());

        // Verify that the mock Converter was invoked with the correct arguments
        verify(mockConverter).convert("42", Long.class);
        verify(mockConverter).convert("99", Long.class);
        verify(mockConverter).convert(null, Long.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
