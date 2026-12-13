package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFields_14_SDUTest {

    // ----- Test hierarchy ----------------------------------------------------
    static class Base {
        private int baseField;
        protected String protectedBase;
        static long staticBase;               // should be filtered out
    }

    static class Sub extends Base {
        private double subField;
        public static final String staticSub = "ignore"; // should be filtered out
    }

    // ----- Enum with a user‑defined field ------------------------------------
    enum MyEnum {
        ONE(1), TWO(2);
        private final int code;               // should be retained
        MyEnum(int code) { this.code = code; }
    }

    @Test
    public void testGetAllDeclaredFields() {
        // ----- Test class hierarchy -----------------------------------------
        List<Field> subFields = ReflectionUtils.getAllDeclaredFields(Sub.class);
        Set<String> subNames = subFields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toSet());

        // Expected instance fields (including inherited) – static fields must be absent
        assertThat("Sub class fields should contain declared instance fields from hierarchy",
                subNames, containsInAnyOrder("baseField", "protectedBase", "subField"));
        assertThat("Static fields must be filtered out", subNames, not(hasItem("staticBase")));
        assertThat("Static fields must be filtered out", subNames, not(hasItem("staticSub")));

        // ----- Test enum filtering -------------------------------------------
        // Filter out synthetic fields that the compiler adds to enums (name, ordinal)
        List<Field> enumFields = ReflectionUtils.getAllDeclaredFields(MyEnum.class)
                                                .stream()
                                                .filter(f -> !f.isSynthetic())
                                                .collect(Collectors.toList());

        Set<String> enumNames = enumFields.stream()
                                          .map(Field::getName)
                                          .collect(Collectors.toSet());

        // Only the user‑defined field should survive the default filter
        assertThat("Enum should expose only non‑synthetic user fields", enumNames,
                contains("code"));
    }
}
