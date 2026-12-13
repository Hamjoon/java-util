package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.EnumSet;
import java.util.List;
import java.util.Arrays;

public class EnumConversions_toEnumSet_2_SBTest {

    private enum SampleEnum { A, B, C }

    @Test
    public void testToEnumSet() {
        // ----- collection input -----
        List<SampleEnum> list = Arrays.asList(SampleEnum.A, SampleEnum.C);
        EnumSet<SampleEnum> fromCollection = EnumConversions.toEnumSet(list, null, SampleEnum.class);
        assertEquals(EnumSet.of(SampleEnum.A, SampleEnum.C), fromCollection);

        // ----- array input -----
        SampleEnum[] array = new SampleEnum[]{ SampleEnum.B };
        EnumSet<SampleEnum> fromArray = EnumConversions.toEnumSet(array, null, SampleEnum.class);
        assertEquals(EnumSet.of(SampleEnum.B), fromArray);

        // ----- invalid target (not an enum) -----
        try {
            EnumConversions.toEnumSet(list, null, String.class);
            fail("Expected IllegalArgumentException for non‑enum target type");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("must be an Enum"));
        }

        // ----- invalid source (neither Collection nor Array) -----
        try {
            EnumConversions.toEnumSet("not a collection", null, SampleEnum.class);
            fail("Expected IllegalArgumentException for invalid source type");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Source must be a Collection or Array"));
        }
    }
}
