package com.kuliner.msme.admin.ui.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.kuliner.msme.admin.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object TableQrPrinter {

    private const val COLOR_PAPER_BG = 0xFFFBF7EF.toInt()
    private const val COLOR_CARD_BG = 0xFFFFFFFF.toInt()
    private const val COLOR_BORDER = 0xFFE2D7C5.toInt()
    private const val COLOR_SAMBAL = 0xFFC2361F.toInt()
    private const val COLOR_KREMES = 0xFFD9932B.toInt()
    private const val COLOR_ARANG_900 = 0xFF1B1411.toInt()
    private const val COLOR_ARANG_700 = 0xFF473A32.toInt()
    private const val COLOR_ARANG_500 = 0xFF7A6A5F.toInt()

    /** Download a high-resolution software Bitmap of the QR code via Coil. */
    suspend fun fetchQrBitmap(context: Context, qrUrl: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val highResUrl =
                "https://api.qrserver.com/v1/create-qr-code/?size=600x600&margin=1&ecc=M&data=${Uri.encode(qrUrl)}"
            val loader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(highResUrl)
                .allowHardware(false)
                .build()
            val result = loader.execute(request)
            if (result is SuccessResult) {
                (result.drawable as? BitmapDrawable)?.bitmap
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    /** Draw the branded Aroma table-tent card onto any Canvas (PDF vector or high-DPI PNG). */
    private fun drawTableTent(
        context: Context,
        canvas: Canvas,
        width: Float,
        height: Float,
        tableLabel: String,
        qrUrl: String,
        qrBitmap: Bitmap
    ) {
        val gloock = ResourcesCompat.getFont(context, R.font.gloock_regular) ?: Typeface.SERIF
        val jakartaBold =
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_bold) ?: Typeface.DEFAULT_BOLD
        val jakartaExtraBold =
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_extrabold) ?: jakartaBold
        val jakartaMed =
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_medium) ?: Typeface.DEFAULT
        val monoMed =
            ResourcesCompat.getFont(context, R.font.ibm_plex_mono_medium) ?: Typeface.MONOSPACE

        // Warm paper background
        canvas.drawColor(COLOR_PAPER_BG)

        val marginX = width * 0.055f
        val marginY = height * 0.039f
        val cardRect = RectF(marginX, marginY, width - marginX, height - marginY)
        val cardRadius = width * 0.045f

        // Outer card fill & crisp border
        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_CARD_BG
            style = Paint.Style.FILL
        }
        val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = width * 0.004f
        }
        canvas.drawRoundRect(cardRect, cardRadius, cardRadius, cardFill)
        canvas.drawRoundRect(cardRect, cardRadius, cardRadius, cardBorder)

        // Subtle Sambal top accent strip clipped inside card
        canvas.save()
        val clipPath = android.graphics.Path().apply {
            addRoundRect(cardRect, cardRadius, cardRadius, android.graphics.Path.Direction.CW)
        }
        canvas.clipPath(clipPath)
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_SAMBAL }
        canvas.drawRect(cardRect.left, cardRect.top, cardRect.right, cardRect.top + height * 0.014f, accentPaint)
        canvas.restore()

        val centerX = width / 2f

        // 1. Vector Aroma Brand Mark
        val logoSize = (width * 0.12f).toInt()
        val logoTop = (height * 0.072f).toInt()
        val logoDrawable = ContextCompat.getDrawable(context, R.drawable.ic_aroma_mark_light)
        if (logoDrawable != null) {
            val left = (centerX - logoSize / 2f).toInt()
            logoDrawable.setBounds(left, logoTop, left + logoSize, logoTop + logoSize)
            logoDrawable.draw(canvas)
        }

        // 2. Brand Wordmark ("Aroma") in Gloock
        val wordmarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = gloock
            textSize = width * 0.088f
            color = COLOR_ARANG_900
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Aroma", centerX, height * 0.228f, wordmarkPaint)

        // 3. Brand Subtitle
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = jakartaBold
            textSize = width * 0.022f
            letterSpacing = 0.18f
            color = COLOR_ARANG_500
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("AYAM GORENG LENGKUAS", centerX, height * 0.256f, subtitlePaint)

        // 4. Prominent Table Pill Badge (Meja 01)
        val tablePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = jakartaExtraBold
            textSize = width * 0.062f
            color = COLOR_CARD_BG
            textAlign = Paint.Align.CENTER
        }
        val tableTextWidth = tablePaint.measureText(tableLabel)
        val pillPadX = width * 0.08f
        val pillTop = height * 0.282f
        val pillHeight = height * 0.062f
        val pillRect = RectF(
            centerX - (tableTextWidth / 2f + pillPadX),
            pillTop,
            centerX + (tableTextWidth / 2f + pillPadX),
            pillTop + pillHeight
        )
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_SAMBAL }
        canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, pillPaint)

        val textBaseline = pillRect.centerY() - (tablePaint.descent() + tablePaint.ascent()) / 2f
        canvas.drawText(tableLabel, centerX, textBaseline, tablePaint)

        // 5. Crisp QR Frame + Bitmap
        val qrFrameSize = width * 0.48f
        val qrPad = width * 0.032f
        val qrTop = height * 0.372f
        val qrFrameRect = RectF(
            centerX - qrFrameSize / 2f,
            qrTop,
            centerX + qrFrameSize / 2f,
            qrTop + qrFrameSize
        )
        val qrFrameBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_PAPER_BG }
        val qrFrameBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = width * 0.0045f
        }
        canvas.drawRoundRect(qrFrameRect, width * 0.04f, width * 0.04f, qrFrameBg)
        canvas.drawRoundRect(qrFrameRect, width * 0.04f, width * 0.04f, qrFrameBorder)

        val qrInnerRect = Rect(
            (qrFrameRect.left + qrPad).toInt(),
            (qrFrameRect.top + qrPad).toInt(),
            (qrFrameRect.right - qrPad).toInt(),
            (qrFrameRect.bottom - qrPad).toInt()
        )
        val qrPaint = Paint().apply {
            isFilterBitmap = false
            isAntiAlias = false
        }
        canvas.drawBitmap(qrBitmap, null, qrInnerRect, qrPaint)

        // 6. Scan Instruction Heading & Subtitle (well above dashed footer)
        val ctaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = jakartaExtraBold
            textSize = width * 0.045f
            color = COLOR_ARANG_900
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Pindai untuk Pesan", centerX, height * 0.762f, ctaPaint)

        val descPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = jakartaMed
            textSize = width * 0.028f
            color = COLOR_ARANG_700
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Arahkan kamera HP ke kode QR ini untuk melihat", centerX, height * 0.796f, descPaint)
        canvas.drawText("menu & pesan langsung dari meja tanpa antre.", centerX, height * 0.822f, descPaint)

        // 7. Dashed divider & clean footer
        val footerDividerY = height * 0.858f
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = width * 0.003f
            pathEffect = DashPathEffect(floatArrayOf(width * 0.015f, width * 0.012f), 0f)
        }
        canvas.drawLine(
            cardRect.left + width * 0.06f,
            footerDividerY,
            cardRect.right - width * 0.06f,
            footerDividerY,
            dashPaint
        )

        val urlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoMed
            textSize = width * 0.021f
            color = COLOR_KREMES
            textAlign = Paint.Align.CENTER
        }
        val shortUrl = qrUrl.removePrefix("https://").removePrefix("http://")
        canvas.drawText(shortUrl, centerX, height * 0.895f, urlPaint)

        val addressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = jakartaMed
            textSize = width * 0.021f
            color = COLOR_ARANG_500
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Ruko Puri Cempaka Blok R1 No. 10, Cipocok Jaya, Serang",
            centerX,
            height * 0.925f,
            addressPaint
        )
    }

    /** Launch Android's native PrintManager with a crisp ISO A5 vector PDF table-tent. */
    fun printTableQr(
        context: Context,
        tableLabel: String,
        qrUrl: String,
        qrBitmap: Bitmap
    ): Boolean {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: return false

        val safeName = tableLabel.replace(Regex("[^A-Za-z0-9_-]"), "-")
        val jobName = "QR-Aroma-$safeName"

        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val pdf = PdfDocument()
                try {
                    // ISO A5 portrait in PostScript points (148mm x 210mm)
                    val pageWidth = 420
                    val pageHeight = 595
                    val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
                    val page = pdf.startPage(pageInfo)
                    drawTableTent(
                        context = context,
                        canvas = page.canvas,
                        width = pageWidth.toFloat(),
                        height = pageHeight.toFloat(),
                        tableLabel = tableLabel,
                        qrUrl = qrUrl,
                        qrBitmap = qrBitmap
                    )
                    pdf.finishPage(page)

                    if (cancellationSignal?.isCanceled == true) {
                        callback.onWriteCancelled()
                        return
                    }

                    FileOutputStream(destination.fileDescriptor).use { out ->
                        pdf.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage ?: "Gagal menyiapkan dokumen cetak")
                } finally {
                    pdf.close()
                }
            }
        }

        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A5)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        printManager.print(jobName, adapter, attrs)
        return true
    }

    /** Render the branded table-tent card as a crisp high-res PNG and save to Pictures/Aroma POS. */
    suspend fun saveTableQrImage(
        context: Context,
        tableLabel: String,
        qrUrl: String,
        qrBitmap: Bitmap
    ): Uri? = withContext(Dispatchers.IO) {
        val width = 1200
        val height = 1700
        val rendered = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(rendered)
            drawTableTent(
                context = context,
                canvas = canvas,
                width = width.toFloat(),
                height = height.toFloat(),
                tableLabel = tableLabel,
                qrUrl = qrUrl,
                qrBitmap = qrBitmap
            )

            val safeName = tableLabel.replace(Regex("[^A-Za-z0-9_-]"), "-")
            val fileName = "QR-Aroma-$safeName-${System.currentTimeMillis() % 10000}.png"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Aroma POS")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext null
                resolver.openOutputStream(uri)?.use { out ->
                    rendered.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } else {
                @Suppress("DEPRECATION")
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "Aroma POS"
                )
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    rendered.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                Uri.fromFile(file)
            }
        } catch (_: Exception) {
            null
        } finally {
            rendered.recycle()
        }
    }

    /** Share the saved branded table-tent PNG (or fallback to link text) via Android Share Sheet. */
    fun shareTableQr(
        context: Context,
        tableLabel: String,
        qrUrl: String,
        imageUri: Uri?
    ) {
        val shareText = "QR Pemesanan $tableLabel — Aroma Ayam Goreng Lengkuas\n$qrUrl"
        val intent = if (imageUri != null && imageUri.scheme == "content") {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "QR $tableLabel — Aroma")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan QR $tableLabel"))
    }
}
