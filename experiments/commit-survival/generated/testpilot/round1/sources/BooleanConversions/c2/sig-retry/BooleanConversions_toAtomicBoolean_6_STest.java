package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

/**
 * Fixed test for {@link BooleanConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test passed raw {@link String} and {@link Number} values directly to the method.
 * {@code BooleanConversions.toAtomicBoolean} expects the source value to be a {@link Boolean}
 * or to be converted via the supplied {@link Converter}.  Supplying a raw {@code String}
 * caused a {@code ClassCastException}.  This version supplies a mock {@code Converter}
 * that knows how to turn the supported test inputs into {@code Boolean}s, allowing the
 * method to be exercised correctly.
 */
public class BooleanConversions_toAtomicBoolean_6_STest {

    @Test
    public void testToAtomicBoolean() {
        // --------------------------------------------------------------------
        // 1.  Direct Boolean values – no converter needed (null is acceptable)
        // --------------------------------------------------------------------
        AtomicBoolean abTrue = BooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertTrue("Boolean.TRUE should produce true", abTrue.get());

        AtomicBoolean abFalse = BooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertFalse("Boolean.FALSE should produce false", abFalse.get());

        // --------------------------------------------------------------------
        // 2.  Prepare a mock Converter that can handle String, Number and
        //     arbitrary custom types for the remaining test cases.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Answer<Boolean> conversionAnswer = invocation -> {
            Object src = invocation.getArgument(0);
            // Convert Strings using Boolean.parseBoolean (case‑insensitive)
            if (src instanceof String) {
                return Boolean.parseBoolean((String) src);
            }
            // Convert Numbers: zero → false, any other value → true
            if (src instanceof Number) {
                return ((Number) src).intValue() != 0;
            }
            // If the source is already a Boolean, just return it
            if (src instanceof Boolean) {
                return (Boolean) src;
            }
            // For any other type, return false (the test only uses a custom type
            // that we explicitly stub below)
            return false;
        };
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Boolean.class)))
               .thenAnswer(conversionAnswer);

        // --------------------------------------------------------------------
        // 3.  String values – conversion performed by the mock
        // --------------------------------------------------------------------
        AtomicBoolean abStringTrue = BooleanConversions.toAtomicBoolean("true", mockConverter);
        assertTrue("String \"true\" should convert to true", abStringTrue.get());

        AtomicBoolean abStringFalse = BooleanConversions.toAtomicBoolean("false", mockConverter);
        assertFalse("String \"false\" should convert to false", abStringFalse.get());

        // --------------------------------------------------------------------
        // 4.  Numeric values – conversion performed by the mock
        // --------------------------------------------------------------------
        AtomicBoolean abZero = BooleanConversions.toAtomicBoolean(Integer.valueOf(0), mockConverter);
        assertFalse("Zero should convert to false", abZero.get());

        AtomicBoolean abNonZero = BooleanConversions.toAtomicBoolean(Integer.valueOf(123), mockConverter);
        assertTrue("Non‑zero number should convert to true", abNonZero.get());

        // --------------------------------------------------------------------
        // 5.  Null handling – the method treats null as false when no converter
        // --------------------------------------------------------------------
        AtomicBoolean abNull = BooleanConversions.toAtomicBoolean(null, null);
        assertFalse("Null should result in false", abNull.get());

        // --------------------------------------------------------------------
        // 6.  Custom type conversion – explicitly stub the mock for this case
        // --------------------------------------------------------------------
        class CustomType {}
        CustomType custom = new CustomType();

        // The generic answer above would return false for unknown types,
        // so we override the behaviour for this specific instance.
        Mockito.when(mockConverter.convert(custom, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abCustom = BooleanConversions.toAtomicBoolean(custom, mockConverter);
        assertTrue("Custom type should be converted to true via the mock", abCustom.get());

        // --------------------------------------------------------------------
        // 7.  Verify interaction count with the mock
        // --------------------------------------------------------------------
        // Expected calls:
        //   "true", "false", 0, 123, custom  → 5 invocations
        Mockito.verify(mockConverter, Mockito.times(5))
               .convert(Mockito.any(), Mockito.eq(Boolean.class));
    }
}
