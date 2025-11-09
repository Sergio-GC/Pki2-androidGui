package ch.zemog.ki2.gui.screen

sealed class Screen(val title: String, val route: String) {
    object Home: Screen(title = "Home", route = "home")
    object EditWDay: Screen(title = " wday", route = "editwday")
    object Kids: Screen(title = "Kids", route = "kids")
    object EditKid: Screen(title = " kid", route = "editkid")
    object Prices: Screen(title = "Prices", route = "prices")
}