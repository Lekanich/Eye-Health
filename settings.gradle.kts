rootProject.name = "Eye-Health"

pluginManagement {
	repositories {
		maven("https://oss.sonatype.org/content/repfixositories/snapshots/")
		gradlePluginPortal()
		mavenCentral()
	}
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
