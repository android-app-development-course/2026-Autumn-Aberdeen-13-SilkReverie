package com.silkreverie.app.data

import com.silkreverie.app.R
import com.silkreverie.app.model.Product

object DemoData {
    // 新增商品主图来自用户提供的课程演示图包；仅限课堂项目使用，真实商用上架前须取得原商家授权。
    val products = listOf(
        Product("YY-CS-M-26-001", "香云纱立领衬衫", 899, "CS", "衬衫", imageRes = R.drawable.goods_collar_shirt, desc = "薯莨浸染，河泥覆面，三蒸九煮十八晒。立领盘扣，日常可穿。"),
        Product("YY-WT-M-26-001", "香云纱休闲外套", 1699, "WT", "外套", imageRes = R.drawable.goods_casual_jacket, colors = listOf("墨黑", "苔绿"), desc = "挺括有型，越穿越亮。春秋季外搭首选。"),
        Product("YY-KZ-M-26-001", "香云纱直筒长裤", 699, "KZ", "长裤", imageRes = R.drawable.goods_trousers, colors = listOf("墨黑", "石灰"), desc = "垂坠透气，夏日不贴身。"),
        Product("YY-CS-M-26-002", "香云纱短袖衬衫", 759, "CS", "衬衫", imageRes = R.drawable.goods_short_sleeve, colors = listOf("米白", "靛蓝"), desc = "轻量短袖款，入门香云纱的第一件。"),
        Product("YY-TZ-M-26-001", "香云纱对襟套装", 2399, "TZ", "套装", imageRes = R.drawable.goods_front_open_set, colors = listOf("墨黑"), sizes = listOf("L", "XL"), desc = "对襟上衣配长裤，茶席会友两相宜。"),
        Product("YY-PS-M-26-001", "香云纱围巾", 299, "PS", "配饰", sizes = listOf("均码"), desc = "小件入门，送礼自用皆宜。"),
        Product("YY-CS-M-26-003", "香云纱男式立领上衣", 899, "CS", "衬衫", R.drawable.goods_shirt, listOf("墨黑", "薯莨棕", "靛蓝"), listOf("M", "L", "XL", "XXL"), "薯莨浸染，河泥覆面，立领盘扣男款上衣。AI 试衣案例样品。", true),
        Product("YY-WT-M-26-002", "香云纱男式休闲外套", 1699, "WT", "外套", R.drawable.goods_jacket, listOf("墨黑", "苔绿"), listOf("L", "XL", "XXL"), "挺括有型，越穿越亮，春秋男装外搭。AI 试衣案例样品。", true),
        Product("YY-KZ-M-26-002", "香云纱男式长裤", 699, "KZ", "长裤", R.drawable.goods_trousers, listOf("墨黑", "石灰"), listOf("M", "L", "XL"), "垂坠透气，夏日不贴身。AI 试衣案例样品。", true)
    )

    val categories = listOf("全部" to "ALL", "衬衫" to "CS", "外套" to "WT", "长裤" to "KZ", "套装" to "TZ", "配饰" to "PS")
    val samples = products.filter { it.isSample }
}
