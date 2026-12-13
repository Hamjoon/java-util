package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;

/**
 * Tests for {@link EnumConversions#toEnumSet(Object, Converter, Class)}.
 */
public class EnumConversions_toEnumSet_2_STest {

    private enum SampleEnum { A, B, C }

    @Test
    public void testToEnumSet() {
        // ----- Scenario 1: Convert a Collection of String values to an EnumSet -----
        Collection<String> stringValues = Arrays.asList("A", "B");

        // Mock a Converter that knows how to turn a String into the corresponding enum constant
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("A", SampleEnum.class)).thenReturn(SampleEnum.A);
        Mockito.when(converter.convert("B", SampleEnum.class)).thenReturn(SampleEnum.B);

        EnumSet<SampleEnum> resultFromCollection = EnumConversions.toEnumSet(stringValues, converter, SampleEnum.class);

        // Verify that the resulting EnumSet contains exactly A and B (order is irrelevant)
        assertThat(resultFromCollection, Matchers.containsInAnyOrder(SampleEnum.A, SampleEnum.B));

        // ----- Scenario 2: Pass an already‑constructed EnumSet (should be returned unchanged) -----
        EnumSet<SampleEnum> originalSet = EnumSet.of(SampleEnum.C);
        EnumSet<SampleEnum> resultFromEnumSet = EnumConversions.toEnumSet(originalSet, converter, SampleEnum.class);

        // The method should return a set equal to the original one
        assertEquals(originalSet, resultFromEnumSet);
        // Ensure it is the same type (EnumSet) and not a different implementation
        assertTrue(resultFromEnumSet instanceof EnumSet);
    }
}
