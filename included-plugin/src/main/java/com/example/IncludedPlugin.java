package com.example;

import org.gradle.api.DefaultTask;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.api.provider.Property;
import org.gradle.api.provider.Provider;
import org.gradle.api.services.BuildService;
import org.gradle.api.services.BuildServiceParameters;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.options.Option;

public class IncludedPlugin implements Plugin<Project> {

    public static abstract class ClassLoadingService implements BuildService<BuildServiceParameters.None> {
        public void find(ClassLoader customClassLoader, String source, String className) {
            System.out.println("Service running from included plugin...");
            ClassLoader classLoader = java.util.Optional.ofNullable(customClassLoader).orElseGet(Thread.currentThread()::getContextClassLoader);
            System.out.println("Classloader: " + classLoader);
            try {
                Class<?> clazz = classLoader.loadClass(className);
                System.out.println("✅ Successfully loaded class: " + clazz.getName() + " from " + source);
            } catch (ClassNotFoundException e) {
                System.out.println("❌ Failed to load class: " + className + " from " + source);
            }
        }
    }

    public static abstract class ShowClassTask extends DefaultTask {
        private final Property<String> className = getProject().getObjects().property(String.class);
        private final Property<Boolean> useOwnClassloader = getProject().getObjects().property(Boolean.class);

        @Option(option = "className", description = "Fully qualified class name to load")
        public void setClassName(String value) {
            this.className.set(value);
        }

        @Option(option = "ownCL", description = "Use own classloader")
        public void setOwnCL(boolean value) {
            this.useOwnClassloader.set(value);
        }

        @Input
        @Optional
        public Property<String> getClassName() {
            return className;
        }

        @Input
        @Optional
        public Property<Boolean> getOwnCL() {
            return useOwnClassloader;
        }
    }

    @Override
    public void apply(Project project) {
        Provider<ClassLoadingService> classLoadingServiceProvider = project.getGradle().getSharedServices()
                .registerIfAbsent("includedClassLoadingService-", ClassLoadingService.class, spec -> {});
        System.out.println("Registered (or retrieved) " + classLoadingServiceProvider);

        // Register a task named "showClass" that uses the service
        Task t = project.getTasks().create("showClass", ShowClassTask.class, task -> {
            task.usesService(classLoadingServiceProvider);
            String projectName = project.getName();
            ClassLoader scriptClassLoader = task.getProject().getBuildscript().getClassLoader();
            task.doLast(action -> {
                String name = task.getClassName().getOrNull();
                boolean useOwnCL = task.getOwnCL().getOrElse(false);
                if (name == null || name.isEmpty()) {
                    project.getLogger().lifecycle("No --className provided. Example: ./gradlew :sub1:showClass --className com.acme.SomeClass1");
                } else {
                    ClassLoader customClassloader = null;
                    if (useOwnCL) {
                        customClassloader = scriptClassLoader;
                    }
                    Object asObject = classLoadingServiceProvider.get();
                    System.out.println("service: " + asObject);
                    ClassLoadingService service = (ClassLoadingService) asObject;
                    service.find(customClassloader, projectName, name);
//                    try {
//                        Class<?> svcClass = service.getClass();
//                        java.lang.reflect.Method m = svcClass.getMethod("find", ClassLoader.class, String.class, String.class);
//                        m.invoke(service, customClassloader, projectName, name);
//                    } catch (NoSuchMethodException e) {
//                        project.getLogger().warn("ClassLoadingService.find(ClassLoader,String,String) not found via reflection", e);
//                    } catch (Exception e) {
//                        project.getLogger().warn("Error invoking ClassLoadingService.find via reflection", e);
//                    }
                }
            });
        });
        t.setGroup("Included Plugin");
        t.setDescription("Shows class loading using the included plugin's build service. Provide --className <FQN> [--ownCL].");
    }
}
