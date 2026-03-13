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

    sourceSets {
        commonMain.dependencies {
            implementation("io.github.joaomcl:boks2d:0.1.0")
            implementation("com.soywiz.korlibs.kbox2d:kbox2d:3.3.0")
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation("org.dyn4j:dyn4j:5.0.2")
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
