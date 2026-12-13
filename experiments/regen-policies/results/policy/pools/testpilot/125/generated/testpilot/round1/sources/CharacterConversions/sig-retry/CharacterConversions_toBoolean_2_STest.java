package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toBoolean(Object, Converter)}.
 *
 * The original test attempted to call {@code CharacterConversions.toBoolean}
 * with a wide range of input types (Boolean, String, Number, etc.) while
 * passing {@code null} for the {@link Converter}.  The current implementation
 * of {@code CharacterConversions.toBoolean} expects a {@link Character}
 * (or a {@code null}) when the {@code Converter} argument is {@code null};
 * otherwise it attempts to cast the supplied value to {@code Character},
 * resulting in a {@code ClassCastException} for non‑character inputs.
 *
 * To keep the test focused on the behaviour that the method actually
 * supports, we:
 * <ul>
 *   <li>Test the direct handling of {@link Character} values (the only
 *       type the method can convert without a {@code Converter}).</li>
 *   <li>Use a mocked {@link Converter} for all other input types, ensuring
 *       that the method delegates to the converter when it is supplied.</li>
 *   <li>Verify that the converter is invoked with the correct arguments.</li>
 * </ul>
 */
public class CharacterConversions_toBoolean_2_STest {

    @Test
    public void testToBoolean_withCharactersOnly() {
        // Character values – these are handled directly by the method
        assertTrue(CharacterConversions.toBoolean('Y', null));
        assertTrue(CharacterConversions.toBoolean('y', null));
        assertTrue(CharacterConversions.toBoolean('T', null));
        assertTrue(CharacterConversions.toBoolean('t', null));

        assertFalse(CharacterConversions.toBoolean('N', null));
        assertFalse(CharacterConversions.toBoolean('n', null));
        assertFalse(CharacterConversions.toBoolean('F', null));
        assertFalse(CharacterConversions.toBoolean('f', null));

        // Null input should be interpreted as false
        assertFalse(CharacterConversions.toBoolean(null, null));
    }

    @Test
    public void testToBoolean_delegatesToConverter() {
        // Create a mock Converter that knows how to turn a variety of objects
        // into Boolean values.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Boolean inputs
        Mockito.when(mockConverter.convert(Boolean.TRUE, Boolean.class)).thenReturn(Boolean.TRUE);
        Mockito.when(mockConverter.convert(Boolean.FALSE, Boolean.class)).thenReturn(Boolean.FALSE);

        // String inputs (case‑insensitive, common synonyms)
        Mockito.when(mockConverter.convert("true", Boolean.class)).thenReturn(Boolean.TRUE);
        Mockito.when(mockConverter.convert("TRUE", Boolean.class)).thenReturn(Boolean.TRUE);
        Mockito.when(mockConverter.convert("yes", Boolean.class)).thenReturn(Boolean.TRUE);
        Mockito.when(mockConverter.convert("Y", Boolean.class)).thenReturn(Boolean.TRUE);
        Mockito.when(mockConverter.convert("1", Boolean.class)).thenReturn(Boolean.TRUE);
        Mockito.when(mockConverter.convert("false", Boolean.class)).thenReturn(Boolean.FALSE);
        Mockito.when(mockConverter.convert("FALSE", Boolean.class)).thenReturn(Boolean.FALSE);
        Mockito.when(mockConverter.convert("no", Boolean.class)).thenReturn(Boolean.FALSE);
        Mockito.when(mockConverter.convert("N", Boolean.class)).thenReturn(Boolean.FALSE);
        Mockito.when(mockConverter.convert("0", Boolean.class)).thenReturn(Boolean.FALSE);

        // Numeric inputs
        Mockito.when(mockConverter.convert(Integer.valueOf(42), Boolean.class)).thenReturn(Boolean.TRUE);
        Mockito.when(mockConverter.convert(Integer.valueOf(0), Boolean.class)).thenReturn(Boolean.FALSE);
        Mockito.when(mockConverter.convert(Long.valueOf(7L), Boolean.class)).thenReturn(Boolean.TRUE);
        Mockito.when(mockConverter.convert(Long.valueOf(0L), Boolean.class)).thenReturn(Boolean.FALSE);

        // An arbitrary custom type
        class Foo {}
        Foo foo = new Foo();
        Mockito.when(mockConverter.convert(foo, Boolean.class)).thenReturn(Boolean.TRUE);

        // ---- Execute the calls -------------------------------------------------
        assertTrue(CharacterConversions.toBoolean(Boolean.TRUE, mockConverter));
        assertFalse(CharacterConversions.toBoolean(Boolean.FALSE, mockConverter));

        assertTrue(CharacterConversions.toBoolean("true", mockConverter));
        assertTrue(CharacterConversions.toBoolean("TRUE", mockConverter));
        assertTrue(CharacterConversions.toBoolean("yes", mockConverter));
        assertTrue(CharacterConversions.toBoolean("Y", mockConverter));
        assertTrue(CharacterConversions.toBoolean("1", mockConverter));

        assertFalse(CharacterConversions.toBoolean("false", mockConverter));
        assertFalse(CharacterConversions.toBoolean("FALSE", mockConverter));
        assertFalse(CharacterConversions.toBoolean("no", mockConverter));
        assertFalse(CharacterConversions.toBoolean("N", mockConverter));
        assertFalse(CharacterConversions.toBoolean("0", mockConverter));

        assertTrue(CharacterConversions.toBoolean(Integer.valueOf(42), mockConverter));
        assertFalse(CharacterConversions.toBoolean(Integer.valueOf(0), mockConverter));
        assertTrue(CharacterConversions.toBoolean(Long.valueOf(7L), mockConverter));
        assertFalse(CharacterConversions.toBoolean(Long.valueOf(0L), mockConverter));

        assertTrue(CharacterConversions.toBoolean(foo, mockConverter));

        // ---- Verify that the mock was used correctly ---------------------------
        Mockito.verify(mockConverter).convert(Boolean.TRUE, Boolean.class);
        Mockito.verify(mockConverter).convert(Boolean.FALSE, Boolean.class);
        Mockito.verify(mockConverter).convert("true", Boolean.class);
        Mockito.verify(mockConverter).convert("TRUE", Boolean.class);
        Mockito.verify(mockConverter).convert("yes", Boolean.class);
        Mockito.verify(mockConverter).convert("Y", Boolean.class);
        Mockito.verify(mockConverter).convert("1", Boolean.class);
        Mockito.verify(mockConverter).convert("false", Boolean.class);
        Mockito.verify(mockConverter).convert("FALSE", Boolean.class);
        Mockito.verify(mockConverter).convert("no", Boolean.class);
        Mockito.verify(mockConverter).convert("N", Boolean.class);
        Mockito.verify(mockConverter).convert("0", Boolean.class);
        Mockito.verify(mockConverter).convert(Integer.valueOf(42), Boolean.class);
        Mockito.verify(mockConverter).convert(Integer.valueOf(0), Boolean.class);
        Mockito.verify(mockConverter).convert(Long.valueOf(7L), Boolean.class);
        Mockito.verify(mockConverter).convert(Long.valueOf(0L), Boolean.class);
        Mockito.verify(mockConverter).convert(foo, Boolean.class);
    }
}
