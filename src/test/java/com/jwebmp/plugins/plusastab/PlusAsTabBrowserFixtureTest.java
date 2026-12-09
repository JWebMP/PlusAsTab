package com.jwebmp.plugins.plusastab;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.html.Button;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.inputs.InputCheckBoxType;
import com.jwebmp.core.base.html.inputs.InputTextAreaType;
import com.jwebmp.core.base.html.inputs.InputTextType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the pages the headless-browser specs in {@code src/test/browser} drive in Chrome (run them with
 * {@code node ../../testlib/browser/run.mjs .} after this test).
 */
@SuppressWarnings({"rawtypes", "unchecked"})
class PlusAsTabBrowserFixtureTest {

    private static InputTextType text(String id) {
        InputTextType input = new InputTextType();
        input.setID(id);
        return input;
    }

    /** A form-like page: text fields, a disabled one, an opted-out one, a field inside an opted-out container, a text area, a check box and buttons. */
    private static Page<?> form(Integer key, boolean withFeature) {
        Page<?> page = new Page<>();
        DivSimple fields = new DivSimple();
        fields.setID("fields");

        InputTextType disabled = text("dis");
        disabled.addAttribute("disabled", "disabled");
        InputTextType skipped = text("skip");
        PlusAsTabPageConfigurator.setSkipComponent(skipped);
        DivSimple optedOut = new DivSimple();
        optedOut.setID("optedOut");
        PlusAsTabFeature.setNotOnComponent(optedOut);
        optedOut.add(text("inside"));
        InputTextAreaType area = new InputTextAreaType();
        area.setID("area");
        InputCheckBoxType box = new InputCheckBoxType();
        box.setID("chk");
        Button go = new Button("Go");
        go.setID("go");
        go.addAttribute("onclick", "window.__clicks = (window.__clicks || 0) + 1;");
        Button last = new Button("Last");
        last.setID("last");

        fields.add(text("a")).add(text("b")).add(disabled).add(skipped).add(optedOut).add(text("c")).add(area).add(box).add(go).add(last);
        if (withFeature) {
            PlusAsTabFeature feature = new PlusAsTabFeature(fields);
            feature.setKey(key);
            fields.addFeature(feature);
        }
        page.getBody().add(fields);
        return page;
    }

    @Test
    @DisplayName("Enter as tab (the feature default) on a form-like page")
    void enterKey() {
        BrowserPages.write("plusastab-enter", form(null, true));
        assertTrue(BrowserPages.globalScripts().stream().anyMatch(s -> s.endsWith("plusastab.joelpurra.js")));
    }

    @Test
    @DisplayName("The numpad plus key configured through the feature")
    void customKey() {
        BrowserPages.write("plusastab-numpad", form(107, true));
    }

    @Test
    @DisplayName("A key that is not on the keyboard-driven default configured through the feature (F2)")
    void functionKey() {
        BrowserPages.write("plusastab-f2", form(113, true));
    }

    @Test
    @DisplayName("No feature: the configurator marks the body but the script keeps its own default key")
    void noFeature() {
        BrowserPages.write("plusastab-nofeature", form(null, false));
    }

    @Test
    @DisplayName("The plugin description does not promise what the browser spec shows the key does not do")
    void descriptionMatchesTheBehaviour() {
        String description = PlusAsTabPageConfigurator.class
                .getAnnotation(com.jwebmp.core.plugins.PluginInformation.class).pluginDescription();
        assertTrue(!description.contains("trigger submit"), description);
        assertTrue(description.contains("does not click buttons or submit forms"), description);
    }
}
