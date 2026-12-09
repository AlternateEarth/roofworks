import gg.meza.stonecraft.mod
import org.gradle.api.tasks.bundling.AbstractArchiveTask

plugins {
    id("gg.meza.stonecraft")
}

java {
    // Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the
    // "build" task if it is present. If you remove this, sources will not be generated.
    withSourcesJar()
}

// Every JSON file under versions/data/ is produced by tools/generate_assets.py - edit the
// generator, not the JSON. The directories are split per *format group*, not per target,
// because each schema moved at a different point across the matrix:
//
// Recipe in 1.21.1 changed from `item` to `id` (and `recipes/` -> `recipe/`)
// Recipe in 1.21.11 flattened the ingredient format
val recipeResources: String? = when (mod.minecraftVersion) {
    "1.20.1" -> "versions/data/1.20.1/src/main/resources"
    "1.21.1" -> "versions/data/1.21.1/src/main/resources"
    "1.21.11", "26.2" -> "versions/data/1.21.11-plus/src/main/resources"
    else -> null
}

// Loot table folder is singularized in 1.21.1+ (data/<ns>/loot_table/blocks/*.json)
val lootTableResources: String = if (mod.minecraftVersion == "1.20.1") {
    "versions/data/1.20.1/src/main/resources"
} else {
    "versions/data/1.21.1-plus/src/main/resources"
}

// Tag folder is singularized in 1.21.1+ (data/minecraft/tags/{block,item}/*.json)
val tagResources: String = if (mod.minecraftVersion == "1.20.1") {
    "versions/data/1.20.1/src/main/resources"
} else {
    "versions/data/1.21.1-plus/src/main/resources"
}

// Deduplicated by directory value since they often resolve to the same path.
listOfNotNull(recipeResources, lootTableResources, tagResources).distinct().forEach {
    sourceSets.main {
        resources.srcDir(rootProject.layout.projectDirectory.dir(it))
    }
}

tasks.named<Jar>("jar") {
    from(rootProject.layout.projectDirectory.file("LICENSE")) {
        rename { "${it}_${mod.id}" }
    }
}

// Dev convenience: copy this target's built jar into the matching Prism Launcher
// instance's mods folder. Instance folder names are expected to match
// the chiseled subproject name exactly (e.g. "1.21.11-neoforge").
val prismInstancesDir = (project.findProperty("prismInstancesDir") as String?)
    ?: "/home/Rhonan/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances"

tasks.register<Copy>("deployToPrism") {
    group = "deployment"
    description = "Copies the built jar into this target's matching Prism Launcher instance's mods folder."

    val instanceDir = file(prismInstancesDir).resolve(project.name)
    val modsDir = instanceDir.resolve("minecraft/mods")
    // Mojmap-only targets (no yarn_mappings, e.g. 26.2+) have nothing to remap, so Loom
    // doesn't create a remapJar task there - fall back to the plain jar task's output.
    val jarTaskName = if (tasks.names.contains("remapJar")) "remapJar" else "jar"
    val jarTask = tasks.named<AbstractArchiveTask>(jarTaskName)
    dependsOn(jarTask)

    onlyIf {
        val exists = instanceDir.exists()
        if (!exists) logger.warn("deployToPrism: no Prism instance '${project.name}' at $instanceDir, skipping")
        exists
    }

    doFirst {
        modsDir.mkdirs()
        modsDir.listFiles { f -> f.name.startsWith("${mod.id}-") && f.name.endsWith(".jar") }
            ?.forEach { it.delete() }
    }

    from(jarTask.flatMap { it.archiveFile })
    into(modsDir)
}

// Changelog for the current version is extracted from the CHANGELOG.md file, if it exists and has an entry for this version.
val changelogForCurrentVersion = run {
    val file = rootProject.layout.projectDirectory.file("CHANGELOG.md").asFile
    if (!file.exists()) return@run "No changelog provided."
    val lines = file.readLines()
    val start = lines.indexOfFirst { it.startsWith("## [${mod.version}]") }
    if (start == -1) return@run "No changelog provided."
    val end = lines.drop(start + 1).indexOfFirst { it.startsWith("## ") }
        .let { if (it == -1) lines.size else start + 1 + it }
    lines.subList(start + 1, end).joinToString("\n").trim()
}

// mod.loader is the lowercase Stonecutter loader id ("fabric"/"forge"/"neoforge").
val loaderDisplayName = when (mod.loader) {
    "neoforge" -> "NeoForge"
    else -> mod.loader.replaceFirstChar { it.uppercase() }
}

publishMods {
    version.set("${mod.version}+${mod.minecraftVersion}-${mod.loader}")
    displayName.set("${mod.name} ${mod.version} ($loaderDisplayName ${mod.minecraftVersion})")
    changelog.set(changelogForCurrentVersion)

    // Only do Modrinth if the environment variables are present, so CI can skip it if the secrets aren't set up.
    if (project.providers.environmentVariable("MODRINTH_TOKEN").isPresent &&
        project.providers.environmentVariable("MODRINTH_ID").isPresent) {
        modrinth {
            if (mod.isFabric) {
                requires("fabric-api")
            }
        }
    }
}
