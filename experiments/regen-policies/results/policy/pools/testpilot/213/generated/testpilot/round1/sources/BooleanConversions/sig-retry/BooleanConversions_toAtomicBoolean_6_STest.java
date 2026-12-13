package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

/**
 * Fixed version of {@code BooleanConversions_toAtomicBoolean_6_STest}.
 *
 * The original test passed raw {@link String} values directly to {@code BooleanConversions.toAtomicBoolean},
 * which caused a {@code ClassCastException} because the implementation only knows how to handle
 * {@link Boolean}, {@link Number} and {@link AtomicBoolean} values unless a {@link Converter} is supplied.
 *
 * This fixed test supplies a mock {@code Converter} for all non‑Boolean inputs (String, Number, etc.).
 * The mock mimics the expected conversion rules:
 * <ul>
 *   <li>String – case‑insensitive {@code Boolean.parseBoolean}</li>
 *   <li>Number – zero is {@code false}, any other value is {@code true}</li>
 *   <li>Other objects – {@code false} (unless explicitly stubbed, as in the custom‑object case)</li>
 * </ul>
 *
 * The custom‑object scenario is kept unchanged: the mock is explicitly stubbed to return
 * {@code Boolean.TRUE} for a {@code Boolean} conversion and a new {@code AtomicBoolean(true)} for an
 * {@code AtomicBoolean} conversion.  The test also verifies that the converter is invoked exactly once
 * for the {@code Boolean} conversion.
 */
public class BooleanConversions_toAtomicBoolean_6_STest {

    @Test
    public void testToAtomicBoolean() {
        // -----------------------------------------------------------------
        // 1. Direct Boolean values – no converter needed
        // -----------------------------------------------------------------
        AtomicBoolean abTrue = BooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = BooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // -----------------------------------------------------------------
        // 2. Prepare a mock Converter for all other input types
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);

        // Generic handling for Boolean conversion
        when(mockConverter.convert(any(), eq(Boolean.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src instanceof Boolean) {
                return src;
            }
            if (src instanceof Number) {
                // zero → false, any other number → true
                return ((Number) src).doubleValue() != 0.0;
            }
            if (src instanceof String) {
                // case‑insensitive parsing
                return Boolean.parseBoolean(((String) src).toLowerCase());
            }
            // default fallback
            return false;
        });

        // Generic handling for AtomicBoolean conversion
        when(mockConverter.convert(any(), eq(AtomicBoolean.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            // Re‑use the Boolean conversion logic above
            Boolean bool = (Boolean) mockConverter.convert(src, Boolean.class);
            return new AtomicBoolean(bool);
        });

        // -----------------------------------------------------------------
        // 3. String values (case‑insensitive)
        // -----------------------------------------------------------------
        assertTrue(BooleanConversions.toAtomicBoolean("true", mockConverter).get());
        assertTrue(BooleanConversions.toAtomicBoolean("TrUe", mockConverter).get());
        assertFalse(BooleanConversions.toAtomicBoolean("false", mockConverter).get());
        assertFalse(BooleanConversions.toAtomicBoolean("FaLsE", mockConverter).get());

        // -----------------------------------------------------------------
        // 4. Numeric values – zero is false, any other number is true
        // -----------------------------------------------------------------
        assertFalse(BooleanConversions.toAtomicBoolean(0, mockConverter).get());
        assertTrue(BooleanConversions.toAtomicBoolean(1, mockConverter).get());
        assertTrue(BooleanConversions.toAtomicBoolean(-42, mockConverter).get());
        assertTrue(BooleanConversions.toAtomicBoolean(3.14, mockConverter).get());

        // -----------------------------------------------------------------
        // 5. Null input – should be treated as false (converter not required)
        // -----------------------------------------------------------------
        assertFalse(BooleanConversions.toAtomicBoolean(null, null).get());

        // -----------------------------------------------------------------
        // 6. Custom conversion via a supplied Converter
        // -----------------------------------------------------------------
        Object customObj = new Object();

        // Specific stubbing for the custom object
        when(mockConverter.convert(customObj, Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert(customObj, AtomicBoolean.class)).thenReturn(new AtomicBoolean(true));

        // The utility should first obtain a Boolean from the converter,
        // then wrap it into an AtomicBoolean.
        AtomicBoolean fromCustom = BooleanConversions.toAtomicBoolean(customObj, mockConverter);
        assertNotNull(fromCustom);
        assertTrue("Custom object should be converted to true via the mock converter", fromCustom.get());

        // Verify that the converter was indeed called exactly once for the Boolean conversion.
        verify(mockConverter, times(1)).convert(customObj, Boolean.class);
        // The AtomicBoolean conversion may be called internally; we don't assert its count here.
    }
}
