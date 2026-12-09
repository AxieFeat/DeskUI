# DeskUI

![Latest version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Frepo.arial.su%2Fsnapshots%2Fdesk%2Fui%2Fdeskui-core%2Fmaven-metadata.xml&label=Latest%20version&style=for-the-badge&color=6366f1)

[English](README.md) | [Русский](README_ru.md)

ToDo... Fill information about DeskUI

### Requirements
- JDK 21 or higher
- Any lang for JVM

### Setup

1. Specify the DeskUI repository:
> Method 1: Via a third-party repository that contains DeskUI
> ```kotlin
> repositories {
>     maven("https://repo.arial.su/releases")
> 
>     // ...Or if you want to use snapshots
>     maven("https://repo.arial.su/snapshots")
> }
> ```

> Method 2: Via GitHub Packages
> ```kotlin
> repositories {
>     maven("https://maven.pkg.github.com/AxieFeat/DeskUI") {
>         credentials {
>             // GitHub Packages requires authentication :(
>
>             username = System.getenv("GITHUB_ACTOR") // System environment variable with your GitHub login
>             password = System.getenv("GITHUB_TOKEN") // System environment variable with your GitHub token
>         }
>     }
> }
> ```

> Method 3: Via JitPack
> ```kotlin
> repositories {
>     maven("https://jitpack.io")
> }
> ```

2. Add the dependency to your project:
```kotlin
dependencies {
    // Version of DeskUI can be first 7 symbols of commit hash.
    // Hash of commit can be taked from history - https://github.com/AxieFeat/DeskUI/commits/master/
    
    // Or if you want to use a specific version
    // See the top of this README for the latest version.
    
    implementation("desk.ui:deskui-core:<version>")
}
```