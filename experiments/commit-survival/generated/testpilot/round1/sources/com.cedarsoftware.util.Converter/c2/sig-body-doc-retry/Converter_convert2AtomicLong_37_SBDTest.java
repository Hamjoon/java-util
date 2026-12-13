package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class Converter_convert2AtomicLong_37_SBDTest {

    @Test
    public void testConvert2AtomicLong() throws Exception {
        // Save the original static instance so we can restore it later
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        // Create a mock Convert that will be used by the static method
        Convert mockConvert = mock(Convert.class);
        AtomicLong expected = new AtomicLong(123L);
        //noinspection unchecked
        when(mockConvert.convert(any(), eq((Class<AtomicLong>) AtomicLong.class)))
                .thenReturn(expected);

        // Replace the static instance with our mock
        instanceField.set(null, mockConvert);
        try {
            // 1) Normal conversion – the mock should be invoked and its result returned
            Object dummyInput = "dummy";
            AtomicLong result = Converter.convert2AtomicLong(dummyInput);
            assertSame("The returned AtomicLong should be the one supplied by the mock",
                       expected, result);
            verify(mockConvert, times(1))
                    .convert(dummyInput, (Class<AtomicLong>) AtomicLong.class);

            // 2) Null input – should return a new AtomicLong(0) without delegating to the mock
            reset(mockConvert); // clear previous interactions
            AtomicLong nullResult = Converter.convert2AtomicLong(null);
            assertNotNull(nullResult);
            assertEquals("Null input must produce AtomicLong with value 0", 0L, nullResult.get());
            verifyNoInteractions(mockConvert);
        } finally {
            // Restore the original static instance to avoid side‑effects for other tests
            instanceField.set(null, originalInstance);
        }
    }
}
