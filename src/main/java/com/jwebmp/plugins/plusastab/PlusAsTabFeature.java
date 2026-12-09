package com.jwebmp.plugins.plusastab;

import com.jwebmp.core.Feature;
import com.jwebmp.core.base.interfaces.IComponentHierarchyBase;
import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;
import com.jwebmp.core.plugins.ComponentInformation;

/**
 * The Plus As Tab feature: makes a chosen key (enter by default) move the focus to the next field like the tab key,
 * for the elements marked with {@code data-plus-as-tab="true"} (see {@link #setFromComponent(IComponentHierarchyBase)}).
 * The behaviour is provided by the <a href="https://joelpurra.com/projects/plusastab/">PlusAsTab</a> jQuery plugin.
 *
 * @param <J>
 * 		Always this type
 * @author GedMarc
 * @since 07 Feb 2017
 */
@ComponentInformation(
        name = "Plus As Tab",
        description = "Allows you to automatically move to the next input field based on a key press",
        url = "https://github.com/joelpurra/plusastab")
public class PlusAsTabFeature<J extends PlusAsTabFeature<J>> extends Feature<J, JavaScriptPart<?>, J>
        implements IPlusAsTab<J> {
    private Integer key;

    /**
     * Creates the feature for the given component.
     *
     * @param component
     * 		The component whose page area uses the plus as tab behaviour
     */
    public PlusAsTabFeature(IComponentHierarchyBase<?, ?> component) {
        super("PlusAsTabFeature");
        setComponent(component);
    }

    /**
     * Marks the component, and so its fields, as using plus as tab ({@code data-plus-as-tab="true"}).
     *
     * @param component
     * 		The component to mark
     * @param <T>
     * 		The component type
     *
     * @return the same component
     */
    public static <T extends IComponentHierarchyBase<?, ?>> T setFromComponent(T component) {
        component.asAttributeBase().addAttribute("data-plus-as-tab", "true");
        return component;
    }

    /**
     * Excludes the component from plus as tab ({@code data-plus-as-tab="false"}), so its key presses behave normally.
     *
     * @param component
     * 		The component to exclude
     * @param <T>
     * 		The component type
     *
     * @return the same component
     */
    public static <T extends IComponentHierarchyBase<?, ?>> T setNotOnComponent(T component) {
        component.asAttributeBase().addAttribute("data-plus-as-tab", "false");
        return component;
    }

    /**
     * This feature as its configuration interface.
     *
     * @return this
     */
    public IPlusAsTab<J> asMe() {
        return this;
    }

    /**
     * Returns the key code that behaves like the tab key.
     *
     * @return the key code, null when the default (13, enter) applies
     */
    @Override
    public Integer getKey() {
        return key;
    }

    /**
     * Sets the key code that behaves like the tab key, for example 13 for enter or 107 for the numpad plus.
     *
     * @param key
     * 		the {@code KeyboardEvent.which} key code, null for the default (13)
     *
     * @return Always this object
     */
    @Override
    @SuppressWarnings("unchecked")
    public J setKey(Integer key) {
        this.key = key;
        return (J) this;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }

    /**
     * The script that applies the key option and enables plus as tab for the page body.
     *
     * @return the JavaScript of this feature
     */
    @Override
    public StringBuilder renderJavascript() {
        StringBuilder sb = new StringBuilder()
                .append("JoelPurra.PlusAsTab.setOptions({")
                .append("key: ")
                .append(key == null ? "13" : key)
                .append("});")
                .append(getNewLine());
        sb.append("JoelPurra.PlusAsTab.plusAsTab($('body'));").append(getNewLine());
        return sb;
    }

    @Override
    protected void assignFunctionsToComponent() {
        StringBuilder sb = new StringBuilder()
                .append("JoelPurra.PlusAsTab.setOptions({")
                .append("key: ")
                .append(key == null ? "13" : key)
                .append("});")
                .append(getNewLine());
        addQuery(sb);
        addQuery("JoelPurra.PlusAsTab.plusAsTab($('body'));" + getNewLine());
    }
}
