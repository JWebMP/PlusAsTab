package com.jwebmp.plugins.plusastab.implementations;

import com.guicedee.client.services.config.IGuiceScanModuleExclusions;
import com.guicedee.client.services.config.IGuiceScanJarExclusions;
import java.util.LinkedHashSet;
import java.util.Set;

/** SPI services and direct resource access do not require scanning this library. */
public class PlusAsTabExclusionsModule
        implements IGuiceScanModuleExclusions<PlusAsTabExclusionsModule>,
                IGuiceScanJarExclusions<PlusAsTabExclusionsModule> {
    @Override
    public Set<String> excludeModules() {
        return Set.of("com.jwebmp.plugins.plusastab");
    }

    @Override
    public Set<String> excludeJars() {
        Set<String> jars = new LinkedHashSet<>();
        jars.add("plus-as-tab.jar");
        for (int digit = 0; digit <= 9; digit++) jars.add("plus-as-tab-" + digit + "*.jar");
        return jars;
    }
}
