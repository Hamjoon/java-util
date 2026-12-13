package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_6_SDTest {

    /** Simple source type used only for this test – no built‑in conversion exists for it. */
    public static class SourceA { }

    /** Simple target type used only for this test – no built‑in conversion exists for it. */
    public static class TargetB { }

    @Test
    public void testAddConversion() {
        // --------------------------------------------------------------------
        // 1️⃣  Add a first conversion and verify that the previous conversion
        //     returned by addConversion is null (i.e. there was no conversion
        //     registered before).
        // --------------------------------------------------------------------
        SourceA source = new SourceA();

        @SuppressWarnings("unchecked")
        Convert<TargetB> firstConvert = (Convert<TargetB>) Mockito.mock(Convert.class);
        TargetB firstResult = new TargetB();
        Mockito.when(firstConvert.convert(Mockito.any(SourceA.class),
                                          Mockito.any(DefaultConverterOptions.class)))
               .thenReturn(firstResult);

        Convert<?> previous1 = Converter.addConversion(SourceA.class, TargetB.class, firstConvert);
        assertNull("First registration should return null as there was no previous conversion", previous1);

        // Verify that the newly registered conversion is actually used by Converter.convert(...)
        TargetB obtained1 = Converter.convert(source, TargetB.class);
        assertSame("Converter should return the object produced by the first Convert implementation",
                   firstResult, obtained1);
        Mockito.verify(firstConvert, Mockito.times(1))
               .convert(Mockito.eq(source), Mockito.any(DefaultConverterOptions.class));

        // --------------------------------------------------------------------
        // 2️⃣  Add a second conversion for the same source/target pair.
        //     The method must return the previously registered conversion
        //     (the first mock) and the new conversion must replace the old one.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<TargetB> secondConvert = (Convert<TargetB>) Mockito.mock(Convert.class);
        TargetB secondResult = new TargetB();
        Mockito.when(secondConvert.convert(Mockito.any(SourceA.class),
                                           Mockito.any(DefaultConverterOptions.class)))
               .thenReturn(secondResult);

        Convert<?> previous2 = Converter.addConversion(SourceA.class, TargetB.class, secondConvert);
        assertSame("Second registration should return the first Convert implementation",
                   firstConvert, previous2);

        // Verify that the new conversion is now the one used.
        TargetB obtained2 = Converter.convert(source, TargetB.class);
        assertSame("Converter should now return the object produced by the second Convert implementation",
                   secondResult, obtained2);
        Mockito.verify(secondConvert, Mockito.times(1))
               .convert(Mockito.eq(source), Mockito.any(DefaultConverterOptions.class));

        // --------------------------------------------------------------------
        // 3️⃣  Clean up – restore the original state so other tests are not affected.
        // --------------------------------------------------------------------
        Converter.addConversion(SourceA.class, TargetB.class, null);
    }
}
