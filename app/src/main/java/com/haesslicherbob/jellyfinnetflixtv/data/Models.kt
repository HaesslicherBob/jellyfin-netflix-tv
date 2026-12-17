package com.haesslicherbob.jellyfinnetflixtv.data

data class User(
    val id: String,
    val name: String,
)

data class Item(
    val id: String,
    val name: String,
    val type: String,
    val seriesName: String?,
    val year: Int?,
    val genres: List<String>,
    val imageUrl: String?,
    val backdropUrl: String?,
)

data class Row(
    val id: String,
    val title: String,
    val items: List<Item>,
)

data class PlayInfo(
    val itemId: String,
    val name: String,
    val streamUrl: String,
)
