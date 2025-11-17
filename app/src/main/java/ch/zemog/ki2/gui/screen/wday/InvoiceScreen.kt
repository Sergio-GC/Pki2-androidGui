package ch.zemog.ki2.gui.screen.wday

import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.content.Context
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.intl.Locale
import ch.zemog.ki2.R
import ch.zemog.ki2.data.models.InvoiceSummary
import ch.zemog.ki2.gui.widget.TopBar
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun InvoiceScreen(
    invoice: List<InvoiceSummary>,
    onBackNavClicked: () -> Unit,
    onMenuClicked: () -> Unit
){
    val kidsNames = invoice.map { it.kidName }.distinct()
    val context = LocalContext.current

    Scaffold(
        topBar = { TopBar(
            title = stringResource(R.string.invoice_title),
            onBackNavClicked = onBackNavClicked,
            onMenuClicked = onMenuClicked
        ) },
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.padding(bottom = 15.dp, end = 15.dp),
                backgroundColor = MaterialTheme.colorScheme.primary,
                onClick = {
                    printInvoice(
                        context = context,
                        invoice = invoice,
                        invoiceTitle = context.getString(R.string.invoice_title),
                        dateLabel = context.getString(R.string.invoice_date),
                        hoursLabel = context.getString(R.string.invoice_hours),
                        totalLabel = "Total",
                        fromLabel = context.getString(R.string.invoice_from),
                        toLabel = context.getString(R.string.invoice_to)
                    )
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_printer),
                    contentDescription = "Print",
                    tint = Color.White
                )
            }
        }
    ) { innerPadding ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 32.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                // Header
                Text(
                    text = stringResource(R.string.invoice_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Date periods
                Text(
                    text = "${stringResource(R.string.invoice_date)}: ${LocalDate.now().format(
                        DateTimeFormatter.ofPattern("dd.MM.yyyy"))}",
                    style = MaterialTheme.typography.bodyMedium
                )
                // TODO: modify api to send the period
                // TODO: make a summary

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // Details header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.invoice_date),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(R.string.invoice_hours),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFE0E0E0))
                Spacer(modifier = Modifier.height(8.dp))

                // Details grouped by kid
                kidsNames.forEach { kid ->
                    Text(
                        text = kid,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    invoice.filter { entry -> entry.kidName == kid }.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = entry.date.format(DateTimeFormatter.ofPattern("EEEE dd MMMM")).capitalize(locale = Locale.current),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = entry.label.replace("from", stringResource(R.string.invoice_from)).replace("to", stringResource(R.string.invoice_to)),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFE0E0E0), thickness = 2.dp)
                Spacer(modifier = Modifier.height(16.dp))

                // Total
                if (invoice.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.onSurface)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text(
                            text = "Total",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.surface
                        )
                        Text(
                            text = "${invoice.first().totalHours}h - ${String.format("%.2f", invoice.first().totalAmount)} CHF",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.surface
                        )
                    }
                }
            }
        }
    }
}

private fun printInvoice(
    context: Context,
    invoice: List<InvoiceSummary>,
    invoiceTitle: String,
    dateLabel: String,
    hoursLabel: String,
    totalLabel: String,
    fromLabel: String,
    toLabel: String
) {
    // Create HTML content for printing (white background, black text)
    val htmlContent = generateInvoiceHtml(
        invoice = invoice,
        invoiceTitle = invoiceTitle,
        dateLabel = dateLabel,
        hoursLabel = hoursLabel,
        totalLabel = totalLabel,
        fromLabel = fromLabel,
        toLabel = toLabel
    )

    // Create a WebView for printing
    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            // Print the page
            createWebPrintJob(context, webView)
        }
    }

    // Load the HTML content
    webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
}

private fun createWebPrintJob(context: Context, webView: WebView) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager

    val jobName = "Invoice_${LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))}"

    val printAdapter = webView.createPrintDocumentAdapter(jobName)

    // Create print job and show print dialog
    printManager.print(
        jobName,
        printAdapter,
        PrintAttributes.Builder().build()
    )
}

private fun generateInvoiceHtml(
    invoice: List<InvoiceSummary>,
    invoiceTitle: String,
    dateLabel: String,
    hoursLabel: String,
    totalLabel: String,
    fromLabel: String,
    toLabel: String
): String {
    val kidsNames = invoice.map { it.kidName }.distinct()

    val invoiceItems = StringBuilder()

    // Group by kid name
    kidsNames.forEach { kidName ->
        invoiceItems.append("<tr><td colspan='3' style='padding-top: 16px; font-weight: bold;'>$kidName</td></tr>")

        invoice.filter { it.kidName == kidName }.forEach { entry ->
            // Replace "from" and "to" with translated labels
            val translatedLabel = entry.label
                .replace("from", fromLabel, ignoreCase = true)
                .replace("to", toLabel, ignoreCase = true)

            invoiceItems.append("""
                <tr>
                    <td style='padding: 4px 8px;'>${entry.date.format(DateTimeFormatter.ofPattern("EEEE dd MMMM"))}</td>
                    <td style='padding: 4px 8px; text-align: right;'>$translatedLabel</td>
                </tr>
            """.trimIndent())
        }
    }

    val totalHours = if (invoice.isNotEmpty()) invoice.first().totalHours else 0f
    val totalAmount = if (invoice.isNotEmpty()) invoice.first().totalAmount else 0f

    return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="UTF-8">
            <style>
                body {
                    font-family: Arial, sans-serif;
                    background-color: white;
                    color: black;
                    padding: 20px;
                }
                h1 {
                    font-size: 24px;
                    margin-bottom: 8px;
                }
                table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-top: 16px;
                }
                th {
                    text-align: left;
                    padding: 8px;
                    border-bottom: 2px solid black;
                }
                td {
                    padding: 4px 8px;
                }
                .total-row {
                    background-color: #f0f0f0;
                    font-weight: bold;
                    margin-top: 16px;
                    padding: 12px;
                    border-top: 2px solid black;
                }
                .divider {
                    border-top: 1px solid #ccc;
                    margin: 16px 0;
                }
            </style>
        </head>
        <body>
            <h1>$invoiceTitle</h1>
            <p>$dateLabel: ${LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}</p>

            <div class="divider"></div>

            <table>
                <thead>
                    <tr>
                        <th>$dateLabel</th>
                        <th style='text-align: right;'>$hoursLabel</th>
                        <th style='text-align: right;'></th>
                    </tr>
                </thead>
                <tbody>
                    $invoiceItems
                </tbody>
            </table>

            <div class="divider"></div>

            <div class="total-row">
                <table style='margin: 0;'>
                    <tr>
                        <td style='width: 50%; font-size: 18px;'>$totalLabel</td>
                        <td style='width: 25%; text-align: right; font-size: 18px;'>${totalHours}h</td>
                        <td style='width: 25%; text-align: right; font-size: 18px;'>${String.format("%.2f", totalAmount)} CHF</td>
                    </tr>
                </table>
            </div>
        </body>
        </html>
    """.trimIndent()
}