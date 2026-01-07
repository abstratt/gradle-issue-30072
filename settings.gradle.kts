pluginManagement {
    // Make the plugin from the included build available to this build's plugins {} block
    includeBuild("included-plugin")
    includeBuild("plugin1")
    includeBuild("plugin2")
}

rootProject.name = "issue-30072"

include(":sub1", ":sub2")
