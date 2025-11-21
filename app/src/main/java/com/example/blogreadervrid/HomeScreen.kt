package com.example.blogreadervrid

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import com.example.blogreadervrid.room.BlogPostEntity
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.window.Popup
import androidx.room.util.wrapMappedColumns

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun HomeScreen(viewModel: BlogViewModel, onBlogClick: (String) -> Unit) {
    val blogs by viewModel.blogs.collectAsState()
    val listState = rememberLazyListState()
    val context = LocalContext.current
    var shouldRefresh by remember { mutableStateOf(false) }
    var isInternetAvailable= CheckNetwork.isInternetAvailable()
    var buttonText by remember { mutableStateOf("Turn on Internet") }
    var showPopup by remember { mutableStateOf(true) }




    LaunchedEffect(listState) {

        Log.d("CCCCCCCCCC",isInternetAvailable.toString())
        snapshotFlow { listState.layoutInfo }
            .collect { layoutInfo ->
                val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                if (lastVisibleItemIndex >= blogs.size - 2 && !viewModel.isFetching) {
                    viewModel.fetchBlogs()
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Top Blogs", color = Color.White) },
                colors = TopAppBarColors(
                    containerColor = Color(0xA61C1C1C),
                    titleContentColor = Color.White,
                    scrolledContainerColor = Color.Black,
                    actionIconContentColor = Color.Black,
                    navigationIconContentColor = Color.Black
                ),
                actions = {
                    if (!isInternetAvailable) {
                        Row() {
                            Button(onClick = {
                                if (buttonText == "Turn on Internet") {
                                    context.startActivity(Intent(android.provider.Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
                                    shouldRefresh = true
                                    buttonText = "Refresh"

                                } else {
                                    shouldRefresh = true
                                }
                            }) {
                                Text(buttonText)
                            }
                        }
                    }
                }
            )
        },
        containerColor = Color.Black
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(color = Color.Black)
        ) {
            if (!isInternetAvailable) {
                if (showPopup) {
                    Popup(
                        alignment = Alignment.Center,
                        onDismissRequest = { showPopup = false },
                        content = {
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White)
                                    .height(105.dp)
                                    .width(240.dp)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Need Internet Connection!",
                                    color = Color.Black,
                                    fontSize = 17.sp
                                )
                                Text(
                                    "Click to see offline list",
                                    color = Color.Black,
                                    fontSize = 17.sp
                                )
                            }
                        }
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LazyColumn {
                            items(blogs) { blog ->
                                BlogItem(blog, onBlogClick, context,isInternetAvailable)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(state = listState, modifier = Modifier.padding(3.dp)) {
                    items(blogs) { blog ->
                        BlogItem(blog, onBlogClick, context,isInternetAvailable)
                    }
                    item {
                        if (viewModel.isFetching) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                            }
                        }
                    }
                }
            }

        }
    }
}

@Composable
fun BlogItem(blog: BlogPostEntity, onBlogClick: (String) -> Unit, context: Context, isInternetAvailable: Boolean) {
    var showDialog by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .wrapContentHeight()
            .fillMaxWidth()
            .padding(8.dp)
            .background(color = Color.Transparent)
            .clickable {
                if (isInternetAvailable) {
                    onBlogClick(blog.link)
                } else {
                    showDialog = true
                }
            },
        colors = CardColors(
            containerColor = Color(0x23FFFFFF),
            contentColor = Color.White,
            disabledContentColor = Color.White,
            disabledContainerColor = Color(0x19A39999)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = decodeHtml(blog.title), fontSize = 16.sp
            )
        }
    }
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("No Internet Connection") },
            text = {
                Text(
                    "Please turn on your internet connection to view this blog.",
                    fontSize = 15.sp
                )
            },
            confirmButton = {
                Button(onClick = {
                    context.startActivity(Intent(android.provider.Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
                    showDialog = false
                }) {
                    Text("Turn On Internet")
                }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

fun decodeHtml(htmlText: String): String {
    return HtmlCompat.fromHtml(htmlText, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
}
