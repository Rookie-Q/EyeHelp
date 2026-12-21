package com.qjh.eyehelp.ui.theme

import androidx.compose.ui.unit.dp

/**
 * 间距阶梯：页面统一按 4dp 的倍数取间距，不再各页手写数字。
 * 依据：8dp 网格，小间距用 4dp 微调。
 */
object EyeHelpSpacing {
    val xxs = 2.dp      // 图标与文字之间的紧凑间距
    val xs = 4.dp       // 标签内边距
    val sm = 8.dp       // 相邻控件之间
    val md = 12.dp      // 表单行内元素
    val lg = 16.dp      // 段落之间
    val xl = 20.dp      // 页面左右边距、卡片内边距
    val xxl = 24.dp     // 区块之间
    val xxxl = 32.dp    // 首屏大留白

    /** 页面左右安全边距 */
    val screenHorizontal = 20.dp

    /** 卡片内边距 */
    val cardPadding = 20.dp

    /** 列表项上下内边距 */
    val listItemVertical = 14.dp
}

/**
 * 尺寸阶梯：控件高度、图标与分割线粗细。
 */
object EyeHelpSizes {
    val iconSm = 16.dp
    val iconMd = 20.dp
    val iconLg = 24.dp

    /** 主按钮高度 */
    val buttonHeight = 52.dp

    /** 输入框默认高度 */
    val fieldHeight = 56.dp

    /** 列表项最小高度，保证可点区域 */
    val listItemMinHeight = 56.dp

    val divider = 1.dp
}
