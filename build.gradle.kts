import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinMultiplatform
import org.gradle.internal.os.OperatingSystem
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import java.util.Properties
import java.util.zip.ZipFile

val currentOs: OperatingSystem = OperatingSystem.current()

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.android.lint)
    alias(libs.plugins.dokka)
    alias(libs.plugins.vanniktech.maven.publish)
}

fun gradleProperty(name: String): String? = findProperty(name) as String?

group = gradleProperty("GROUP") ?: "com.commit451"
version = gradleProperty("VERSION_NAME")
    ?: gradleProperty("version")
    ?: "0.0.1-SNAPSHOT"

repositories {
    google()
    mavenCentral()
}

val localProperties = Properties().apply {
    rootProject.file("local.properties")
        .takeIf { it.exists() }
        ?.reader()
        ?.use { load(it) }
}

val cmakePath: String = localProperties.getProperty("cmake.path") ?: "cmake"
val box2dDir = file("box2d")
val box2dIncludeDir = file("box2d/include")
val box2dBuildDir = file("build/box2d")
val jniDir = file("src/jvmCommonMain/cpp")
val jniBuildDir = file("build/jni")
val jniLibsDir = file("build/jniLibs")
val androidJniLibsDir = file("build/androidJniLibs")
val androidNdkDir: String? = localProperties.getProperty("ndk.dir") ?: System.getenv("ANDROID_NDK_HOME")
val androidAbis = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")

// iOS
data class IosBox2dTarget(
    val taskSuffix: String,
    val outputDirName: String,
    val arch: String,
    val sysroot: String? = null
)

val iosBox2dTargets = listOf(
    IosBox2dTarget("IosArm64", "ios-arm64", "arm64"),
    IosBox2dTarget("IosSimulatorArm64", "ios-simulator-arm64", "arm64", "iphonesimulator"),
    IosBox2dTarget("IosX64", "ios-simulator-x64", "x86_64", "iphonesimulator")
)

val iosBox2dBuildTasks = iosBox2dTargets.associate { target ->
    val outputDir = box2dBuildDir.resolve(target.outputDirName)

    val configureTask = tasks.register<Exec>("configureBox2d${target.taskSuffix}") {
        group = "box2d"
        description = "Configure Box2D for ${target.taskSuffix}"

        inputs.dir(box2dDir.resolve("src"))
        inputs.dir(box2dDir.resolve("include"))
        inputs.file(box2dDir.resolve("CMakeLists.txt"))
        outputs.file(outputDir.resolve("CMakeCache.txt"))

        doFirst { outputDir.mkdirs() }

        workingDir = outputDir
        commandLine(buildList {
            add(cmakePath)
            add("-DCMAKE_SYSTEM_NAME=iOS")
            add("-DCMAKE_OSX_ARCHITECTURES=${target.arch}")
            target.sysroot?.let { add("-DCMAKE_OSX_SYSROOT=$it") }
            add("-DCMAKE_OSX_DEPLOYMENT_TARGET=13.0")
            add("-DCMAKE_BUILD_TYPE=Release")
            add("-DBOX2D_SAMPLES=OFF")
            add("-DBOX2D_UNIT_TESTS=OFF")
            add(box2dDir.absolutePath)
        })
    }

    val buildTask = tasks.register<Exec>("buildBox2d${target.taskSuffix}") {
        group = "box2d"
        description = "Build Box2D static library for ${target.taskSuffix}"
        dependsOn(configureTask)

        outputs.file(outputDir.resolve("src/libbox2d.a"))

        workingDir = outputDir
        commandLine(cmakePath, "--build", ".", "--config", "Release")
    }

    target.taskSuffix to buildTask
}

val buildBox2dIosArm64 = iosBox2dBuildTasks["IosArm64"]!!
val buildBox2dIosSimulatorArm64 = iosBox2dBuildTasks["IosSimulatorArm64"]!!
val buildBox2dIosX64 = iosBox2dBuildTasks["IosX64"]!!

// desktop jni
data class DesktopJniTarget(
    val taskSuffix: String,
    val outputDirName: String,
    val libName: String,
    val libExtension: String,
    val cmakeArgs: List<String> = emptyList(),
    val osCheck: () -> Boolean = { true }
)

val desktopJniTargets = listOf(
    DesktopJniTarget(
        "MacosArm64", "macos-arm64", "libboks2d", "dylib",
        listOf("-DCMAKE_OSX_ARCHITECTURES=arm64")
    ) { currentOs.isMacOsX },
    DesktopJniTarget(
        "MacosX64", "macos-x64", "libboks2d", "dylib",
        listOf("-DCMAKE_OSX_ARCHITECTURES=x86_64")
    ) { currentOs.isMacOsX },
    DesktopJniTarget(
        "LinuxX64", "linux-x64", "libboks2d", "so"
    ) { currentOs.isLinux },
    DesktopJniTarget(
        "WindowsX64", "windows-x64", "boks2d", "dll"
    ) { currentOs.isWindows }
)

val desktopJniBuildTasks = desktopJniTargets.associate { target ->
    val buildDir = jniBuildDir.resolve(target.outputDirName)
    val libsDir = jniLibsDir.resolve(target.outputDirName)

    val configureTask = tasks.register<Exec>("configureJni${target.taskSuffix}") {
        group = "jni"
        description = "Configure JNI for ${target.taskSuffix}"
        onlyIf { target.osCheck() }

        inputs.dir(jniDir)
        inputs.dir(box2dDir.resolve("src"))
        inputs.dir(box2dDir.resolve("include"))
        outputs.file(buildDir.resolve("CMakeCache.txt"))

        doFirst { buildDir.mkdirs() }

        workingDir = buildDir
        commandLine(buildList {
            add(cmakePath)
            addAll(target.cmakeArgs)
            add("-DCMAKE_BUILD_TYPE=Release")
            add("-DBOX2D_DIR=${box2dDir.absolutePath}")
            add(jniDir.absolutePath)
        })
    }

    val buildTask = tasks.register<Exec>("buildJni${target.taskSuffix}") {
        group = "jni"
        description = "Build JNI library for ${target.taskSuffix}"
        dependsOn(configureTask)
        onlyIf { target.osCheck() }

        outputs.file(libsDir.resolve("${target.libName}.${target.libExtension}"))

        workingDir = buildDir
        commandLine(cmakePath, "--build", ".", "--config", "Release")

        doLast {
            libsDir.mkdirs()
            copy {
                from(buildDir) { include("*.${target.libExtension}") }
                if (target.libExtension == "dll") {
                    from(buildDir.resolve("Release")) { include("*.dll") }
                }
                into(libsDir)
            }
        }
    }

    target.taskSuffix to buildTask
}

val buildJniMacosArm64 = desktopJniBuildTasks["MacosArm64"]!!
val buildJniMacosX64 = desktopJniBuildTasks["MacosX64"]!!
val buildJniLinuxX64 = desktopJniBuildTasks["LinuxX64"]!!
val buildJniWindowsX64 = desktopJniBuildTasks["WindowsX64"]!!

val buildJniDesktop = tasks.register("buildJniDesktop") {
    group = "jni"
    description = "Build JNI library for current desktop platform"

    when {
        currentOs.isMacOsX -> {
            dependsOn(buildJniMacosArm64)
            dependsOn(buildJniMacosX64)
        }
        currentOs.isLinux -> dependsOn(buildJniLinuxX64)
        currentOs.isWindows -> dependsOn(buildJniWindowsX64)
    }
}

// android jni
if (androidNdkDir != null) {
    androidAbis.forEach { abi ->
        val abiTaskName = abi.replace("-", "")

        val configureTask = tasks.register<Exec>("configureJniAndroid${abiTaskName.replaceFirstChar { it.uppercase() }}") {
            group = "jni"
            description = "Configure JNI build for Android $abi"

            val outputDir = jniBuildDir.resolve("android-$abi")

            inputs.dir(jniDir)
            inputs.dir(box2dDir.resolve("src"))
            inputs.dir(box2dDir.resolve("include"))
            outputs.dir(outputDir)

            doFirst {
                outputDir.mkdirs()
            }

            workingDir = outputDir
            commandLine(
                cmakePath,
                "-DCMAKE_TOOLCHAIN_FILE=$androidNdkDir/build/cmake/android.toolchain.cmake",
                "-DANDROID_ABI=$abi",
                "-DANDROID_PLATFORM=android-21",
                "-DCMAKE_BUILD_TYPE=Release",
                "-DBOX2D_DIR=${box2dDir.absolutePath}",
                jniDir.absolutePath
            )
        }

        tasks.register<Exec>("buildJniAndroid${abiTaskName.replaceFirstChar { it.uppercase() }}") {
            group = "jni"
            description = "Build JNI library for Android $abi"
            dependsOn(configureTask)

            val outputDir = jniBuildDir.resolve("android-$abi")
            val libsOutputDir = androidJniLibsDir.resolve(abi)

            workingDir = outputDir
            commandLine(cmakePath, "--build", ".", "--config", "Release")

            doLast {
                libsOutputDir.mkdirs()
                copy {
                    from(outputDir) { include("*.so") }
                    into(libsOutputDir)
                }
            }
        }
    }
} else {
    logger.warn("Android NDK not found. Android build tasks will not be available.")
    logger.warn("Set ANDROID_NDK_HOME or install NDK via Android Studio.")
}

val buildJniAndroid = tasks.register("buildJniAndroid") {
    group = "jni"
    description = "Build JNI library for all Android ABIs"
    if (androidNdkDir != null) {
        dependsOn(androidAbis.map { abi ->
            val abiTaskName = abi.replace("-", "")
            "buildJniAndroid${abiTaskName.replaceFirstChar { it.uppercase() }}"
        })
    } else {
        doFirst {
            throw GradleException("Android NDK not found. Set ANDROID_NDK_HOME or install NDK via Android Studio SDK Manager.")
        }
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    jvm {
        compilations.all {
            compileTaskProvider.configure {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_11)
                }
            }
        }
    }

    android {
        namespace = "io.github.joaomcl.boks2d"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        withHostTest {}
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64(),
        iosX64()
    ).forEach {
        it.compilations.getByName("main") {
            cinterops {
                create("box2d") {
                    defFile(project.file("src/nativeInterop/cinterop/box2d.def"))
                    packageName("io.github.joaomcl.boks2d.native")
                    includeDirs(box2dIncludeDir)
                }
            }
        }
    }

    targets.withType<KotlinNativeTarget> {
        // Keep the existing iOS 13 minimum instead of inheriting newer Kotlin defaults.
        compilerOptions {
            freeCompilerArgs.add("-Xoverride-konan-properties=minVersion.ios=13.0")
        }
        binaries.configureEach {
            freeCompilerArgs += "-Xoverride-konan-properties=minVersion.ios=13.0"
        }
        compilations.getByName("main") {
            cinterops.all {
                tasks.named(interopProcessingTaskName) {
                    when {
                        name.contains("iosArm64", ignoreCase = true) && !name.contains("Simulator", ignoreCase = true) -> dependsOn(buildBox2dIosArm64)
                        name.contains("iosSimulatorArm64", ignoreCase = true) -> dependsOn(buildBox2dIosSimulatorArm64)
                        name.contains("iosX64", ignoreCase = true) -> dependsOn(buildBox2dIosX64)
                    }
                }
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {

            }
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
            }
        }

        val jvmCommonMain = create("jvmCommonMain") {
            dependsOn(commonMain.get())
        }

        val jvmCommonTest = create("jvmCommonTest") {
            dependsOn(commonTest.get())
        }

        jvmMain {
            dependsOn(jvmCommonMain)
        }

        jvmTest {
            dependsOn(jvmCommonTest)
        }

        androidMain {
            dependsOn(jvmCommonMain)
        }

        named("androidHostTest") {
            dependsOn(jvmCommonTest)
        }

        val nativeMain = create("nativeMain") {
            dependsOn(commonMain.get())
        }

        val nativeTest = create("nativeTest") {
            dependsOn(commonTest.get())
        }

        iosArm64Main {
            dependsOn(nativeMain)
        }

        iosArm64Test {
            dependsOn(nativeTest)
        }

        iosSimulatorArm64Main {
            dependsOn(nativeMain)
        }

        iosSimulatorArm64Test {
            dependsOn(nativeTest)
        }

        iosX64Main {
            dependsOn(nativeMain)
        }

        iosX64Test {
            dependsOn(nativeTest)
        }
    }
}

androidComponents {
    onVariants { variant ->
        // CI supplies these files from its native matrix and excludes the build task.
        variant.sources.jniLibs?.addStaticSourceDirectory("build/androidJniLibs")
        variant.lifecycleTasks.registerPreBuild(buildJniAndroid)
    }
}

dokka {
    moduleName.set("Boks2D")

    dokkaPublications.configureEach {
        suppressInheritedMembers.set(true)
    }

    dokkaSourceSets.configureEach {
        if (name != "commonMain") {
            suppress.set(true)
        }

        includes.from("Module.md")

        documentedVisibilities(
            org.jetbrains.dokka.gradle.engine.parameters.VisibilityModifier.Public,
            org.jetbrains.dokka.gradle.engine.parameters.VisibilityModifier.Protected
        )

        perPackageOption {
            matchingRegex.set(".*\\.native.*")
            suppress.set(true)
        }
    }
}

mavenPublishing {
    configure(KotlinMultiplatform(javadocJar = JavadocJar.Empty()))
    publishToMavenCentral(automaticRelease = true)
    if (System.getenv("RELEASE_SIGNING_ENABLED") == "true") {
        signAllPublications()
    }
}

tasks.named<Jar>("jvmJar") {
    dependsOn(buildJniMacosArm64)
    dependsOn(buildJniMacosX64)

    from(jniLibsDir) {
        into("META-INF/native")
    }
}

tasks.withType<Test>().configureEach {
    dependsOn(buildJniDesktop)

    val arch = System.getProperty("os.arch")
    val libDir = when {
        currentOs.isMacOsX && arch == "aarch64" -> jniLibsDir.resolve("macos-arm64")
        currentOs.isMacOsX -> jniLibsDir.resolve("macos-x64")
        currentOs.isLinux -> jniLibsDir.resolve("linux-x64")
        currentOs.isWindows -> jniLibsDir.resolve("windows-x64")
        else -> jniLibsDir
    }

    systemProperty("java.library.path", libDir.absolutePath)
}

val verifyArtifacts = tasks.register("verifyArtifacts") {
    group = "verification"
    description = "Verify all artifacts contain the expected native libraries"
    dependsOn("publishToMavenLocal")

    val artifactVersion = project.version.toString()
    val mavenLocal = file("${System.getProperty("user.home")}/.m2/repository/${project.group.toString().replace('.', '/')}")
    val isCI = providers.environmentVariable("CI").orNull == "true"

    doLast {
        val errors = mutableListOf<String>()

        fun File.zipContents() = ZipFile(this).use { zip ->
            zip.entries().asSequence().map { it.name }.toList()
        }

        fun findArtifact(pattern: String) = mavenLocal.walkTopDown()
            .firstOrNull { it.name.matches(Regex(pattern)) }

        println("\nJVM JAR:")
        val jvmJar = findArtifact(".*-jvm-${artifactVersion}\\.jar$")
            ?.takeIf { !it.name.contains("sources") && !it.name.contains("javadoc") }

        if (jvmJar == null) {
            errors += "JVM JAR not found"
        } else {
            val natives = jvmJar.zipContents().filter {
                it.startsWith("META-INF/native/") && it.matches(Regex(".*\\.(dylib|so|dll)$"))
            }
            println("Found ${natives.size} native libs")

            val missing = listOf("dylib" to "macOS", "so" to "Linux", "dll" to "Windows")
                .filter { (ext, _) -> natives.none { n -> n.endsWith(".$ext") } }

            missing.forEach { (_, os) ->
                if (isCI) errors += "JVM: Missing $os native"
                else println("WARN: Missing $os native lib (expected in local build)")
            }
        }

        println("\nAndroid AAR:")
        val aar = findArtifact(".*-android-${artifactVersion}\\.aar$")

        if (aar == null) {
            errors += "Android AAR not found"
        } else {
            val abis = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")
            val natives = aar.zipContents().filter { it.startsWith("jni/") && it.endsWith(".so") }
            val missing = abis.filter { abi -> natives.none { it.contains("/$abi/") } }

            if (missing.isNotEmpty()) errors += "Android: Missing ABIs: ${missing.joinToString()}"
            else println("✓ All ${abis.size} ABIs present")
        }

        println("\niOS klibs:")
        listOf("iosarm64", "iossimulatorarm64", "iosx64").forEach { target ->
            val dir = mavenLocal.resolve("boks2d-$target/$artifactVersion")

            val mainKlib = dir.resolve("boks2d-$target-${artifactVersion}.klib")
            if (!mainKlib.exists()) {
                errors += "iOS $target: Main klib not found"
            } else if (mainKlib.zipContents().none { it.endsWith(".knm") }) {
                errors += "iOS $target: No Kotlin IR in main klib"
            }

            val cinteropKlib = dir.resolve("boks2d-$target-${artifactVersion}-cinterop-box2d.klib")
            if (!cinteropKlib.exists()) {
                errors += "iOS $target: Cinterop klib not found"
            } else if (cinteropKlib.zipContents().none { it.contains("libbox2d.a") }) {
                errors += "iOS $target: No libbox2d.a in cinterop"
            }
        }
        println("✓ Checked 3 targets")

        println("\n" + "=".repeat(50))
        if (errors.isNotEmpty()) {
            errors.forEach { println("ERROR: $it") }
            throw GradleException("Verification FAILED: ${errors.size} error(s)")
        }
        println("✓ All verifications passed!")
    }
}
