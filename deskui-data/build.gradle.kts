plugins {
    id("deskui.publishing")
    id("deskui.javafx")
}

dependencies {
    api(projects.deskuiCore)
    api(projects.deskuiControls)
}
