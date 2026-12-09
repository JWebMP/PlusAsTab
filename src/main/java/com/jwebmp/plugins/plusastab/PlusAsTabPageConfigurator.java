package com.jwebmp.plugins.plusastab;

import com.jwebmp.core.base.angular.client.annotations.angularconfig.*;
import com.jwebmp.core.base.angular.client.annotations.boot.*;
import com.jwebmp.core.base.angular.client.annotations.typescript.*;
import com.jwebmp.core.base.interfaces.IComponentHierarchyBase;
import com.jwebmp.core.plugins.*;
import com.jwebmp.core.services.*;

/**
 * Page configurator for Plus As Tab: loads the {@code jquery-emulatetab} and {@code plusastab} scripts from npm (after
 * jQuery, which both need), sets the enter key as the tab key at boot and marks the page body as using it.
 *
 * @author GedMarc
 */
@PluginInformation(
        pluginName = "Plus As Tab",
        pluginUniqueName = "plus-as-tab",
        pluginDescription =
                "Plus As Tab allows you to assign any key to mimic the same behaviour as pushing the 'tab' button. The key moves focus to the next enabled field, including buttons, and wraps around after the last control; it does not click buttons or submit forms",
        pluginVersion = "0.2.2",
        pluginDependancyUniqueIDs = "jwebmp-jquery",
        pluginCategories = "plus-as-tab",
        pluginSubtitle = "Make web and mobile pages 'enter'-friendly",
        pluginGitUrl = "https://github.com/JWebMP/PlusAsTab",
        pluginSourceUrl = "https://github.com/joelpurra/plusastab",
        pluginWikiUrl = "https://github.com/JWebMP/PlusAsTab/wiki",
        pluginOriginalHomepage = "https://github.com/joelpurra/plusastab",
        pluginDownloadUrl = "https://mvnrepository.com/artifact/com.jwebmp.plugins/plus-as-tab",
        pluginIconUrl = "",
        pluginIconImageUrl = "",
        pluginLastUpdatedDate = "2025/05/10",
        pluginGroupId = "com.jwebmp.plugins",
        pluginArtifactId = "plus-as-tab",
        pluginModuleName = "com.jwebmp.plugins.plusastab",
        pluginStatus = PluginStatus.Released)
@NgScript(value = "node_modules/jquery-emulatetab/src/emulatetab.joelpurra.js", sortOrder = 110)
@NgScript(value = "node_modules/plusastab/src/plusastab.joelpurra.js", sortOrder = 120)
@TsDependency(value = "jquery-emulatetab", version = "^0.2.9")
@TsDependency(value = "plusastab", version = "^0.2.2")
@NgBootConstructorBody("JoelPurra.PlusAsTab.setOptions({\n" + "\t\tkey: 13\n" + "\t});")
@NgBootGlobalField("declare var JoelPurra : any;")
public class PlusAsTabPageConfigurator implements IPageConfigurator<PlusAsTabPageConfigurator> {
    /**
     * Skips the plus as tab option for the given field ({@code data-plus-as-tab="false"}).
     *
     * @param component
     * 		the component to exclude
     */
    @SuppressWarnings("unused")
    public static void setSkipComponent(IComponentHierarchyBase<?, ?> component) {
        component.cast().asAttributeBase().addAttribute("data-plus-as-tab", "false");
    }

    /**
     * Enables the plus as tab option for the given component ({@code data-plus-as-tab="true"}).
     *
     * @param component
     * 		the component to enable
     */
    @SuppressWarnings("unused")
    public static void setOnComponent(IComponentHierarchyBase<?, ?> component) {
        component.cast().asAttributeBase().addAttribute("data-plus-as-tab", "true");
    }

    /**
     * Marks the page body so every field inside it uses plus as tab.
     *
     * @param page the page being configured
     * @return the same page
     */
    @Override
    public IPage<?> configure(IPage<?> page) {
        setOnComponent(page.getBody());
        return page;
    }

    /**
     * Always enabled.
     *
     * @return true
     */
    @Override
    public boolean enabled() {
        return true;
    }
}
