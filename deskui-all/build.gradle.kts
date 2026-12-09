plugins {
    id("deskui.publishing")
    id("deskui.javafx")
}

dependencies {
    api(projects.deskuiCore)
    api(projects.deskuiControls)
    api(projects.deskuiLayout)
    api(projects.deskuiData)
    api(projects.deskuiCharts)
    api(projects.deskuiThemeKids)
}
