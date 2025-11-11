package ch.zemog.ki2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import ch.zemog.ki2.gui.screen.AppNav
import ch.zemog.ki2.ui.theme.Ki2Theme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            Ki2Theme {
                AppNav()
            }
        }
    }
}