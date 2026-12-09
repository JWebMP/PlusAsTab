package com.jwebmp.plugins.plusastab;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootConstructorBody;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootGlobalField;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.Input;
import com.jwebmp.core.services.IPageConfigurator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the plugin against the npm packages it declares. The fixture {@code plusastab-packages.txt} is produced by
 * {@code src/tools/extract_plusastab_files.py} from {@code jquery-emulatetab} and {@code plusastab} and records their
 * versions, script files, the client API the plugin calls and the data attribute selectors the script reads.
 */
public class PlusAsTabPageConfiguratorTest {

    /** package name to {version, script}. */
    private static final Map<String, String[]> packages = new HashMap<>();
    private static final List<String> apis = new ArrayList<>();
    private static String defaultKey;
    private static String enableSelector;
    private static String disableSelector;

    @BeforeAll
    static void loadFixture() {
        try (var in = PlusAsTabPageConfiguratorTest.class.getResourceAsStream("/plusastab-packages.txt")) {
            assertNotNull(in, "plusastab-packages.txt fixture is missing; run src/tools/extract_plusastab_files.py");
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                if (line.startsWith("# package ")) {
                    String[] parts = line.substring("# package ".length()).split(" ");
                    packages.put(parts[0], new String[] {parts[1], parts[2]});
                } else if (line.startsWith("api ")) {
                    apis.add(line.substring("api ".length()));
                } else if (line.startsWith("default-key ")) {
                    defaultKey = line.substring("default-key ".length());
                } else if (line.startsWith("enable-selector ")) {
                    enableSelector = line.substring("enable-selector ".length());
                } else if (line.startsWith("disable-selector ")) {
                    disableSelector = line.substring("disable-selector ".length());
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static TsDependency dependency(String name) {
        return Arrays.stream(PlusAsTabPageConfigurator.class.getAnnotationsByType(TsDependency.class))
                .filter(d -> d.value().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no @TsDependency for " + name));
    }

    @Test
    void declaresTheTwoNpmPackagesAtTheReleasesOfTheFixture() {
        assertEquals(2, PlusAsTabPageConfigurator.class.getAnnotationsByType(TsDependency.class).length);
        for (String name : List.of("jquery-emulatetab", "plusastab")) {
            assertTrue(packages.containsKey(name), name);
            assertEquals("^" + packages.get(name)[0], dependency(name).version(), name);
        }
    }

    @Test
    void loadsTheScriptFilesOfThePackagesFromNodeModulesInDependencyOrder() {
        List<NgScript> scripts = Arrays.asList(PlusAsTabPageConfigurator.class.getAnnotationsByType(NgScript.class));
        assertEquals(2, scripts.size());
        NgScript emulate = scripts.stream().filter(s -> s.value().contains("emulatetab")).findFirst().orElseThrow();
        NgScript plus = scripts.stream().filter(s -> s.value().contains("plusastab")).findFirst().orElseThrow();
        assertEquals("node_modules/jquery-emulatetab/" + packages.get("jquery-emulatetab")[1], emulate.value());
        assertEquals("node_modules/plusastab/" + packages.get("plusastab")[1], plus.value());
        // plusastab calls $.fn.emulateTab, and both need jQuery (sort order 1 in the jquery plugin) first
        assertTrue(emulate.sortOrder() > 2, "jQuery is ordered at 1 and 2");
        assertTrue(emulate.sortOrder() < plus.sortOrder(), "emulatetab must load before plusastab");
    }

    @Test
    void bootsWithTheEnterKeyThroughTheApiTheScriptDefines() {
        NgBootConstructorBody boot = PlusAsTabPageConfigurator.class.getAnnotation(NgBootConstructorBody.class);
        NgBootGlobalField global = PlusAsTabPageConfigurator.class.getAnnotation(NgBootGlobalField.class);
        assertTrue(apis.contains("JoelPurra.PlusAsTab.setOptions"));
        assertTrue(boot.value().contains("JoelPurra.PlusAsTab.setOptions("), boot.value());
        assertTrue(boot.value().contains("key: 13"), boot.value());
        assertNotEquals(defaultKey, "13", "the plugin deliberately replaces the numpad plus default with enter");
        assertTrue(global.value().contains("JoelPurra"), global.value());
    }

    @Test
    void theBodyIsMarkedWithTheAttributeTheScriptSelects() {
        assertTrue(enableSelector.contains("[data-plus-as-tab=true]"), enableSelector);
        assertTrue(disableSelector.contains("[data-plus-as-tab=false]"), disableSelector);

        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        assertSame(page, new PlusAsTabPageConfigurator().configure(page));
        assertTrue(new PlusAsTabPageConfigurator().enabled());
        assertEquals("true", page.getBody().getAttribute("data-plus-as-tab"));
        assertTrue(page.toString(true).contains("data-plus-as-tab=\"true\""), page.toString(true));
    }

    @Test
    void aFieldCanOptOutOrBeEnabledIndividually() {
        Input<?, ?> skipped = new Input<>();
        PlusAsTabPageConfigurator.setSkipComponent(skipped);
        assertEquals("false", skipped.getAttribute("data-plus-as-tab"));

        Input<?, ?> enabled = new Input<>();
        PlusAsTabPageConfigurator.setOnComponent(enabled);
        assertEquals("true", enabled.getAttribute("data-plus-as-tab"));

        DivSimple<?> container = PlusAsTabFeature.setNotOnComponent(new DivSimple<>());
        assertEquals("false", container.getAttribute("data-plus-as-tab"));
        assertSame(container, PlusAsTabFeature.setFromComponent(container));
        assertEquals("true", container.getAttribute("data-plus-as-tab"));
    }

    @Test
    void theFeatureEmitsTheOptionsAndEnablesTheBodyUsingTheDeclaredApi() {
        DivSimple<?> component = new DivSimple<>();
        PlusAsTabFeature<?> feature = new PlusAsTabFeature<>(component);
        assertNull(feature.getKey());
        String js = feature.renderJavascript().toString();
        assertTrue(js.contains("JoelPurra.PlusAsTab.setOptions({key: 13});"), js);
        assertTrue(js.contains("JoelPurra.PlusAsTab.plusAsTab($('body'));"), js);
        assertTrue(apis.contains("JoelPurra.PlusAsTab.plusAsTab"));
    }

    @Test
    void theKeyCanBeChangedAndNullRestoresTheDefault() {
        PlusAsTabFeature<?> feature = new PlusAsTabFeature<>(new DivSimple<>());
        assertSame(feature, feature.setKey(107));
        assertEquals(107, feature.getKey());
        assertSame(feature, feature.asMe());
        assertTrue(feature.renderJavascript().toString().contains("{key: 107}"));

        feature.setKey(null);
        assertTrue(feature.renderJavascript().toString().contains("{key: 13}"));
    }

    @Test
    void isProvidedAsAPageConfiguratorByTheModule() {
        var descriptor = PlusAsTabPageConfigurator.class.getModule().getDescriptor();
        assertNotNull(descriptor, "the plugin must run as a named JPMS module");
        assertEquals("com.jwebmp.plugins.plusastab", descriptor.name());
        assertTrue(descriptor.provides().stream()
                .filter(p -> p.service().equals(IPageConfigurator.class.getName()))
                .anyMatch(p -> p.providers().contains(PlusAsTabPageConfigurator.class.getName())));
        assertTrue(descriptor.requires().stream().anyMatch(r -> r.name().equals("com.jwebmp.plugins.jquery")),
                "plusastab needs jQuery on the page");
    }
}
