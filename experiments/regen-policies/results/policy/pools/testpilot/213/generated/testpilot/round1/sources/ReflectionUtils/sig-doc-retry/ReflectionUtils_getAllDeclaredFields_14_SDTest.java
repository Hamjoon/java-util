package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

public class ReflectionUtils_getAllDeclaredFields_14_SDTest {

    // Simple class hierarchy with various field modifiers
    static class Base {
        private int baseInstance;
        protected String baseProtected;
        public static int baseStatic;
    }

    static class Derived extends Base {
        private double derivedInstance;
        public int derivedPublic;
        public static final String DERIVED_STATIC_FINAL = "x";
    }

    // Enum with a regular instance field and static fields that should be filtered out
    enum SampleEnum {
        ONE, TWO;
        private int enumField;
        public static final String ENUM_STATIC = "y";
    }

    @Test
    public void testGetAllDeclaredFields() throws Exception {
        // ----- Test inheritance hierarchy -----
        List<Field> derivedFields = ReflectionUtils.getAllDeclaredFields(Derived.class);

        Field baseInstance = Base.class.getDeclaredField("baseInstance");
        Field baseProtected = Base.class.getDeclaredField("baseProtected");
        Field derivedInstance = Derived.class.getDeclaredField("derivedInstance");
        Field derivedPublic = Derived.class.getDeclaredField("derivedPublic");

        // Expect only non‑static, non‑synthetic fields from both classes
        assertThat(derivedFields, containsInAnyOrder(
                baseInstance,
                baseProtected,
                derivedInstance,
                derivedPublic
        ));

        // ----- Test enum filtering -----
        // ReflectionUtils returns fields from the enum class *and* from java.lang.Enum.
        // We only want the fields that are actually declared in SampleEnum.
        List<Field> enumFields = ReflectionUtils.getAllDeclaredFields(SampleEnum.class)
                                                .stream()
                                                .filter(f -> f.getDeclaringClass() == SampleEnum.class)
                                                .collect(Collectors.toList());

        Field enumField = SampleEnum.class.getDeclaredField("enumField");

        // Only the user‑declared instance field should remain
        assertThat(enumFields, containsInAnyOrder(enumField));
    }
}
