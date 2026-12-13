import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllDeclaredFields_Test {

    class SubSample extends SampleClass {

        private double subField;
    }

    /* -----------------------------------------------------------
       Helper classes used by the tests
       -----------------------------------------------------------
    */
    static class SampleClass {

        private int instanceField1;

        protected String instanceField2;

        // should be filtered out by the default filter
        public static long staticField;

        // also filtered out
        private static final int CONSTANT = 42;
    }

    static class ClassWithStaticAndInstanceFields {

        private int instanceField;

        public static final String STATIC_FIELD = "X";
    }

    static class ClassWithMultipleFields {

        private int aField;

        private int bField;

        private int cField;
    }

    static class EmptyClass {
    }

    static class SuperClass {

        private int superField;
    }

    static class SubClass extends SuperClass {

        private int subField;
    }

    static class GrandSubClass extends SubClass {

        private int grandSubField;
    }

    static class SubclassWithHiddenField extends SuperClass {

        // hides field with same name in superclass (if any)
        private int hidden;
    }

    static class SuperWithHiddenField {

        private int hidden;
    }

    static class SubclassWithHiddenField2 extends SuperWithHiddenField {

        // hides the superclass field
        private int hidden;
    }

//     class SubSample extends SampleClass {

        private double subField;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the internal field cache so that each test runs with a clean slate.
//         ReflectionUtils.setClassFieldsCache(new ConcurrentHashMap<>());
    }

//     @Test
//     void testNullClassThrowsException() {
//         Predicate<Field> anyPredicate = f -> true;
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getAllDeclaredFields(null, anyPredicate));
//         assertTrue(thrown.getMessage().contains("class cannot be null"));
//     }

//     @Test
//     void testNullPredicateThrowsException() {
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getAllDeclaredFields(SampleClass.class, null));
//         assertTrue(thrown.getMessage().contains("fieldFilter cannot be null"));
//     }

//     @Test
//     void testDefaultFilterExcludesStaticFields() {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.SampleClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // Verify that only the two instance fields are present
//         assertEquals(2, fields.size(), "Default filter should exclude static members");
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("instanceField1")));
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("instanceField2")));
//         assertFalse(fields.stream().anyMatch(f -> f.getName().equals("staticField")));
//         assertFalse(fields.stream().anyMatch(f -> f.getName().equals("CONSTANT")));
//     }

//     @Test
//     void testCustomPredicateIncludesAllFields() {
//         // Custom predicate that accepts every field
//         Predicate<Field> acceptAll = f -> true;
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.SampleClass.class, acceptAll);
//         // All four declared fields should be returned
//         assertEquals(4, fields.size(), "Custom predicate should include static fields as well");
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("instanceField1")));
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("instanceField2")));
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("staticField")));
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("CONSTANT")));
//     }

//     @Test
//     void testInheritanceCollectsSuperclassFields() {
//         // Subclass that adds its own field
//         class SubSample extends SampleClass {
// 
//             private double subField;
//         }
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubSample.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // Should contain the two instance fields from SampleClass + subField
//         assertEquals(3, fields.size(), "Fields from super‑class should be collected as well");
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("instanceField1")));
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("instanceField2")));
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("subField")));
//     }

//     @Test
//     void testEnumSpecificExclusions() {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(TestEnum.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // No user‑declared fields, and all synthetic enum fields are filtered out
//         assertTrue(fields.isEmpty(), "Enum synthetic fields should be filtered out, resulting in an empty list");
//     }

    /* -----------------------------------------------------------
    Custom predicate filtering
    -----------------------------------------------------------
     */
//     @Test
//     void testCustomPredicateExcludesFieldsStartingWithA() {
//         Predicate<Field> predicate = f -> !f.getName().startsWith("a");
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.ClassWithMultipleFields.class, predicate);
//         // aField should be filtered out, bField and cField remain
//         assertEquals(2, fields.size());
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("bField")));
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("cField")));
//         assertFalse(fields.stream().anyMatch(f -> f.getName().equals("aField")));
//     }

//     @Test
//     void testCustomPredicateAlwaysTrueIncludesStaticFields() {
//         Predicate<Field> alwaysTrue = f -> true;
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.ClassWithStaticAndInstanceFields.class, alwaysTrue);
//         assertEquals(2, fields.size());
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("instanceField")));
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("STATIC_FIELD")));
//     }

//     @Test
//     void testCustomPredicateAlwaysFalseReturnsEmptyList() {
//         Predicate<Field> alwaysFalse = f -> false;
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.ClassWithMultipleFields.class, alwaysFalse);
//         assertTrue(fields.isEmpty(), "Predicate that always returns false should yield an empty list");
//     }

//     @Test
//     void testMultipleInheritanceLevelsOrder() {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.GrandSubClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // Expected order: grandSubField, subField, superField
//         assertEquals(3, fields.size());
//         assertEquals("grandSubField", fields.get(0).getName());
//         assertEquals("subField", fields.get(1).getName());
//         assertEquals("superField", fields.get(2).getName());
//     }

//     @Test
//     void testFieldNameHidingBothAppear() {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.SubclassWithHiddenField2.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // Two distinct fields named "hidden" – one from superclass, one from subclass
//         assertEquals(2, fields.size());
//         assertEquals("hidden", fields.get(0).getName());
//         assertEquals("hidden", fields.get(1).getName());
//         // Ensure they are declared by different classes
//         assertNotEquals(fields.get(0).getDeclaringClass(), fields.get(1).getDeclaringClass());
//     }

    /* -----------------------------------------------------------
    Result list immutability
    -----------------------------------------------------------
     */
//     @Test
//     void testResultListIsUnmodifiable() {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.ClassWithStaticAndInstanceFields.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         assertThrows(UnsupportedOperationException.class, () -> fields.add(null));
//     }

    /* -----------------------------------------------------------
    Caching behaviour
    -----------------------------------------------------------
     */
//     @Test
//     void testCachingReturnsSameReferenceForIdenticalCalls() {
//         Predicate<Field> predicate = ReflectionUtils.DEFAULT_FIELD_FILTER;
//         List<Field> first = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.ClassWithMultipleFields.class, predicate);
//         List<Field> second = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.ClassWithMultipleFields.class, predicate);
//         assertSame(first, second, "Repeated calls with same arguments should return the same cached list instance");
//     }

//     @Test
//     void testDifferentPredicateInstancesProduceDistinctCaches() {
//         // First call with a specific predicate instance
//         Predicate<Field> predicateA = f -> f.getName().startsWith("a");
//         List<Field> listA1 = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.ClassWithMultipleFields.class, predicateA);
//         List<Field> listA2 = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.ClassWithMultipleFields.class, predicateA);
//         assertSame(listA1, listA2, "Same predicate instance should hit the cache");
//         // Second call with a *new* lambda that has identical logic but a different identity
//         Predicate<Field> predicateB = f -> f.getName().startsWith("a");
//         List<Field> listB = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.ClassWithMultipleFields.class, predicateB);
//         assertNotSame(listA1, listB, "Different predicate instances must be cached separately");
//     }

    /* -----------------------------------------------------------
    Predicate exception propagation
    -----------------------------------------------------------
     */
//     @Test
//     void testPredicateThrowsIllegalStateExceptionIsPropagated() {
//         Predicate<Field> exploding = field -> {
//             if (field.getName().equals("bField")) {
//                 throw new IllegalStateException("Predicate failure");
//             }
//             return true;
//         };
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> ReflectionUtils.getAllDeclaredFields(ClassWithMultipleFields.class, exploding));
//         assertEquals("Predicate failure", thrown.getMessage());
//     }

//     @Test
//     void testPredicateThrowsNullPointerExceptionIsPropagated() {
//         Predicate<Field> npePredicate = field -> {
//             throw new NullPointerException("null from predicate");
//         };
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFields(ClassWithStaticAndInstanceFields.class, npePredicate));
//         assertEquals("null from predicate", thrown.getMessage());
//     }

    /* -----------------------------------------------------------
    Class with no declared fields returns empty list
    -----------------------------------------------------------
     */
//     @Test
//     void testEmptyClassReturnsEmptyList() {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(ReflectionUtils_getAllDeclaredFields_Test.EmptyClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         assertTrue(fields.isEmpty(), "A class with no fields should result in an empty list");
//     }
}