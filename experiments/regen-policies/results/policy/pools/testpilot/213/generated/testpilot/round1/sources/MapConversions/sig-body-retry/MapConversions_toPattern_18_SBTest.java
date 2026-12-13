package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class MapConversions_toPattern_18_SBTest {

    @Test
    public void testToPattern() {
        // Arrange – a real Converter instance (the library’s default implementation)
        Converter converter = new Converter(new ConverterOptions());

        // Act & Assert – conversion from a plain String should yield a compiled Pattern
        String regex = "a+b*c?";
        Pattern fromString = MapConversions.toPattern(regex, converter);
        assertNotNull("Pattern should not be null when converting from a String", fromString);
        assertEquals("Pattern source should match the original regex string", regex, fromString.pattern());

        // Act & Assert – when a Pattern is supplied it should be returned unchanged (same instance)
        Pattern original = Pattern.compile("\\d+", Pattern.CASE_INSENSITIVE);
        Pattern fromPattern = MapConversions.toPattern(original, converter);
        assertSame("When a Pattern is supplied, the same instance should be returned", original, fromPattern);
    }
}
