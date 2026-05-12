package com.sante.priceindex.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

class PdfGenerator {
    fun generateEarningReport(context: Context, totalSales: Double, totalProfit: Double): File? {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(300, 600, 1).create()
        val page = document.startPage(pageInfo)

        val canvas: Canvas = page.canvas
        val paint = Paint()
        paint.color = Color.BLACK
        paint.textSize = 16f

        canvas.drawText("Sante-Price Index", 10f, 25f, paint)
        paint.textSize = 12f
        canvas.drawText("Daily Earnings Report", 10f, 50f, paint)
        canvas.drawText("Total Sales: ₹$totalSales", 10f, 80f, paint)
        canvas.drawText("Total Net Profit: ₹$totalProfit", 10f, 100f, paint)

        document.finishPage(page)

        val dir = context.getExternalFilesDir(null)
        val file = File(dir, "Earnings_Report.pdf")
        
        return try {
            document.writeTo(FileOutputStream(file))
            document.close()
            file
        } catch (e: Exception) {
            document.close()
            null
        }
    }
}
