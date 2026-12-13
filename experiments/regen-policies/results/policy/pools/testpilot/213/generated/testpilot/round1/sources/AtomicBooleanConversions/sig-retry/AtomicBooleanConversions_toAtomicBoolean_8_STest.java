package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Fixed unit tests for {@link AtomicBooleanConversions#toAtomicBoolean(Object, Converter)}.
 * <p>
 * The original test failed with a {@code NullPointerException} because the
 * {@code toAtomicBoolean} method does not handle {@link Number} values directly.
 * In that case it falls back to the supplied {@link Converter}.  The original
 * test passed {@code null} for the converter, causing the method to return
 * {@code null}.  The fixed test now supplies a mock {@code Converter} that can
 * handle {@code Number} inputs as well as the generic “unknown” type used later
 * in the test.
 * </p>
 */
public class AtomicBooleanConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // --------------------------------------------------------------------
        // 1. null input should return null (converter is irrelevant)
        // --------------------------------------------------------------------
        assertNull("null input must yield null", AtomicBooleanConversions.toAtomicBoolean(null, null));

        // --------------------------------------------------------------------
        // 2. Passing an AtomicBoolean should return the same instance
        // --------------------------------------------------------------------
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean same = AtomicBooleanConversions.toAtomicBoolean(original, null);
        assertSame("Should return the original AtomicBoolean instance", original, same);

        // --------------------------------------------------------------------
        // 3. Boolean true/false conversion
        // --------------------------------------------------------------------
        AtomicBoolean fromTrueBool = AtomicBooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull("Boolean.TRUE conversion must not be null", fromTrueBool);
        assertTrue("Boolean.TRUE should become AtomicBoolean true", fromTrueBool.get());

        AtomicBoolean fromFalseBool = AtomicBooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull("Boolean.FALSE conversion must not be null", fromFalseBool);
        assertFalse("Boolean.FALSE should become AtomicBoolean false", fromFalseBool.get());

        // --------------------------------------------------------------------
        // 4. String conversion (case‑insensitive parsing of Boolean)
        // --------------------------------------------------------------------
        AtomicBoolean fromTrueStr = AtomicBooleanConversions.toAtomicBoolean("true", null);
        assertNotNull("String \"true\" conversion must not be null", fromTrueStr);
        assertTrue("String \"true\" should become AtomicBoolean true", fromTrueStr.get());

        AtomicBoolean fromFalseStr = AtomicBooleanConversions.toAtomicBoolean("false", null);
        assertNotNull("String \"false\" conversion must not be null", fromFalseStr);
        assertFalse("String \"false\" should become AtomicBoolean false", fromFalseStr.get());

        // --------------------------------------------------------------------
        // 5. Numeric conversion (zero → false, non‑zero → true)
        //    The method falls back to the supplied Converter for Number values,
        //    so we provide a mock that mimics the expected behaviour.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // Generic answer for any Number → Boolean conversion
        Answer<Boolean> numberToBoolean = invocation -> {
            Object arg = invocation.getArgument(0);
            if (arg instanceof Number) {
                return ((Number) arg).intValue() != 0;
            }
            // For any other type we simply return Boolean.TRUE (used later)
            return Boolean.TRUE;
        };
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Boolean.class)))
               .thenAnswer(numberToBoolean);

        // Zero → false
        AtomicBoolean fromZero = AtomicBooleanConversions.toAtomicBoolean(Integer.valueOf(0), mockConverter);
        assertNotNull("Zero conversion must not be null", fromZero);
        assertFalse("Zero should become AtomicBoolean false", fromZero.get());
        Mockito.verify(mockConverter).convert(Integer.valueOf(0), Boolean.class);

        // Non‑zero → true
        AtomicBoolean fromNonZero = AtomicBooleanConversions.toAtomicBoolean(Integer.valueOf(42), mockConverter);
        assertNotNull("Non‑zero conversion must not be null", fromNonZero);
        assertTrue("Non‑zero should become AtomicBoolean true", fromNonZero.get());
        Mockito.verify(mockConverter).convert(Integer.valueOf(42), Boolean.class);

        // --------------------------------------------------------------------
        // 6. Fallback to Converter for an unknown type
        // --------------------------------------------------------------------
        Object unknown = new Object();
        // For the unknown object we explicitly define the return value
        Mockito.when(mockConverter.convert(unknown, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean fromConverter = AtomicBooleanConversions.toAtomicBoolean(unknown, mockConverter);
        assertNotNull("Converter‑derived value should not be null", fromConverter);
        assertTrue("Converter returned true, so AtomicBoolean should be true", fromConverter.get());

        // Verify that the mock was invoked exactly as expected for the unknown type
        Mockito.verify(mockConverter).convert(unknown, Boolean.class);
    }
}
