package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

public class ReflectionUtils_getAllDeclaredFields_13_SBUTest {

    // ----- Test hierarchy ----------------------------------------------------
    public static class BaseClass {
        public int basePublic;
        protected String baseProtected;
        private double basePrivate;
    }

    public static class SubClass extends BaseClass {
        public long subPublic;
        private static final int SUB_STATIC = 42;
    }
    // ------------------------------------------------------------------------

    @Test
    public void testGetAllDeclaredFields() {
        // Act: retrieve all declared fields (including inherited) for SubClass
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class);

        // Collect the field names for easier assertion
        Set<String> fieldNames = fields.stream()
                                       .map(Field::getName)
                                       .collect(Collectors.toSet());

        // Expected field names from the whole hierarchy (static fields are not returned by
        // ReflectionUtils.getAllDeclaredFields, so we only assert the instance fields)
        assertThat(fieldNames,
                containsInAnyOrder(
                        "basePublic",
                        "baseProtected",
                        "basePrivate",
                        "subPublic"
                ));
    }
}
