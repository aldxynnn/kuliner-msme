package com.kuliner.msme.admin.ui.screens

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kuliner.msme.admin.data.model.ReceiptInfo
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import java.io.File
import java.io.FileOutputStream

@Composable
fun ReceiptDialog(
    receipt: ReceiptInfo?,
    onDismiss: () -> Unit
) {
    if (receipt == null) return

    val context = LocalContext.current

    val storeName = "Aroma — Ayam Goreng Lengkuas"
    val storeAddress =
        "Ruko Puri Cempaka Blok R1 No. 10, Panancangan, Kec. Cipocok Jaya, Kota Serang, Banten 42124"
    val storePhone = "0821-1215-2744"

    val formattedType = if (receipt.orderType == "DINE_IN") {
        "Makan di sini (${formatTableDisplay(receipt.tableName)})"
    } else {
        "Bawa pulang"
    }

    fun handlePrint() {
        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            if (printManager == null) {
                Toast.makeText(
                    context,
                    "Layanan cetak tidak tersedia pada perangkat ini",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val htmlContent = StringBuilder().apply {
                append("<html><body style='font-family: monospace; padding: 20px; font-size: 14px;'>")
                append("<h2 style='text-align: center; margin-bottom: 2px;'>$storeName</h2>")
                append("<p style='text-align: center; font-size: 11px; margin-top: 0;'>$storeAddress<br>Telp: $storePhone</p>")
                append("<hr>")
                append("<p><b>No. Tiket:</b> ${receipt.orderNumber}<br>")
                append("<b>Tanggal:</b> ${receipt.dateTime.take(19).replace("T", " ")}<br>")
                append("<b>Atas nama:</b> ${receipt.customerName ?: "Pelanggan"}<br>")
                append("<b>Cara makan:</b> $formattedType<br>")
                append("<b>Pembayaran:</b> ${receipt.paymentMethod} (${receipt.paymentStatus})</p>")
                append("<hr>")
                append("<table style='width: 100%; border-collapse: collapse;'>")
                receipt.items.forEach { item ->
                    append("<tr><td style='padding: 4px 0;'>${item.quantity}x ${item.productName}</td><td style='text-align: right; padding: 4px 0;'>${formatRupiah(item.subtotal)}</td></tr>")
                    if (!item.notes.isNullOrBlank()) {
                        append("<tr><td colspan='2' style='font-size: 11px; color: #555; padding-bottom: 4px;'>Catatan: ${item.notes}</td></tr>")
                    }
                }
                append("</table>")
                append("<hr>")
                append("<h3 style='text-align: right;'>Total: ${formatRupiah(receipt.total)}</h3>")
                append("<p style='text-align: center; font-size: 11px; margin-top: 20px;'>Terima kasih telah menikmati sajian Aroma!</p>")
                append("</body></html>")
            }.toString()

            WebView(context).apply {
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) {
                        val printAdapter = view.createPrintDocumentAdapter("Struk-${receipt.orderNumber}")
                        printManager.print(
                            "Struk-${receipt.orderNumber}",
                            printAdapter,
                            PrintAttributes.Builder().build()
                        )
                    }
                }
                loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal mencetak: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun handleSavePdf() {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(400, 700, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas
            val paint = Paint()

            paint.textSize = 14f
            paint.isFakeBoldText = true
            canvas.drawText(storeName, 20f, 30f, paint)

            paint.textSize = 10f
            paint.isFakeBoldText = false
            paint.color = android.graphics.Color.DKGRAY
            canvas.drawText("Alamat: $storeAddress", 20f, 50f, paint)
            canvas.drawText("Telp: $storePhone", 20f, 65f, paint)

            paint.color = android.graphics.Color.BLACK
            canvas.drawLine(20f, 75f, 380f, 75f, paint)

            var y = 95f
            paint.textSize = 11f
            canvas.drawText("No. Tiket: ${receipt.orderNumber}", 20f, y, paint); y += 18f
            canvas.drawText("Tanggal: ${receipt.dateTime.take(19).replace("T", " ")}", 20f, y, paint); y += 18f
            canvas.drawText("Atas nama: ${receipt.customerName ?: "Pelanggan"}", 20f, y, paint); y += 18f
            canvas.drawText("Cara makan: $formattedType", 20f, y, paint); y += 18f
            canvas.drawText("Pembayaran: ${receipt.paymentMethod} (${receipt.paymentStatus})", 20f, y, paint); y += 10f

            canvas.drawLine(20f, y, 380f, y, paint); y += 20f

            paint.isFakeBoldText = true
            canvas.drawText("Rincian Item:", 20f, y, paint); y += 18f
            paint.isFakeBoldText = false

            receipt.items.forEach { item ->
                canvas.drawText("${item.quantity}x ${item.productName}", 20f, y, paint)
                canvas.drawText(formatRupiah(item.subtotal), 280f, y, paint)
                y += 18f
                if (!item.notes.isNullOrBlank()) {
                    paint.color = android.graphics.Color.GRAY
                    canvas.drawText("  Catatan: ${item.notes}", 20f, y, paint)
                    paint.color = android.graphics.Color.BLACK
                    y += 16f
                }
            }

            canvas.drawLine(20f, y, 380f, y, paint); y += 25f

            paint.textSize = 14f
            paint.isFakeBoldText = true
            paint.color = android.graphics.Color.rgb(194, 54, 31)
            canvas.drawText("TOTAL: ${formatRupiah(receipt.total)}", 20f, y, paint)

            pdfDocument.finishPage(page)

            val fileName = "Struk-AROMA-${receipt.orderNumber}.pdf"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Aroma POS")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("Gagal membuat file di Downloads")
                resolver.openOutputStream(uri)?.use { out ->
                    pdfDocument.writeTo(out)
                } ?: throw IllegalStateException("Gagal menulis file PDF")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                pdfDocument.close()
                Toast.makeText(context, "PDF disimpan di Downloads/Aroma POS/$fileName", Toast.LENGTH_LONG).show()
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val file = File(downloadsDir, fileName)
                FileOutputStream(file).use { out ->
                    pdfDocument.writeTo(out)
                }
                pdfDocument.close()
                Toast.makeText(context, "PDF disimpan di Downloads/$fileName", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal menyimpan PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AromaShapes.Panel,
            color = PlateWhite,
            border = BorderStroke(1.dp, Nasi200)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Bright Paper Header Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "STRUK THERMAL",
                        style = AromaType.overline,
                        color = Sambal600
                    )
                    Surface(
                        onClick = onDismiss,
                        modifier = Modifier.size(34.dp),
                        shape = CircleShape,
                        color = Nasi50,
                        border = BorderStroke(1.dp, Nasi200)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = Arang900,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = Nasi200, thickness = 1.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AromaBrandMark(variant = BrandVariant.LIGHT, size = 44.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Aroma",
                        style = AromaBrandSerifStyle,
                        fontSize = 24.sp,
                        color = Arang900
                    )
                    Text(
                        text = "AYAM GORENG LENGKUAS",
                        style = AromaType.overline,
                        color = Arang500
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = storeAddress,
                        fontSize = 11.sp,
                        color = Arang500,
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp
                    )
                    Text(
                        text = "Telp: $storePhone",
                        fontFamily = IbmPlexMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Arang700,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(14.dp))
                    AromaDashedDivider()
                    Spacer(Modifier.height(14.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ReceiptMetaRow("No. Tiket", receipt.orderNumber, boldValue = true, monoValue = true)
                        ReceiptMetaRow("Tanggal", receipt.dateTime.take(19).replace("T", " "), monoValue = true)
                        ReceiptMetaRow("Atas nama", receipt.customerName ?: "Pelanggan")
                        ReceiptMetaRow("Cara makan", formattedType)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Pembayaran", fontSize = 11.sp, color = Arang500)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (receipt.paymentMethod == "CASH") "Tunai" else receipt.paymentMethod,
                                    fontFamily = IbmPlexMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Arang900
                                )
                                AromaStatusBadge(visual = paymentStatusVisual(receipt.paymentStatus))
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    AromaDashedDivider()
                    Spacer(Modifier.height(14.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        receipt.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.quantity}× ${item.productName}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Arang900
                                    )
                                    if (!item.notes.isNullOrBlank()) {
                                        Text(
                                            text = "Catatan: ${item.notes}",
                                            fontSize = 10.sp,
                                            color = Arang500
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = formatRupiah(item.subtotal),
                                    fontFamily = IbmPlexMonoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Arang900
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AromaShapes.Ticket,
                        color = Nasi50,
                        border = BorderStroke(1.dp, Nasi200)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TOTAL BAYAR",
                                style = AromaType.overline,
                                color = Arang500
                            )
                            Text(
                                text = formatRupiah(receipt.total),
                                fontFamily = IbmPlexMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Arang900
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { handlePrint() },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = AromaShapes.Pill,
                            border = BorderStroke(1.dp, Nasi300),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PlateWhite,
                                contentColor = Arang900
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = "Cetak", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Cetak", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                        }

                        Button(
                            onClick = { handleSavePdf() },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = AromaShapes.Pill,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Sambal600,
                                contentColor = PlateWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Simpan PDF", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Simpan PDF", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptMetaRow(
    label: String,
    value: String,
    boldValue: Boolean = false,
    monoValue: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 11.sp, color = Arang500)
        Text(
            text = value,
            fontFamily = if (monoValue) IbmPlexMonoFontFamily else PlusJakartaFontFamily,
            fontSize = 11.sp,
            fontWeight = if (boldValue) FontWeight.Bold else FontWeight.Medium,
            color = Arang900
        )
    }
}
