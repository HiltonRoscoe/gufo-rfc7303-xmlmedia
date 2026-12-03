package com.hiltonroscoe.gufo.rfc7303xmlmedia;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Camille text is the Event-B source. The test generates the Rodin save.
 * {@link EventBText} reads that save and checks the coverage-row guards
 * and actions. Each walk checks one determined after-state: the concrete
 * events strengthen guards, and the gluing invariant holds on every
 * reachable state.
 */
class EventBBehaviorTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String VOCABULARY = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String SPINE = "https://hiltonroscoe.com/ns/gufo/xmlmedia#";
    private static final Pattern RATIONALE = Pattern.compile("ebcov:rationale \"([^\"]*)\"");

    private static final List<Law> LAWS = List.of(
            new Law("bom-authority", "bom-authority-coverage.ttl",
                    "BomSelection_mark.bum", "select", "source", "bomAuthoritative",
                    "pending", "bom", "source=bom\u21D4bomAuthoritative=TRUE",
                    "xmlmedia:EventB-bom-select", "xmlmedia:EventB-bom-select-present"),
            new Law("charset-authority", "charset-authority-coverage.ttl",
                    "CharsetSelection_label.bum", "select", "source", "charsetAuthoritative",
                    "pending", "charset", "source=charset\u21D4charsetAuthoritative=TRUE",
                    "xmlmedia:EventB-charset-select", "xmlmedia:EventB-charset-select-labelled"),
            new Law("bom-strip", "bom-strip-coverage.ttl",
                    "BomRemoval_cases.bum", "strip", "phase", "stripped",
                    "present", "absent", "phase=absent\u21D4stripped=TRUE",
                    "xmlmedia:EventB-strip", "xmlmedia:EventB-strip-utf16-out"),
            new Law("bom-add", "bom-add-coverage.ttl",
                    "BomInsertion_cases.bum", "insert", "phase", "added",
                    "absent", "present", "phase=present\u21D4added=TRUE",
                    "xmlmedia:EventB-insert", "xmlmedia:EventB-add-unlabelled"),
            new Law("bom-transcode-utf16", "bom-transcode-utf16-coverage.ttl",
                    "Utf16Recode_flag.bum", "recode", "form", "asUtf16",
                    "utf8", "utf16", "form=utf16\u21D4asUtf16=TRUE",
                    "xmlmedia:EventB-utf16-recode", "xmlmedia:EventB-utf16-recode-present"),
            new Law("bom-transcode-utf32", "bom-transcode-utf32-coverage.ttl",
                    "Utf32Recode_flag.bum", "recode", "form", "asUtf32",
                    "utf8", "utf32", "form=utf32\u21D4asUtf32=TRUE",
                    "xmlmedia:EventB-utf32-recode", "xmlmedia:EventB-utf32-recode-present"),
            new Law("charset-withhold", "charset-withhold-coverage.ttl",
                    "CharsetWithhold_flag.bum", "withhold", "phase", "withheldCharset",
                    "pending", "withheld", "phase=withheld\u21D4withheldCharset=TRUE",
                    "xmlmedia:EventB-withhold", "xmlmedia:EventB-withhold-unknown"),
            new Law("binary-transfer", "binary-transfer-coverage.ttl",
                    "Base64Encode_flag.bum", "encode", "coding", "encoded",
                    "raw", "base64", "coding=base64\u21D4encoded=TRUE",
                    "xmlmedia:EventB-encode", "xmlmedia:EventB-encode-binary"),
            new Law("http-transfer", "http-transfer-coverage.ttl",
                    "HttpPlain_flag.bum", "leave_plain", "coding", "plainOnHttp",
                    "pending", "plain", "coding=plain\u21D4plainOnHttp=TRUE",
                    "xmlmedia:EventB-leave-plain", "xmlmedia:EventB-leave-http"));

    @Test
    void reasonedModulesDoNotNameTheEventBVocabulary() throws Exception {
        for (String file : List.of(
                "ontology/foundational.ttl",
                "ontology/foundational-abox.ttl",
                "ontology/alignment.ttl",
                "ontology/citations.ttl",
                "ontology/clauses.ttl",
                "ontology/coverage.ttl",
                "cq/foundational-cq.ttl")) {
            String text = Files.readString(ROOT.resolve(file), StandardCharsets.UTF_8);
            assertFalse(text.contains(VOCABULARY), file);
            assertFalse(text.contains("eventb/"), file);
        }
    }

    @Test
    void registriesDoNotImportTheClosure() throws Exception {
        try (var paths = Files.list(ROOT.resolve("eventb"))) {
            for (Path file : paths.filter(path -> path.toString().endsWith(".ttl")).toList()) {
                String text = Files.readString(file, StandardCharsets.UTF_8);
                assertTrue(text.contains("owl:imports <" + VOCABULARY + ">"), file.toString());
                assertFalse(text.contains("owl:imports <" + SPINE + ">"), file.toString());
                assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xml#>"), file.toString());
                assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xptr#>"), file.toString());
                Matcher rationales = RATIONALE.matcher(text);
                assertTrue(rationales.find(), file.toString());
                rationales.reset();
                while (rationales.find()) {
                    assertTrue(rationales.group(1).startsWith("event: "), file + " " + rationales.group(1));
                }
            }
        }
    }

    @Test
    void determinedLawsMatchTheRodinText() throws Exception {
        for (Law law : LAWS) {
            Path project = CamilleProject.generate(ROOT.resolve("eventb").resolve(law.directory));
            String registry = Files.readString(
                    ROOT.resolve("eventb").resolve(law.registry), StandardCharsets.UTF_8);
            Set<String> ids = EventBText.check(project, registry, "xmlmedia:EventB-");
            assertTrue(ids.contains(law.abstractRow), law.directory + " " + law.abstractRow);
            assertTrue(ids.contains(law.concreteRow), law.directory + " " + law.concreteRow);

            Map<String, ElementSpec> concrete = components(project.resolve(law.concreteFile));
            assertEquals(law.glue, concrete.get("glue").predicate, law.directory);
            State start = apply(law, new State("", false), concrete.get("INITIALISATION").actions);
            assertEquals(new State(law.before, false), start, law.directory);
            Set<State> seen = new LinkedHashSet<>();
            ArrayDeque<State> pending = new ArrayDeque<>();
            pending.add(start);
            while (!pending.isEmpty()) {
                State state = pending.remove();
                if (!seen.add(state)) {
                    continue;
                }
                assertEquals(law.after.equals(state.phase), state.flag, law.directory + " " + state);
                for (Map.Entry<String, ElementSpec> entry : concrete.entrySet()) {
                    if (entry.getKey().equals("INITIALISATION") || entry.getValue().actions.isEmpty()) {
                        continue;
                    }
                    assertEquals(law.abstractEvent, entry.getValue().refines, law.directory + " " + entry.getKey());
                    if (enabled(law, entry.getValue(), state)) {
                        pending.add(apply(law, state, entry.getValue().actions));
                    }
                }
            }
            assertEquals(Set.of(new State(law.before, false), new State(law.after, true)), seen, law.directory);
        }
    }

    @Test
    void recordedRowsStayOutOfTheMachines() throws Exception {
        Path project = CamilleProject.generate(ROOT.resolve("eventb/bom-authority"));
        String registry = Files.readString(
                ROOT.resolve("eventb/behavioral-coverage.ttl"), StandardCharsets.UTF_8);
        Set<String> ids = EventBText.check(project, registry, "xmlmedia:EventB-");
        assertTrue(ids.contains("xmlmedia:EventB-text-declaration"));
        assertTrue(ids.contains("xmlmedia:EventB-fragment-interpret"));
        assertTrue(ids.contains("xmlmedia:EventB-cte-choice"));
        assertTrue(ids.contains("xmlmedia:EventB-media-type"));
        assertFalse(registry.contains("ebcov:status \"machine\""));
        assertFalse(registry.contains("ebcov:status \"refinement\""));
    }

    private static boolean enabled(Law law, ElementSpec event, State state) {
        String phaseGuard = law.phase + "=";
        for (String guard : event.guards) {
            if (guard.startsWith(phaseGuard)) {
                if (!state.phase.equals(guard.substring(phaseGuard.length()))) {
                    return false;
                }
            } else if (guard.contains("\u2208") || guard.contains("=TRUE") || guard.contains("=FALSE")) {
                continue;
            } else {
                throw new AssertionError(law.directory + " unparsed guard " + guard);
            }
        }
        return true;
    }

    private static State apply(Law law, State state, List<String> actions) {
        State current = state;
        String assign = law.phase + " \u2254 ";
        for (String action : actions) {
            if (action.startsWith(assign)) {
                current = new State(action.substring(assign.length()), current.flag);
            } else if (action.equals(law.flag + " \u2254 FALSE")) {
                current = new State(current.phase, false);
            } else if (action.equals(law.flag + " \u2254 TRUE")) {
                current = new State(current.phase, true);
            } else {
                throw new AssertionError(law.directory + " unparsed action " + action);
            }
        }
        return current;
    }

    private static Map<String, ElementSpec> components(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, ElementSpec> specs = new LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, ElementSpec> specs) {
        String label = element.getAttribute("org.eventb.core.label");
        String identifier = element.getAttribute("org.eventb.core.identifier");
        String name = !label.isBlank() ? label : identifier;
        if (!name.isBlank() && element.hasAttribute("org.eventb.core.predicate")
                && element.getTagName().endsWith(".invariant")) {
            specs.put(name, new ElementSpec(element.getAttribute("org.eventb.core.predicate"), List.of(), List.of(), ""));
        } else if (!name.isBlank() && element.getTagName().endsWith(".event")) {
            specs.put(name, eventSpec(element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static ElementSpec eventSpec(Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new ElementSpec("", guards, actions, refines);
    }

    private record Law(String directory, String registry, String concreteFile, String abstractEvent,
                       String phase, String flag, String before, String after, String glue,
                       String abstractRow, String concreteRow) {
    }

    private record State(String phase, boolean flag) {
    }

    private record ElementSpec(String predicate, List<String> guards, List<String> actions, String refines) {
    }
}
