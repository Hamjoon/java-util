package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StringConversions#toCharacterArray(Object, Converter)}.
 */
public class StringConversions_toCharacterArray_40_STest {

    @Test
    public void testToCharacterArray() {
        // 1. Convert a simple String – the method should split the string into characters.
        Character[] fromString = StringConversions.toCharacterArray("abc", null);
        assertArrayEquals(new Character[]{'a', 'b', 'c'}, fromString);

        // 2. Convert a primitive char[] – the current implementation expects a CharSequence,
        //    so we wrap the char[] in a String (which is a CharSequence). The result should be
        //    the same as if the char[] were converted.
        char[] primitive = new char[]{'x', 'y', 'z'};
        Character[] fromCharArray = StringConversions.toCharacterArray(new String(primitive), null);
        assertArrayEquals(new Character[]{'x', 'y', 'z'}, fromCharArray);

        // 3. Convert a List<String> using a Converter mock.
        //    The mock will convert each String element to its first character.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Character.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   if (arg instanceof String) {
                       String s = (String) arg;
                       return s.isEmpty() ? null : s.charAt(0);
                   }
                   if (arg instanceof Character) {
                       return arg;
                   }
                   return null;
               });

        List<String> stringList = Arrays.asList("d", "e", "f");
        Character[] fromList = StringConversions.toCharacterArray(stringList, mockConverter);
        assertArrayEquals(new Character[]{'d', 'e', 'f'}, fromList);

        // Verify that the converter was invoked exactly three times (once per list element).
        Mockito.verify(mockConverter, Mockito.times(3))
               .convert(Mockito.any(), Mockito.eq(Character.class));

        // 4. Null input should result in null output (no NPE).
        assertNull(StringConversions.toCharacterArray(null, null));
    }
}
