import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters

abstract class TimestampSource : ValueSource<String, ValueSourceParameters.None> {
    override fun obtain(): String =
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"))
}

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.composeCompiler)
}

val benchmarkRunId: String = providers.gradleProperty("benchmarkRunId")
    .orElse(providers.of(TimestampSource::class.java) {})
    .get()

kotlin {
    jvm()
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    targets.withType<org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget>().configureEach {
        compilerOptions {
            freeCompilerArgs.add("-Xoverride-konan-properties=minVersion.ios=13.0")
        }
        binaries.configureEach {
            freeCompilerArgs += "-Xoverride-konan-properties=minVersion.ios=13.0"
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.boks2d)
            implementation(libs.kbox2d)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.dyn4j)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

compose.desktop {
    application {
        mainClass = "MainKt"
    }
}

composeCompiler {
    targetKotlinPlatforms.set(setOf(org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.jvm))
}

// jvm test
tasks.named<Test>("jvmTest") {
    outputs.upToDateWhen { false }
    systemProperty("benchmark.runId", benchmarkRunId)
    systemProperty("benchmark.resultsDir", "${projectDir}/results")
}

// native test
tasks.withType<org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest>().configureEach {
    outputs.upToDateWhen { false }
    environment("SIMCTL_CHILD_BENCHMARK_RUN_ID", benchmarkRunId)
    environment("SIMCTL_CHILD_BENCHMARK_RESULTS_DIR", "${projectDir}/results")
}

tasks.register("runBenchmarks") {
    group = "benchmark"
    description = "Run all benchmarks (JVM + iOS simulator) saving results to results/$benchmarkRunId/"
    dependsOn("jvmTest", "iosSimulatorArm64Test")
}
