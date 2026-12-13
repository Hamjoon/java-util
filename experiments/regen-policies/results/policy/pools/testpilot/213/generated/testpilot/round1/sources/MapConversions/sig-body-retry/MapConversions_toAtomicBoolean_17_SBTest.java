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
 *
 * The original test passed raw {@code Boolean} values directly to {@code MapConversions.toAtomicBoolean},
 * but the implementation expects the input to be a {@code Map} (it casts the argument to {@code Map}
 * without an {@code instanceof} check).  This caused a {@code ClassCastException}.  The test is now
 * rewritten so that every invocation supplies a {@code Map} containing a {@code "value"} entry,
 * matching the contract of the method under test.
 */
public class MapConversions_toAtomicBoolean_17_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Stub conversion for a Boolean true wrapped in a map
        Mockito.when(mockConverter.convert(eq(true), eq(AtomicBoolean.class))).thenReturn(trueAtomic);
        // Stub conversion for a Boolean false wrapped in a map
        Mockito.when(mockConverter.convert(eq(false), eq(AtomicBoolean.class))).thenReturn(falseAtomic);
        // Stub conversion for a String "true" coming from a map entry
        Mockito.when(mockConverter.convert(eq("true"), eq(AtomicBoolean.class))).thenReturn(trueAtomic);
        // Stub conversion for a String "false" coming from a map entry
        Mockito.when(mockConverter.convert(eq("false"), eq(AtomicBoolean.class))).thenReturn(falseAtomic);

        // Act & Assert

        // 1. Map containing the key "value" with a Boolean true
        Map<String, Object> mapBoolTrue = Collections.singletonMap("value", true);
        AtomicBoolean result1 = MapConversions.toAtomicBoolean(mapBoolTrue, mockConverter);
        assertNotNull(result1);
        assertThat(result1.get(), is(true));

        // 2. Map containing the key "value" with a Boolean false
        Map<String, Object> mapBoolFalse = Collections.singletonMap("value", false);
        AtomicBoolean result2 = MapConversions.toAtomicBoolean(mapBoolFalse, mockConverter);
        assertNotNull(result2);
        assertThat(result2.get(), is(false));

        // 3. Map containing the key "value" with a String "true"
        Map<String, Object> mapStringTrue = Collections.singletonMap("value", "true");
        AtomicBoolean result3 = MapConversions.toAtomicBoolean(mapStringTrue, mockConverter);
        assertNotNull(result3);
        assertThat(result3.get(), is(true));

        // 4. Map containing the key "value" with a String "false"
        Map<String, Object> mapStringFalse = Collections.singletonMap("value", "false");
        AtomicBoolean result4 = MapConversions.toAtomicBoolean(mapStringFalse, mockConverter);
        assertNotNull(result4);
        assertThat(result4.get(), is(false));

        // Verify that the converter was invoked the expected number of times with the expected arguments
        verify(mockConverter, times(1)).convert(eq(true), eq(AtomicBoolean.class));
        verify(mockConverter, times(1)).convert(eq(false), eq(AtomicBoolean.class));
        verify(mockConverter, times(1)).convert(eq("true"), eq(AtomicBoolean.class));
        verify(mockConverter, times(1)).convert(eq("false"), eq(AtomicBoolean.class));
    }
}
