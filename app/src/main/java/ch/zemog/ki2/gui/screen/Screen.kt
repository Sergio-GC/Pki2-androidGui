package ch.zemog.ki2.gui.screen

sealed class Screen(val title: String, val route: String) {
    object Home: Screen(title = "Home", route = "home")
    object EditWDay: Screen(title = "Edit WDay", route = "editwday")
    object Kids: Screen(title = "Kids", route = "kids")
}