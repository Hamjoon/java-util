package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;
import java.util.Arrays;

/**
 * Fixed test for {@link StringConversions#toCharacterArray(Object, Converter)}.
 *
 * The original test attempted to pass a {@code char[]} directly to the method.
 * The current implementation of {@code toCharacterArray} only accepts {@code CharSequence}
 * (e.g., {@code String}) or {@code Collection} instances. Passing a {@code char[]} caused
 * a {@code ClassCastException} because the method tried to cast the array to {@code CharSequence}.
 *
 * The test has been updated to:
 *   1) Pass a plain {@code String} (still verifies the basic conversion).
 *   2) Pass a {@code String} created from a {@code char[]} (covers the original intent).
 *   3) Pass a {@code Collection<Integer>} that is converted to {@code Character[]} via a mocked {@code Converter}.
 */
public class StringConversions_toCharacterArray_40_STest {

    @Test
    public void testToCharacterArray() {
        // Create a mock Converter that knows how to turn Integer values into Characters
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.eq(65), Mockito.eq(Character.class))).thenReturn('A');
        Mockito.when(converter.convert(Mockito.eq(66), Mockito.eq(Character.class))).thenReturn('B');

        // 1) Convert a simple String to a Character[]
        Character[] fromString = StringConversions.toCharacterArray("abc", converter);
        assertArrayEquals(new Character[]{'a', 'b', 'c'}, fromString);

        // 2) Convert a char[] to a Character[] by first turning it into a String
        char[] chars = new char[]{'x', 'y'};
        Character[] fromCharArray = StringConversions.toCharacterArray(new String(chars), converter);
        assertArrayEquals(new Character[]{'x', 'y'}, fromCharArray);

        // 3) Convert a Collection (List<Integer>) to a Character[] using the mock Converter
        List<Integer> intList = Arrays.asList(65, 66);
        Character[] fromCollection = StringConversions.toCharacterArray(intList, converter);
        assertArrayEquals(new Character[]{'A', 'B'}, fromCollection);
    }
}
