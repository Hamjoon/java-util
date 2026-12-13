package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.TreeSet;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link Converter#isCollectionConversionSupported(Class, Class)}.
 */
public class Converter_isCollectionConversionSupported_4_STest {

    @Test
    public void testIsCollectionConversionSupported() {
        // The Converter now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // Positive cases – source and target are collection‑compatible
        assertThat(converter.isCollectionConversionSupported(ArrayList.class, HashSet.class), is(true));
        assertThat(converter.isCollectionConversionSupported(LinkedList.class, TreeSet.class), is(true));
        assertThat(converter.isCollectionConversionSupported(ArrayList.class, List.class), is(true));
        assertThat(converter.isCollectionConversionSupported(Set.class, HashSet.class), is(true));
        assertThat(converter.isCollectionConversionSupported(String[].class, List.class), is(true));
        assertThat(converter.isCollectionConversionSupported(int[].class, Set.class), is(true));

        // Negative cases – source or target is not a collection type
        assertThat(converter.isCollectionConversionSupported(String.class, List.class), is(false));
        assertThat(converter.isCollectionConversionSupported(ArrayList.class, String.class), is(false));
        assertThat(converter.isCollectionConversionSupported(Map.class, List.class), is(false));
        assertThat(converter.isCollectionConversionSupported(List.class, Map.class), is(false));
        assertThat(converter.isCollectionConversionSupported(Integer.class, Set.class), is(false));

        // Edge cases – null arguments (the method is expected to return false rather than throw)
        assertThat(converter.isCollectionConversionSupported(null, List.class), is(false));
        assertThat(converter.isCollectionConversionSupported(List.class, null), is(false));
        assertThat(converter.isCollectionConversionSupported(null, null), is(false));
    }
}
