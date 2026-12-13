package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NumberConversions_toAtomicLong_17_STest {

    @Test
    public void testToAtomicLong() {
        // ----- 1. null input should throw NullPointerException (current behavior) -----
        Converter dummyConverter = mock(Converter.class);
        try {
            NumberConversions.toAtomicLong(null, dummyConverter);
            fail("Expected NullPointerException when passing null as input");
        } catch (NullPointerException e) {
            // expected exception
        }

        // ----- 2. Input already an AtomicLong should be returned unchanged -----
        AtomicLong original = new AtomicLong(42L);
        AtomicLong resultFromAtomic = NumberConversions.toAtomicLong(original, dummyConverter);
        assertSame("Should return the same AtomicLong instance when input is already AtomicLong", original, resultFromAtomic);

        // ----- 3. Numeric input (Long) should be converted to a new AtomicLong with same value -----
        Long longValue = 123L;
        AtomicLong resultFromLong = NumberConversions.toAtomicLong(longValue, dummyConverter);
        assertNotNull(resultFromLong);
        assertEquals("AtomicLong value should match the Long input", longValue.longValue(), resultFromLong.get());

        // ----- 4. String input should be parsed as a long -----
        String stringValue = "456";
        AtomicLong resultFromString = NumberConversions.toAtomicLong(stringValue, dummyConverter);
        assertNotNull(resultFromString);
        assertEquals("AtomicLong value should match the parsed String input", Long.parseLong(stringValue), resultFromString.get());

        // ----- 5. Unhandled type should be delegated to the Converter -----
        Object customObj = new Object();
        AtomicLong expectedFromConverter = new AtomicLong(999L);
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(customObj, AtomicLong.class)).thenReturn(expectedFromConverter);

        AtomicLong resultFromConverter = NumberConversions.toAtomicLong(customObj, mockConverter);
        assertSame("Result should be the instance returned by the Converter", expectedFromConverter, resultFromConverter);
        verify(mockConverter, times(1)).convert(customObj, AtomicLong.class);
    }
}
