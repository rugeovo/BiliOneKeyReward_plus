import io.izzel.taboolib.gradle.*
import org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    java
    id("io.izzel.taboolib") version "3.0.4"
    id("org.jetbrains.kotlin.jvm") version "2.5.0"
}

val frameworkVersion = "6.5.0-3d05d45"

taboolib {
    relocate("com.google.zxing", "github.rugeovo.bilionekeyreward.lib.zxing")
    env {
        install(Bukkit, Basic, BukkitUtil, BukkitHook, Database, Ptc, Kether)
    }
    description {
        name = "BiliOneKeyReward"
        bukkitApi = "1.21.11"
        dependencies {
            name("InterMenu").with("bukkit")
            name("PlaceholderAPI").with("bukkit").optional(true)
        }
        contributors {
            name("ruge")
        }
    }
    version {
        taboolib = frameworkVersion
        kotlin = "2.5.0"
    }
}

repositories {
    mavenCentral()
}

val pack = sourceSets.create("pack")
val zxing = files("libs/core-3.5.3.jar")

dependencies {
    compileOnly("ink.ptms.core:v12111:12111:mapped@jar")
    compileOnly("ink.ptms.core:v12111:12111:universal@jar")

    compileOnly("com.google.code.gson:gson:2.10")
    taboo(zxing)
    add(pack.implementationConfigurationName, sourceSets.main.get().output)
    add(pack.implementationConfigurationName, zxing)
    testImplementation(kotlin("stdlib"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.12.2")
    testImplementation("com.google.code.gson:gson:2.10")
    testImplementation("org.yaml:snakeyaml:2.4")
    compileOnly(files("libs/InterMenu-1.0-SNAPSHOT-api.jar"))
    compileOnly(kotlin("stdlib"))
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        jvmTarget.set(JVM_21)
        freeCompilerArgs.add("-jvm-default=enable")
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}


val generateVanillaPack = tasks.register<JavaExec>("generateVanillaPack") {
    group = "build"
    description = "生成客户端资源包、校验摘要和参考图"
    classpath = pack.runtimeClasspath
    mainClass.set("github.rugeovo.bilionekeyreward.pack.PackGenerator")
    val output = layout.buildDirectory.dir("pack")
    outputs.dir(output)
    args(output.get().asFile)
}

val craftEngineDir = layout.buildDirectory.dir("craftengine")
val exportCraftEngine = tasks.register<Sync>("exportCraftEngine") {
    group = "build"
    description = "导出可放入 CraftEngine/resources 的 bokr 目录"
    dependsOn(generateVanillaPack)
    into(craftEngineDir.map { it.dir("bokr") })
    val pluginVersion = project.version.toString()
    inputs.property("pluginVersion", pluginVersion)
    from("src/craftengine/pack.yml") { expand("version" to pluginVersion) }
    from("src/craftengine/configuration") { into("configuration") }
    from("src/craftengine/resourcepack") { into("resourcepack") }
    from(zipTree(layout.buildDirectory.file("pack/BiliOneKeyReward-1.21.11.zip"))) {
        include("assets/bokr/**")
        into("resourcepack")
    }
}

val generateCraftEnginePack = tasks.register<Zip>("generateCraftEnginePack") {
    group = "build"
    description = "生成解压到 CraftEngine/resources 的安装包"
    from(exportCraftEngine) { into("bokr") }
    destinationDirectory.set(craftEngineDir)
    archiveFileName.set("BiliOneKeyReward-CraftEngine.zip")
}

val generatePack = tasks.register("generatePack") {
    group = "build"
    description = "同时生成原版客户端资源包和 CraftEngine 模块"
    dependsOn(generateVanillaPack, generateCraftEnginePack)
}
tasks.assemble { dependsOn(generatePack) }

tasks.test {
    useJUnitPlatform()
    dependsOn(generatePack, tasks.jar)
    inputs.files(tasks.jar, layout.buildDirectory.dir("pack"))
    inputs.dir(craftEngineDir)
    systemProperty("craftEngineDir", craftEngineDir.get().asFile)
    systemProperty("pluginVersion", project.version.toString())
    systemProperty("pluginJar", tasks.jar.get().archiveFile.get().asFile)
    systemProperty("packDir", layout.buildDirectory.dir("pack").get().asFile)
}


