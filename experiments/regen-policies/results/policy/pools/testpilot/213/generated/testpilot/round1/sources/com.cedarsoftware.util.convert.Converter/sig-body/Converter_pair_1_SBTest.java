package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_pair_1_SBTest {

    @Test
    public void testPair() {
        // Arrange – define source and target classes
        Class<?> source = String.class;
        Class<?> target = Integer.class;

        // Act – obtain a ConversionPair from the static factory method
        Converter.ConversionPair pair = Converter.pair(source, target);

        // Assert – the pair should not be null and must contain the exact classes supplied
        assertNotNull("ConversionPair should not be null", pair);
        assertEquals("Source class should match the one supplied", source, pair.getSource());
        assertEquals("Target class should match the one supplied", target, pair.getTarget());
    }
}
