package ze.ebooks.reader.zddt3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import ze.ebooks.reader.zddt3.core.designsystem.theme.ReaderAppTheme
import ze.ebooks.reader.zddt3.navigation.ReaderNavHost

/** Single activity hosting the navigation graph. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReaderAppTheme {
                ReaderNavHost()
            }
        }
    }
}
