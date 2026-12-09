# DeskUI

![Latest version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Frepo.arial.su%2Fsnapshots%2Fdesk%2Fui%2Fdeskui-core%2Fmaven-metadata.xml&label=Latest%20version&style=for-the-badge&color=6366f1)

[English](README.md) | [Русский](README_ru.md)

ТуДу... Заполнить информацию о DeskUI

### Требования
- JDK 21 или выше
- Любой язык для JVM

### Установка

1. Укажите репозиторий проекта DeskUI:
> Метод 1: Через сторонний репозиторий, который содержит DeskUI
> ```kotlin
> repositories {
>     maven("https://repo.arial.su/releases")
> 
>     // ...Или если вы хотите использовать снапшоты
>     maven("https://repo.arial.su/snapshots")
> }
> ```

> Метод 2: Через GitHub Packages
> ```kotlin
> repositories {
>     maven("https://maven.pkg.github.com/AxieFeat/DeskUI") {
>         credentials {
>             // GitHub Packages требует авторизации :(
>
>             username = System.getenv("GITHUB_ACTOR") // Переменная окружения с вашим логином GitHub
>             password = System.getenv("GITHUB_TOKEN") // Переменная с вашим токеном GitHub
>         }
>     }
> }
> ```

> Метод 3: Через JitPack
> ```kotlin
> repositories {
>     maven("https://jitpack.io")
> }
> ```
2. Добавьте зависимость в ваш проект:
```kotlin
dependencies {
    // Версия DeskUI может быть первыми 7 символами хеша коммита.
    // Хеш коммита можно взять из истории - https://github.com/AxieFeat/DeskUI/commits/master/

    // Или если вы хотите использовать конкретную версию
    // Посмотрите в начало этого README для последней версии.

    implementation("desk.ui:deskui-core:<version>")
}
```