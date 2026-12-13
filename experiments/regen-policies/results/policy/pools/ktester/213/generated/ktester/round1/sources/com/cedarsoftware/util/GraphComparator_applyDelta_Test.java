package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import static com.cedarsoftware.util.GraphComparator.Delta.Command.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GraphComparator_applyDelta_Test {

    /**
     * ID fetcher that returns the bean's own id field.
     */
    private static final ID ID_FETCHER = object -> {
        if (object instanceof SimpleBean) {
            return ((SimpleBean) object).id;
        }
        return null;
    };

    @Mock
    private DeltaProcessor // mocked processor – we verify interactions
    deltaProcessor;

    /**
     * Always returns `null` – used to test the “null‑id” path.
     */
    private static final ID NULL_ID_FETCHER = o -> null;

    /**
     * Simple bean used as the source object for the tests.
     */
    static class SimpleBean {

        // identifier used by the ID fetcher
        final String id;

        // field that will be modified by a delta
        public int value;

        SimpleBean(String id, int value) {
            this.id = id;
            this.value = value;
        }
    }

    /**
     * Bean that contains every kind of mutable field used by the tests.
     */
    static class SampleObject {

        // identifier used by the ID fetcher
        final String id = "sampleObject";

        // fields for the various commands
        public int[] arr = new int[3];

        public String name = "original";

        public Set<String> set = new HashSet<>();

        public Map<String, String> map = new HashMap<>();

        public List<String> list = new ArrayList<>();

        SampleObject() {
            set.add("a");
            map.put("k", "v");
            list.add("x");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test contamination
        Mockito.reset(deltaProcessor);
    }

    /**
     * Convenience factory for a Delta with the minimal required constructor.
     */
    private static Delta delta(Object id, String fieldName, Command cmd) {
        Delta d = new Delta(id, fieldName, "-root-" + (fieldName == null ? "" : "." + fieldName), null, null, null);
        d.setCmd(cmd);
        return d;
    }

    private static Stream<Arguments> successfulCommands() {
        return Stream.of(Arguments.of(ARRAY_SET_ELEMENT, "arr", delta("sampleObject", "arr", ARRAY_SET_ELEMENT)), Arguments.of(ARRAY_RESIZE, "arr", delta("sampleObject", "arr", ARRAY_RESIZE)), Arguments.of(OBJECT_ASSIGN_FIELD, "name", delta("sampleObject", "name", OBJECT_ASSIGN_FIELD)), Arguments.of(OBJECT_ORPHAN, null, delta("sampleObject", null, OBJECT_ORPHAN)), Arguments.of(OBJECT_FIELD_TYPE_CHANGED, "name", delta("sampleObject", "name", OBJECT_FIELD_TYPE_CHANGED)), Arguments.of(SET_ADD, "set", delta("sampleObject", "set", SET_ADD)), Arguments.of(SET_REMOVE, "set", delta("sampleObject", "set", SET_REMOVE)), Arguments.of(MAP_PUT, "map", delta("sampleObject", "map", MAP_PUT)), Arguments.of(MAP_REMOVE, "map", delta("sampleObject", "map", MAP_REMOVE)), Arguments.of(LIST_RESIZE, "list", delta("sampleObject", "list", LIST_RESIZE)), Arguments.of(LIST_SET_ELEMENT, "list", delta("sampleObject", "list", LIST_SET_ELEMENT)));
    }

    /**
     * Happy‑path test: a single OBJECT_ASSIGN_FIELD delta is applied successfully.
     * The processor should be invoked exactly once and no errors should be returned.
     */
    @Test
    void testApplyDeltaSuccess() throws Exception {
        // Arrange ------------------------------------------------------------
        SimpleBean source = new SimpleBean("bean-1", 10);
        Delta delta = new Delta(source.id, "value", "-root-.value", null, null, null);
        delta.setCmd(OBJECT_ASSIGN_FIELD);
        List<Delta> commands = Collections.singletonList(delta);
        // Act ----------------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(source, commands, ID_FETCHER, deltaProcessor, false);
        // Assert ---------------------------------------------------------------
        assertTrue(errors.isEmpty(), "No errors should be reported");
        // Verify that the correct processor method was called with the expected arguments
        verify(deltaProcessor, times(1)).processObjectAssignField(eq(source), any(Field.class), eq(delta));
        verifyNoMoreInteractions(deltaProcessor);
    }

    /**
     * When the source graph does not contain an object with the delta's id,
     * a DeltaError should be returned and the processor must not be invoked.
     */
//     @Test
//     void testApplyDeltaSourceObjectNotFound() {
//         // Arrange ------------------------------------------------------------
//         SimpleBean source = new SimpleBean("bean-1", 10);
//         // Delta refers to a non‑existent id
//         Delta delta = new Delta("missing-id", "value", "-root-.value", null, null, null);
//         delta.setCmd(OBJECT_ASSIGN_FIELD);
//         List<Delta> commands = Collections.singletonList(delta);
//         // Act ----------------------------------------------------------------
//         List<DeltaError> errors = GraphComparator.applyDelta(source, commands, ID_FETCHER, deltaProcessor, false);
//         // Assert ---------------------------------------------------------------
//         assertEquals(1, errors.size(), "Exactly one error should be reported");
//         DeltaError err = errors.get(0);
//         assertTrue(err.getMessage().contains("source object not found"), "Error message should indicate missing source object");
//         assertEquals(delta, err.getDelta(), "Error should reference the original delta");
//         // Processor must never be called
//         verifyNoInteractions(deltaProcessor);
//     }

    /**
     * When the field named in the delta does not exist on the source object,
     * a DeltaError should be reported.
     */
//     @Test
//     void testApplyDeltaMissingField() {
//         // Arrange ------------------------------------------------------------
//         SimpleBean source = new SimpleBean("bean-1", 10);
//         // Use a field name that does not exist on SimpleBean
//         Delta delta = new Delta(source.id, "nonExistentField", "-root-.nonExistentField", null, null, null);
//         delta.setCmd(OBJECT_ASSIGN_FIELD);
//         List<Delta> commands = Collections.singletonList(delta);
//         // Act ----------------------------------------------------------------
//         List<DeltaError> errors = GraphComparator.applyDelta(source, commands, ID_FETCHER, deltaProcessor, false);
//         // Assert ---------------------------------------------------------------
//         assertEquals(1, errors.size(), "One error should be reported for missing field");
//         DeltaError err = errors.get(0);
//         assertTrue(err.getMessage().contains("field name missing"), "Error message should mention missing field");
//         verifyNoInteractions(deltaProcessor);
//     }

    /**
     * Verify that the fail‑fast flag stops processing after the first error.
     */
//     @Test
//     void testApplyDeltaFailFastStopsAfterFirstError() {
//         // Arrange ------------------------------------------------------------
//         SimpleBean source = new SimpleBean("bean-1", 10);
//         // First delta will cause an error (missing field)
//         Delta badDelta = new Delta(source.id, "badField", "-root-.badField", null, null, null);
//         badDelta.setCmd(OBJECT_ASSIGN_FIELD);
//         // Second delta would be processed successfully if we got that far
//         Delta goodDelta = new Delta(source.id, "value", "-root-.value", null, null, null);
//         goodDelta.setCmd(OBJECT_ASSIGN_FIELD);
//         List<Delta> commands = Arrays.asList(badDelta, goodDelta);
//         // Act ----------------------------------------------------------------
//         List<DeltaError> errors = // failFast = true
//         GraphComparator.// failFast = true
//         applyDelta(// failFast = true
//         source, // failFast = true
//         commands, // failFast = true
//         ID_FETCHER, // failFast = true
//         deltaProcessor, true);
//         // Assert ---------------------------------------------------------------
//         assertEquals(1, errors.size(), "Processing should stop after the first error");
//         assertTrue(errors.get(0).getMessage().contains("field name missing"));
//         // Only the first (failing) delta should have been examined; processor never called
//         verifyNoInteractions(deltaProcessor);
//     }

    @ParameterizedTest(name = "Command {0} should invoke the matching processor method")
    @MethodSource("successfulCommands")
    void testApplyDeltaSuccessfulCommands(Command cmd, String fieldName, Delta delta) {
        // Arrange
        SampleObject source = new SampleObject();
        List<Delta> commands = Collections.singletonList(delta);
        // Act
        List<DeltaError> errors = GraphComparator.applyDelta(source, commands, ID_FETCHER, deltaProcessor, false);
        // Assert
        assertTrue(errors.isEmpty(), "No errors expected for successful command " + cmd);
        // Verify the correct processor method was called exactly once
        switch(cmd) {
            case ARRAY_SET_ELEMENT ->
                verify(deltaProcessor, times(1)).processArraySetElement(eq(source), any(Field.class), eq(delta));
            case ARRAY_RESIZE ->
                verify(deltaProcessor, times(1)).processArrayResize(eq(source), any(Field.class), eq(delta));
            case OBJECT_ASSIGN_FIELD ->
                verify(deltaProcessor, times(1)).processObjectAssignField(eq(source), any(Field.class), eq(delta));
            case OBJECT_ORPHAN ->
                verify(deltaProcessor, times(1)).processObjectOrphan(eq(source), any(Field.class), eq(delta));
            case OBJECT_FIELD_TYPE_CHANGED ->
                verify(deltaProcessor, times(1)).processObjectTypeChanged(eq(source), any(Field.class), eq(delta));
            case SET_ADD ->
                verify(deltaProcessor, times(1)).processSetAdd(eq(source), any(Field.class), eq(delta));
            case SET_REMOVE ->
                verify(deltaProcessor, times(1)).processSetRemove(eq(source), any(Field.class), eq(delta));
            case MAP_PUT ->
                verify(deltaProcessor, times(1)).processMapPut(eq(source), any(Field.class), eq(delta));
            case MAP_REMOVE ->
                verify(deltaProcessor, times(1)).processMapRemove(eq(source), any(Field.class), eq(delta));
            case LIST_RESIZE ->
                verify(deltaProcessor, times(1)).processListResize(eq(source), any(Field.class), eq(delta));
            case LIST_SET_ELEMENT ->
                verify(deltaProcessor, times(1)).processListSetElement(eq(source), any(Field.class), eq(delta));
            default ->
                fail("Unhandled command: " + cmd);
        }
        verifyNoMoreInteractions(deltaProcessor);
    }

//     @Test
//     void testApplyDeltaMissingFieldWithNullFieldName() {
//         SampleObject source = new SampleObject();
//         Delta delta = delta("sampleObject", null, SET_ADD);
//         List<Delta> commands = Collections.singletonList(delta);
//         List<DeltaError> errors = GraphComparator.applyDelta(source, commands, ID_FETCHER, deltaProcessor, false);
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).getMessage().contains("field name missing: null"));
//         verifyNoInteractions(deltaProcessor);
//     }

//     @Test
//     void testApplyDeltaUnknownCommand() {
//         SampleObject source = new SampleObject();
//         // cmd == null
//         Delta delta = delta("sampleObject", "name", null);
//         List<Delta> commands = Collections.singletonList(delta);
//         List<DeltaError> errors = GraphComparator.applyDelta(source, commands, ID_FETCHER, deltaProcessor, false);
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).getMessage().contains("Unknown command"));
//         verifyNoInteractions(deltaProcessor);
//     }

//     @Test
//     void testApplyDeltaFailFastArrayLengthGreaterThanOneIsIgnored() {
//         SampleObject source = new SampleObject();
//         Delta d1 = delta("missing1", "name", OBJECT_ASSIGN_FIELD);
//         Delta d2 = delta("missing2", "name", OBJECT_ASSIGN_FIELD);
//         List<Delta> commands = Arrays.asList(d1, d2);
//         List<DeltaError> errors = // length != 1 → treated as false
//         GraphComparator.// length != 1 → treated as false
//         applyDelta(// length != 1 → treated as false
//         source, // length != 1 → treated as false
//         commands, // length != 1 → treated as false
//         ID_FETCHER, // length != 1 → treated as false
//         deltaProcessor, new boolean[] { true, false });
//         assertEquals(2, errors.size());
//         assertTrue(errors.get(0).getMessage().contains("missing1"));
//         assertTrue(errors.get(1).getMessage().contains("missing2"));
//         verifyNoInteractions(deltaProcessor);
//     }

//     @Test
//     void testApplyDeltaMultipleMissingSourceObjectsWithoutFailFast() {
//         SampleObject source = new SampleObject();
//         Delta d1 = delta("missingA", "name", OBJECT_ASSIGN_FIELD);
//         Delta d2 = delta("missingB", "list", LIST_RESIZE);
//         List<Delta> commands = Arrays.asList(d1, d2);
//         List<DeltaError> errors = // failFast disabled
//         GraphComparator.// failFast disabled
//         applyDelta(// failFast disabled
//         source, // failFast disabled
//         commands, // failFast disabled
//         ID_FETCHER, // failFast disabled
//         deltaProcessor, false);
//         assertEquals(2, errors.size());
//         assertTrue(errors.get(0).getMessage().contains("missingA"));
//         assertTrue(errors.get(1).getMessage().contains("missingB"));
//         verifyNoInteractions(deltaProcessor);
//     }

    @Test
    void testApplyDeltaNullSourceThrowsNPE() {
        List<Delta> commands = Collections.emptyList();
        assertThrows(NullPointerException.class, () -> GraphComparator.applyDelta(null, commands, ID_FETCHER, deltaProcessor, false));
    }

    @Test
    void testApplyDeltaNullCommandsThrowsNPE() {
        SampleObject source = new SampleObject();
        assertThrows(NullPointerException.class, () -> GraphComparator.applyDelta(source, null, ID_FETCHER, deltaProcessor, false));
    }

    @Test
    void testApplyDeltaNullIdFetcherThrowsNPE() {
        SampleObject source = new SampleObject();
        List<Delta> commands = Collections.emptyList();
        assertThrows(NullPointerException.class, () -> GraphComparator.applyDelta(source, commands, null, deltaProcessor, false));
    }

    @Test
    void testApplyDeltaNullDeltaProcessorThrowsNPE() {
        SampleObject source = new SampleObject();
        List<Delta> commands = Collections.emptyList();
        assertThrows(NullPointerException.class, () -> GraphComparator.applyDelta(source, commands, ID_FETCHER, null, false));
    }

//     @Test
//     void testApplyDeltaProcessorThrowsRuntimeException() {
//         SampleObject source = new SampleObject();
//         Delta delta = delta("sampleObject", "name", OBJECT_ASSIGN_FIELD);
//         List<Delta> commands = Collections.singletonList(delta);
//         // Configure the mock to throw a RuntimeException when the specific method is invoked
//         doThrow(new RuntimeException("simulated processor failure")).when(deltaProcessor).processObjectAssignField(eq(source), any(Field.class), eq(delta));
//         List<DeltaError> errors = GraphComparator.applyDelta(source, commands, ID_FETCHER, deltaProcessor, false);
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).getMessage().contains("simulated processor failure"));
//         verify(deltaProcessor, times(1)).processObjectAssignField(eq(source), any(Field.class), eq(delta));
//     }

//     @Test
//     void testApplyDeltaProcessorThrowsIllegalArgumentException() {
//         SampleObject source = new SampleObject();
//         // optionalKey is a String "-5" which will cause our mock to throw
//         Delta delta = new Delta("sampleObject", "list", "-root-.list", null, null, "-5");
//         delta.setCmd(LIST_RESIZE);
//         List<Delta> commands = Collections.singletonList(delta);
//         doThrow(new IllegalArgumentException("invalid optionalKey")).when(deltaProcessor).processListResize(eq(source), any(Field.class), eq(delta));
//         List<DeltaError> errors = GraphComparator.applyDelta(source, commands, ID_FETCHER, deltaProcessor, false);
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).getMessage().contains("invalid optionalKey"));
//         verify(deltaProcessor, times(1)).processListResize(eq(source), any(Field.class), eq(delta));
//     }

    @Test
    void testApplyDeltaNullIdWithNullIdFetcherSucceeds() {
        SampleObject source = new SampleObject();
        Delta delta = delta(null, "name", OBJECT_ASSIGN_FIELD);
        List<Delta> commands = Collections.singletonList(delta);
        List<DeltaError> errors = // returns null for every object
        GraphComparator.// returns null for every object
        applyDelta(// returns null for every object
        source, // returns null for every object
        commands, NULL_ID_FETCHER, deltaProcessor, false);
        assertTrue(errors.isEmpty(), "No errors expected when ID fetcher returns null and delta.id is null");
        verify(deltaProcessor, times(1)).processObjectAssignField(eq(source), any(Field.class), eq(delta));
        verifyNoMoreInteractions(deltaProcessor);
    }

//     @Test
//     void testApplyDeltaNullIdWithNormalIdFetcherFails() {
//         SampleObject source = new SampleObject();
//         Delta delta = delta(null, "name", OBJECT_ASSIGN_FIELD);
//         List<Delta> commands = Collections.singletonList(delta);
//         List<DeltaError> errors = // normal fetcher – map will NOT contain a null key
//         GraphComparator.// normal fetcher – map will NOT contain a null key
//         applyDelta(// normal fetcher – map will NOT contain a null key
//         source, // normal fetcher – map will NOT contain a null key
//         commands, ID_FETCHER, deltaProcessor, false);
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).getMessage().contains("source object not found"));
//         assertTrue(errors.get(0).getMessage().contains("obj id: null"));
//         verifyNoInteractions(deltaProcessor);
//     }
}