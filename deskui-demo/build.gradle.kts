plugins {
    application
    id("deskui.base")
    id("deskui.javafx")
}

dependencies {
    implementation(projects.deskuiAll)
}

application {
    mainClass.set("desk.ui.demo.DeskDemoLauncher")
}

tasks.test {
    systemProperty("screenshotsDir", System.getProperty("screenshotsDir", ""))
}
