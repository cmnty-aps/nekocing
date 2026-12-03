package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Minimalist custom Material vector icons replacing the ~25 MB material-icons-extended library.
 */
object AppIcons {
  val BrokenImage: ImageVector by lazy {
    vectorIcon(
      "BrokenImage",
      "M21,5v6.59l-3,-3.01l-4,4.01l-4,-4l-4,4l-3,-3.01V5c0,-1.1 0.9,-2 2,-2h14c1.1,0 2,0.9 2,2zm-3,6.42l3,3.01V19c0,1.1 -0.9,2 -2,2H5c-1.1,0 -2,-0.9 -2,-2v-6.58l3,2.99l4,-4l4,4l4,-3.99z",
    )
  }

  val CloudOff: ImageVector by lazy {
    vectorIcon(
      "CloudOff",
      "M19.35,10.04C18.67,6.59 15.64,4 12,4c-1.48,0 -2.85,0.43 -4.01,1.17l1.46,1.46C10.21,6.23 11.08,6 12,6c3.04,0 5.5,2.46 5.5,5.5v0.5H19c1.66,0 3,1.34 3,3c0,1.13 -0.64,2.11 -1.56,2.62l1.45,1.45C23.16,18.16 24,16.68 24,15c0,-2.64 -2.05,-4.78 -4.65,-4.96zM3,5.27l2.75,2.74C2.56,8.15 0,10.77 0,14c0,3.31 2.69,6 6,6h11.73l2,2l1.41,-1.41L4.41,3.86L3,5.27zM7.73,10l8,8H6c-2.21,0 -4,-1.79 -4,-4s1.79,-4 4,-4h1.73z",
    )
  }

  val Inbox: ImageVector by lazy {
    vectorIcon(
      "Inbox",
      "M19,3H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2zm0,16H5v-3h3.56c0.69,1.19 1.97,2 3.45,2s2.75,-0.81 3.45,-2H19v3zm0,-5h-4.99c0,1.1 -0.9,2 -2,2s-2,-0.9 -2,-2H5V5h14v9z",
    )
  }

  val Tune: ImageVector by lazy {
    vectorIcon(
      "Tune",
      "M3,17v2h6v-2H3zM3,5v2h10V5H3zm10,16v-2h8v-2h-8v-2h-2v6h2zM7,9v2H3v2h4v2h2V9H7zm14,4v-2H11v2h10zm-6,-4h2V7h4V5h-4V3h-2v6z",
    )
  }

  val Fullscreen: ImageVector by lazy {
    vectorIcon(
      "Fullscreen",
      "M7,14H5v5h5v-2H7v-3zm-2,-4h2V7h3V5H5v5zm12,7h-3v2h5v-5h-2v3zM14,5v2h3v3h2V5h-5z",
    )
  }

  val FullscreenExit: ImageVector by lazy {
    vectorIcon(
      "FullscreenExit",
      "M5,16h3v3h2v-5H5v2zm3,-8H5v2h5V5H8v3zm6,11h2v-3h3v-2h-5v5zm2,-11V5h-2v5h5V8h-3z",
    )
  }

  val Casino: ImageVector by lazy {
    vectorIcon(
      "Casino",
      "M19,3H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2zm0,16H5V5h14v14z",
      "M6,16.5a1.5,1.5 0 1,0 3,0a1.5,1.5 0 1,0 -3,0z",
      "M6,7.5a1.5,1.5 0 1,0 3,0a1.5,1.5 0 1,0 -3,0z",
      "M10.5,12a1.5,1.5 0 1,0 3,0a1.5,1.5 0 1,0 -3,0z",
      "M15,16.5a1.5,1.5 0 1,0 3,0a1.5,1.5 0 1,0 -3,0z",
      "M15,7.5a1.5,1.5 0 1,0 3,0a1.5,1.5 0 1,0 -3,0z",
    )
  }

  val Download: ImageVector by lazy {
    vectorIcon(
      "Download",
      "M18,15v3H6v-3H4v3c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2v-3h-2zm-1,-4l-1.41,-1.41L13,12.17V4h-2v8.17L8.41,9.59L7,11l5,5l5,-5z",
    )
  }

  val ExploreFilled: ImageVector by lazy {
    vectorIcon(
      "ExploreFilled",
      "M12,10.9c-0.61,0 -1.1,0.49 -1.1,1.1s0.49,1.1 1.1,1.1c0.61,0 1.1,-0.49 1.1,-1.1s-0.49,-1.1 -1.1,-1.1zM12,2C6.48,2 2,6.48 2,12s4.48,10 10,10s10,-4.48 10,-10S17.52,2 12,2zm2.19,12.19L6,18l3.81,-8.19L18,6l-3.81,8.19z",
    )
  }

  val ExploreOutlined: ImageVector by lazy {
    vectorIcon(
      "ExploreOutlined",
      "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10s10,-4.48 10,-10S17.52,2 12,2zm0,18c-4.41,0 -8,-3.59 -8,-8s3.59,-8 8,-8s8,3.59 8,8s-3.59,8 -8,8zm-5.5,-2.5l7.51,-3.49L17.5,6.5L9.99,9.99L6.5,17.5zm5.5,-6.6c0.61,0 1.1,0.49 1.1,1.1s-0.49,1.1 -1.1,1.1s-1.1,-0.49 -1.1,-1.1s0.49,-1.1 1.1,-1.1z",
    )
  }

  val ViewListFilled: ImageVector by lazy {
    vectorIcon(
      "ViewListFilled",
      "M3,14h4v-4H3v4zm0,5h4v-4H3v4zM3,9h4V5H3v4zm5,5h13v-4H8v4zm0,5h13v-4H8v4zM8,5v4h13V5H8z",
    )
  }

  val ViewListOutlined: ImageVector by lazy {
    vectorIcon(
      "ViewListOutlined",
      "M3,5v14h18V5H3zm4,2v2H5V7h2zm-2,6v-2h2v2H5zm0,2h2v2H5v-2zm14,2H9v-2h10v2zm0,-4H9v-2h10v2zm0,-4H9V7h10v2z",
    )
  }

  val CalendarMonthFilled: ImageVector by lazy {
    vectorIcon(
      "CalendarMonthFilled",
      "M19,4h-1V2h-2v2H8V2H6v2H5c-1.11,0 -1.99,0.9 -1.99,2L3,20c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V6c0,-1.1 -0.9,-2 -2,-2zm0,16H5V10h14v10zM9,14H7v-2h2v2zm4,0h-2v-2h2v2zm4,0h-2v-2h2v2zm-8,4H7v-2h2v2zm4,0h-2v-2h2v2zm4,0h-2v-2h2v2z",
    )
  }

  val CalendarMonthOutlined: ImageVector by lazy {
    vectorIcon(
      "CalendarMonthOutlined",
      "M19,4h-1V2h-2v2H8V2H6v2H5c-1.11,0 -1.99,0.9 -1.99,2L3,20c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V6c0,-1.1 -0.9,-2 -2,-2zm0,16H5V10h14v10zm0,-12H5V6h14v2zM9,14H7v-2h2v2zm4,0h-2v-2h2v2zm4,0h-2v-2h2v2zm-8,4H7v-2h2v2zm4,0h-2v-2h2v2zm4,0h-2v-2h2v2z",
    )
  }

  private fun vectorIcon(name: String, vararg paths: String): ImageVector =
    ImageVector.Builder(
      name = name,
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
    ).apply {
      val fill = SolidColor(Color.Black)
      paths.forEach { d ->
        addPath(pathData = PathParser().parsePathString(d).toNodes(), fill = fill)
      }
    }.build()
}
