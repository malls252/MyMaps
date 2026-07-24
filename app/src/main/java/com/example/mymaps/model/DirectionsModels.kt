package com.example.mymaps.model

data class DirectionsResponse(
    val routes: List<Route>,
    val status: String,
    val error_message: String?
)

data class Route(
    val legs: List<Leg>,
    val overview_polyline: Polyline
)

data class Leg(
    val distance: TextValue,
    val duration: TextValue
)

data class Polyline(
    val points: String
)

data class TextValue(
    val text: String,
    val value: Int
)
