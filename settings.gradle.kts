pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
    }
}

rootProject.name = "trezoa"
include(":trezoa")
include(":trezoapublickeys")
include(":base58")
include(":trezoaeddsa")
include(":amount")
include(":readapi")
include(":rpc")
include(":signer")
include(":mplbubblegum")
include(":mpltokenmetadata")
