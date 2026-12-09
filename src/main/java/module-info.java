module com.jwebmp.plugins.plusastab {
    exports com.jwebmp.plugins.plusastab;

    requires transitive com.jwebmp.core.base.angular.client;
    requires transitive com.jwebmp.plugins.jquery;
    requires com.jwebmp.client;
    requires com.jwebmp.core;

    provides com.jwebmp.core.services.IPageConfigurator with
            com.jwebmp.plugins.plusastab.PlusAsTabPageConfigurator;
    provides com.guicedee.client.services.config.IGuiceScanModuleExclusions with
            com.jwebmp.plugins.plusastab.implementations.PlusAsTabExclusionsModule;

    opens com.jwebmp.plugins.plusastab to
            tools.jackson.databind,
            com.jwebmp.core,
            com.google.guice,
            com.jwebmp.core.angular;
    opens com.jwebmp.plugins.plusastab.implementations to
            tools.jackson.databind,
            com.jwebmp.core,
            com.google.guice,
            com.jwebmp.core.angular;

    provides com.guicedee.client.services.config.IGuiceScanJarExclusions with
            com.jwebmp.plugins.plusastab.implementations.PlusAsTabExclusionsModule;
}
