package com.example.vaanimarg.ui.components

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.vaanimarg.ui.VaaniMargViewModel

object PrintPdfHelper {

    fun printCurrentRoute(context: Context, viewModel: VaaniMargViewModel) {
        val route = viewModel.selectedRouteOption.value
        val origin = viewModel.originQuery.value.ifBlank { "Origin" }
        val destination = viewModel.destinationQuery.value.ifBlank { "Destination" }

        val htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: sans-serif; padding: 20px; color: #111827; }
                    h1 { color: #18181B; font-size: 24px; margin-bottom: 4px; }
                    h2 { color: #52525B; font-size: 16px; margin-top: 0; }
                    .badge { background: #18181B; color: #FFFFFF; padding: 4px 8px; border-radius: 4px; display: inline-block; font-size: 12px; }
                    .step { border-left: 3px solid #18181B; padding-left: 12px; margin: 12px 0; }
                    .fare { font-size: 18px; font-weight: bold; margin-top: 16px; }
                </style>
            </head>
            <body>
                <h1>VaaniMarg Route Summary</h1>
                <h2>$origin &rarr; $destination</h2>
                ${if (route != null) """
                    <div class="badge">${route.title}</div>
                    <p><strong>Distance:</strong> ${route.distanceKm} km | <strong>Duration:</strong> ${route.totalDurationMinutes} mins</p>
                    <p><strong>Evening Cutoff:</strong> ${route.cutoffTime ?: "Normal Service"}</p>
                    <div class="fare">Total Fare: &#8377;${route.totalFare}</div>
                    <hr/>
                    <h3>Step-by-Step Instructions</h3>
                    ${route.segments.joinToString("") { seg ->
                        """<div class="step">
                            <strong>${seg.title}</strong> (${seg.mode})<br/>
                            Distance: ${seg.distanceKm} km, Duration: ${seg.durationMinutes} mins, Fare: &#8377;${seg.fare}
                        </div>"""
                    }}
                """ else "<p>No active route selected.</p>"}
            </body>
            </html>
        """.trimIndent()

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                val printAdapter = webView.createPrintDocumentAdapter("VaaniMarg_Route_Summary")
                val jobName = "VaaniMarg_Route_${System.currentTimeMillis()}"
                printManager?.print(jobName, printAdapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    }
}
