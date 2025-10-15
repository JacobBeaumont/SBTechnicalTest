package com.example.sbtechincaltest.photoScreen

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.sbtechincaltest.ui.theme.SBTechnicalTestTheme

@Composable
fun PhotoItem(item: ImageItem) {
    // Only applying vertical padding of 8dp here; our LazyColumn will have content padding
    // so we don't clip the top and bottom segments of the first and last element respectively
    Card(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = MaterialTheme.colorScheme.primaryContainer),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Card {
                Image(
                    painter = rememberAsyncImagePainter(item.thumbnail), // Coil loading thumbnail image url from API
                    contentDescription = item.title,
                    modifier = Modifier
                        .background(color = MaterialTheme.colorScheme.secondaryContainer) // Different background to differentiate image from the rest of the Element
                        .size(120.dp)
                        .clip(shape = RoundedCornerShape(15.dp, 15.dp, 15.dp, 15.dp))
                )
            }
            Text(
                item.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun LightModePreview() {
    SBTechnicalTestTheme {
        PhotoItem(ImageItem(1, "Light Mode", ""))
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DarkModePreview() {
    SBTechnicalTestTheme {
        PhotoItem(ImageItem(1, "Dark Mode", ""))
    }
}