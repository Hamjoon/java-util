package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class NumberConversions_toAtomicInteger_18_SBTest {

    @Test
    public void testToAtomicInteger() {
        // 1. Direct conversion from Integer
        AtomicInteger aiFromInt = NumberConversions.toAtomicInteger(7, null);
        assertNotNull(aiFromInt);
        assertEquals(7, aiFromInt.get());

        // 2. Conversion from numeric String
        AtomicInteger aiFromString = NumberConversions.toAtomicInteger("15", null);
        assertNotNull(aiFromString);
        assertEquals(15, aiFromString.get());

        // 3. Conversion using a mocked Converter for a custom type
        Object customObj = new Object(); // any non‑null object
        Converter mockConverter = mock(Converter.class);
        // Simulate the converter returning Integer 42 for the custom object
        when(mockConverter.convert(eq(customObj), eq(Integer.class))).thenReturn(42);

        AtomicInteger aiFromMock = NumberConversions.toAtomicInteger(customObj, mockConverter);
        assertNotNull(aiFromMock);
        assertEquals(42, aiFromMock.get());

        // Verify that the converter was actually invoked exactly once
        verify(mockConverter, times(1)).convert(eq(customObj), eq(Integer.class));
    }
}
