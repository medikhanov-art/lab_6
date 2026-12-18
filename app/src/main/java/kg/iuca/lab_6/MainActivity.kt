package kg.iuca.lab_6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kg.iuca.lab_6.ui.ExpenseScreen
import kg.iuca.lab_6.ui.theme.Lab_6Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab_6Theme {
                ExpenseScreen()
            }
        }
    }
}
