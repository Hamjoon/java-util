package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link MapConversions#toAtomicBoolean(Object, Converter)}.
 */
public class MapConversions_toAtomicBoolean_17_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Stub conversion for a direct Boolean true
        Mockito.when(mockConverter.convert(eq(true), eq(AtomicBoolean.class))).thenReturn(trueAtomic);
        // Stub conversion for a direct Boolean false
        Mockito.when(mockConverter.convert(eq(false), eq(AtomicBoolean.class))).thenReturn(falseAtomic);
        // Stub conversion for a String "true" coming from a map entry
        Mockito.when(mockConverter.convert(eq("true"), eq(AtomicBoolean.class))).thenReturn(trueAtomic);
        // Stub conversion for a String "false" coming from a map entry
        Mockito.when(mockConverter.convert(eq("false"), eq(AtomicBoolean.class))).thenReturn(falseAtomic);

        // Act & Assert

        // 1. Direct Boolean true
        AtomicBoolean result1 = MapConversions.toAtomicBoolean(true, mockConverter);
        assertNotNull(result1);
        assertThat(result1.get(), is(true));

        // 2. Direct Boolean false
        AtomicBoolean result2 = MapConversions.toAtomicBoolean(false, mockConverter);
        assertNotNull(result2);
        assertThat(result2.get(), is(false));

        // 3. Map containing the key "value" with a String "true"
        Map<String, Object> mapTrue = Collections.singletonMap("value", "true");
        AtomicBoolean result3 = MapConversions.toAtomicBoolean(mapTrue, mockConverter);
        assertNotNull(result3);
        assertThat(result3.get(), is(true));

        // 4. Map containing the key "value" with a String "false"
        Map<String, Object> mapFalse = Collections.singletonMap("value", "false");
        AtomicBoolean result4 = MapConversions.toAtomicBoolean(mapFalse, mockConverter);
        assertNotNull(result4);
        assertThat(result4.get(), is(false));

        // Verify that the converter was invoked the expected number of times with the expected arguments
        verify(mockConverter, times(1)).convert(eq(true), eq(AtomicBoolean.class));
        verify(mockConverter, times(1)).convert(eq(false), eq(AtomicBoolean.class));
        verify(mockConverter, times(1)).convert(eq("true"), eq(AtomicBoolean.class));
        verify(mockConverter, times(1)).convert(eq("false"), eq(AtomicBoolean.class));
    }
}
