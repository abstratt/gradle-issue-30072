package com.acme;

import org.gradle.api.Plugin;
import org.gradle.api.Project;

public class Plugin2 implements Plugin<Project> {
    @Override
    public void apply(Project project) {
        // No-op plugin; existence of this plugin contributes its classes to its classloader
        project.getLogger().info("com.acme.plugin2 applied to " + project.getPath());
    }
}
