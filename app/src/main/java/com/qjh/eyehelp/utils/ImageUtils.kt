package com.qjh.eyehelp.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * 图片处理工具类
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
object ImageUtils {

    /**
     * 将资源图片文件转为字节流
     * @param imgResId      资源文件id
     * @return [ByteArray]  图片的字节流
     */
    fun getImgByte(context: Context, imgResId: Int): ByteArray {
        val bitmap = BitmapFactory.decodeResource(context.resources, imgResId)
        val size = bitmap.width * bitmap.height * 4
        val out = ByteArrayOutputStream(size)
        try {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            return out.toByteArray()
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            out.close()
        }
        return ByteArray(0)
    }
}