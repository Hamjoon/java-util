package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link BooleanConversions#toCharacter(Object, Converter)}.
 */
public class BooleanConversions_toCharacter_12_STest {

    /**
     * Creates a mock {@link Converter} that safely handles the internal calls made by
     * {@link BooleanConversions#toCharacter(Object, Converter)}.  The mock returns an empty
     * options map (the method only needs a non‑null value) and can be further stubbed for
     * specific conversions when required.
     */
    private static Converter createLenientMock() {
        Converter mock = Mockito.mock(Converter.class);
        // BooleanConversions calls getOptions() unconditionally; return an empty map.
        Mockito.when(mock.getOptions()).thenReturn(Collections.emptyMap());
        // By default, any convert(..) call that we haven't explicitly stubbed will return null.
        // This is fine for the cases where the conversion logic does not rely on the converter.
        return mock;
    }

    @Test
    public void testToCharacter() {
        // A single mock converter used for all calls – it satisfies the internal
        // getOptions() requirement and can be stubbed for the custom‑object case.
        Converter mockConverter = createLenientMock();

        // Boolean true → 'Y'
        assertEquals('Y', BooleanConversions.toCharacter(Boolean.TRUE, mockConverter));

        // Boolean false → 'N'
        assertEquals('N', BooleanConversions.toCharacter(Boolean.FALSE, mockConverter));

        // String → first character
        assertEquals('a', BooleanConversions.toCharacter("abc", mockConverter));

        // Number (Integer) → char value of the number
        assertEquals('B', BooleanConversions.toCharacter(Integer.valueOf(66), mockConverter));

        // null input → null character (represented by '\0')
        assertEquals('\0', BooleanConversions.toCharacter(null, mockConverter));

        // Custom object – conversion delegated to the supplied Converter
        Object custom = new Object();
        Mockito.when(mockConverter.convert(custom, Character.class)).thenReturn('Z');

        assertEquals('Z', BooleanConversions.toCharacter(custom, mockConverter));

        // Verify that the converter was actually invoked for the custom object
        Mockito.verify(mockConverter).convert(custom, Character.class);
        // Also verify that getOptions() was called (the method does this internally)
        Mockito.verify(mockConverter, Mockito.atLeastOnce()).getOptions();
    }
}
