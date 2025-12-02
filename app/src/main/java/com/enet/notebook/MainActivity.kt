package com.enet.notebook.ui.screens

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.enet.notebook.ui.theme.NoteBookTheme


@Suppress("DEPRECATION")
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
          setContent{
              NoteBookTheme(darkTheme = false, dynamicColor = false) {
                    MyApp(modifier = Modifier.fillMaxSize())
            }
        }
    }


@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun MyApp(modifier: Modifier = Modifier) {

}

}



