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
