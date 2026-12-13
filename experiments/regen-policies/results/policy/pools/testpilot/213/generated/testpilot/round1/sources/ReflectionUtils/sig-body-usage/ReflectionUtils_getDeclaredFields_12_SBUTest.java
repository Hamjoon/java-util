package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_12_SBUTest {

    // Simple class with a mix of instance and static fields
    static class Sample {
        public int a;
        private String b;
        protected static double c;
    }

    // Subclass that inherits fields from Sample and adds its own
    static class Sub extends Sample {
        public long d;
    }

    @Test
    public void testGetDeclaredFields() throws NoSuchFieldException {
        // ---- Test for Sample ----
        List<Field> sampleFields = ReflectionUtils.getDeclaredFields(Sample.class);
        assertNotNull(sampleFields);
        // Expect exactly the three fields declared in Sample
        assertEquals(3, sampleFields.size());
        assertThat(sampleFields, containsInAnyOrder(
                Sample.class.getDeclaredField("a"),
                Sample.class.getDeclaredField("b"),
                Sample.class.getDeclaredField("c")
        ));

        // ---- Test for Sub (should NOT include inherited fields) ----
        List<Field> subFields = ReflectionUtils.getDeclaredFields(Sub.class);
        assertNotNull(subFields);
        // Only the field declared in Sub should be present
        assertEquals(1, subFields.size());
        assertThat(subFields, containsInAnyOrder(
                Sub.class.getDeclaredField("d")
        ));
    }
}
