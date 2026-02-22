includeBuild("../kord") {
    dependencySubstitution {
        substitute(module("dev.kord:core-voice")).using(project(":core-voice"))
    }
}