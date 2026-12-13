package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFields_13_SDUTest {

    // ----- Test hierarchy ----------------------------------------------------
    static class Base {
        private int baseField;
        protected String protectedBase;
        static long staticBase;               // should be filtered out
    }

    static class Sub extends Base {
        private double subField;
        public boolean publicSub;
        static String staticSub;              // should be filtered out
    }

    // ----- Enum with a custom field -----------------------------------------
    enum MyEnum {
        A(1), B(2);
        private final int code;               // should be included
        MyEnum(int c) { this.code = c; }
    }

    @Test
    public void testGetAllDeclaredFields() {
        // ----- Test class hierarchy (Sub) ------------------------------------
        List<Field> subFields = ReflectionUtils.getAllDeclaredFields(Sub.class);
        Set<String> subNames = subFields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toSet());

        // Expected instance fields from both Sub and Base
        assertThat(subNames, hasItems("baseField", "protectedBase", "subField", "publicSub"));
        // Static fields must be filtered out
        assertThat(subNames, not(hasItem("staticBase")));
        assertThat(subNames, not(hasItem("staticSub")));

        // ----- Test enum (MyEnum) -------------------------------------------
        List<Field> enumFields = ReflectionUtils.getAllDeclaredFields(MyEnum.class);
        Set<String> enumNames = enumFields.stream()
                                          .map(Field::getName)
                                          .collect(Collectors.toSet());

        // Custom enum field should be present
        assertThat(enumNames, hasItem("code"));
        // Internal enum machinery fields must be filtered out
        assertThat(enumNames, not(hasItem("hash")));
        assertThat(enumNames, not(hasItem("ordinal")));
        assertThat(enumNames, not(hasItem("$VALUES")));
        assertThat(enumNames, not(hasItem("internal")));
    }
}
