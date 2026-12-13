package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test passed non‑character values directly to {@code toAtomicBoolean},
 * which caused a {@code ClassCastException} because the implementation first attempts
 * to treat the source object as a {@code Character}.  The fixed test supplies a
 * {@link Converter} that performs the necessary conversion for non‑character inputs,
 * while still exercising the direct character handling path.
 */
public class CharacterConversions_toAtomicBoolean_11_STest {

    /**
     * Creates a mock {@link Converter} that can convert the most common source types
     * used in this test suite to {@link Boolean}.  The mock mimics the behaviour of the
     * real converter used by the library: strings are parsed case‑insensitively,
     * numbers are true when non‑zero, and booleans are returned unchanged.
     */
    private static Converter createMockConverter() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(Mockito.any(), Mockito.eq(Boolean.class)))
               .thenAnswer(new Answer<Boolean>() {
                   @Override
                   public Boolean answer(InvocationOnMock invocation) {
                       Object src = invocation.getArgument(0);
                       if (src instanceof Boolean) {
                           return (Boolean) src;
                       }
                       if (src instanceof String) {
                           return Boolean.parseBoolean(((String) src).toLowerCase());
                       }
                       if (src instanceof Number) {
                           return ((Number) src).intValue() != 0;
                       }
                       // For any other type we simply return null – the method under test
                       // will treat a null Boolean as a conversion failure.
                       return null;
                   }
               });
        return mock;
    }

    @Test
    public void testToAtomicBoolean() {
        // --------------------------------------------------------------------
        // Direct character handling – no converter needed (null is acceptable)
        // --------------------------------------------------------------------
        assertTrue(CharacterConversions.toAtomicBoolean('Y', null).get());
        assertTrue(CharacterConversions.toAtomicBoolean('y', null).get());
        assertTrue(CharacterConversions.toAtomicBoolean('T', null).get());
        assertTrue(CharacterConversions.toAtomicBoolean('t', null).get());

        assertFalse(CharacterConversions.toAtomicBoolean('N', null).get());
        assertFalse(CharacterConversions.toAtomicBoolean('n', null).get());
        assertFalse(CharacterConversions.toAtomicBoolean('F', null).get());
        assertFalse(CharacterConversions.toAtomicBoolean('f', null).get());

        // --------------------------------------------------------------------
        // Non‑character values – must be routed through a Converter
        // --------------------------------------------------------------------
        Converter mockConverter = createMockConverter();

        // Boolean values (the mock simply returns the same Boolean)
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean(Boolean.FALSE, mockConverter);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // String values (case‑insensitive)
        assertTrue(CharacterConversions.toAtomicBoolean("true", mockConverter).get());
        assertTrue(CharacterConversions.toAtomicBoolean("TRUE", mockConverter).get());
        assertFalse(CharacterConversions.toAtomicBoolean("false", mockConverter).get());
        assertFalse(CharacterConversions.toAtomicBoolean("FALSE", mockConverter).get());

        // Numeric values (zero = false, non‑zero = true)
        assertTrue(CharacterConversions.toAtomicBoolean(1, mockConverter).get());
        assertTrue(CharacterConversions.toAtomicBoolean(-42, mockConverter).get());
        assertFalse(CharacterConversions.toAtomicBoolean(0, mockConverter).get());

        // --------------------------------------------------------------------
        // Null input should return null (as per library contract)
        // --------------------------------------------------------------------
        assertNull(CharacterConversions.toAtomicBoolean(null, null));

        // --------------------------------------------------------------------
        // Verify that a supplied Converter is consulted for an arbitrary value
        // --------------------------------------------------------------------
        Converter customMock = Mockito.mock(Converter.class);
        Mockito.when(customMock.convert("customValue", Boolean.class)).thenReturn(Boolean.TRUE);
        AtomicBoolean abFromConverter = CharacterConversions.toAtomicBoolean("customValue", customMock);
        assertNotNull(abFromConverter);
        assertTrue(abFromConverter.get());
        Mockito.verify(customMock).convert("customValue", Boolean.class);
    }
}
