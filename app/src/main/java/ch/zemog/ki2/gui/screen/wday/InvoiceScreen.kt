package ch.zemog.ki2.gui.screen.wday

import androidx.compose.foundation.background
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.zemog.ki2.data.models.InvoiceFormData
import ch.zemog.ki2.di.Graph
import ch.zemog.ki2.gui.viewmodel.wdays.InvoiceViewModel
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysViewModelFactory
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import ch.zemog.ki2.R
import ch.zemog.ki2.data.models.InvoiceSummary
import ch.zemog.ki2.gui.widget.TopBar
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun InvoiceScreen(
    form: InvoiceFormData,
    onBackNavClicked: () -> Unit,
    onMenuClicked: () -> Unit
){
    // The screen fetches its own data from the form inputs (route arguments),
    // so it can rebuild itself after Android kills the app in the background
    val vm: InvoiceViewModel = viewModel(factory = WDaysViewModelFactory { InvoiceViewModel(Graph.wdayRepo) })
    LaunchedEffect(form) { vm.load(form) }

    val state = vm.uiState
    val invoice = state.invoice
    val monthLabel = remember(invoice) { invoiceMonthLabel(invoice) }
    val kidsNames = remember(invoice) { invoice.map { it.kidName }.distinct() }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopBar(
            title = stringResource(R.string.invoice_title),
            onBackNavClicked = onBackNavClicked,
            onMenuClicked = onMenuClicked
        ) },
        floatingActionButton = {
            // Share button, only when there is something to share
            if (invoice.isNotEmpty()) FloatingActionButton(
                modifier = Modifier.padding(bottom = 15.dp, end = 15.dp),
                backgroundColor = MaterialTheme.colorScheme.primary,
                onClick = {
                    coroutineScope.launch {
                        val bitmap = composableToBitmap(context) {
                            InvoiceData(
                                invoice = invoice,
                                kidsNames = kidsNames,
                                monthLabel = monthLabel,
                                isForBitmap = true
                            )
                        }

                        shareBitmap(
                            context = context,
                            bitmap = bitmap
                        )
                    }
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_share),
                    contentDescription = "Share",
                    tint = Color.White
                )
            }
        }
    ) { innerPadding ->
        when {
            state.loading -> InvoiceMessage(modifier = Modifier.padding(innerPadding)) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Text(text = stringResource(R.string.loading))
            }
            state.error != null -> InvoiceMessage(modifier = Modifier.padding(innerPadding)) {
                Text(text = stringResource(R.string.error_prefix, state.error))
            }
            invoice.isEmpty() -> InvoiceMessage(modifier = Modifier.padding(innerPadding)) {
                Text(text = stringResource(R.string.invoice_empty), textAlign = TextAlign.Center)
            }
            else -> InvoiceData(
                modifier = Modifier.padding(innerPadding),
                invoice = invoice,
                kidsNames = kidsNames,
                monthLabel = monthLabel
            )
        }
    }
}

// Centered content for the loading, error and empty states
@Composable
private fun InvoiceMessage(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        content()
    }
}

// "January 2026" when all lines are in the same month, empty otherwise
@OptIn(ExperimentalComposeUiApi::class)
private fun invoiceMonthLabel(invoice: List<InvoiceSummary>): String {
    val startDate = invoice.minByOrNull { it.date }?.date ?: return ""
    val endDate = invoice.maxByOrNull { it.date }?.date ?: return ""

    if (startDate.month != endDate.month || startDate.year != endDate.year) return ""

    return startDate.format(DateTimeFormatter.ofPattern("MMMM yyyy")).capitalize(Locale.current)
}

@Composable
fun InvoiceData(
    modifier: Modifier = Modifier,
    invoice: List<InvoiceSummary>,
    kidsNames: List<String>,
    monthLabel: String,
    isForBitmap: Boolean = false
){
    BoxWithConstraints(modifier = modifier) {
        val isNarrow = this.maxWidth < 400.dp

        val headLineStyle = if (isNarrow) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium
        val bodyStyle = if (isNarrow) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium
        val titleStyle = if (isNarrow) MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp) else MaterialTheme.typography.titleLarge

        Card(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header - Invoice text
                Text(
                    text = stringResource(R.string.invoice_title),
                    style = headLineStyle,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Date period
                Text(
                    text = monthLabel,
                    style = bodyStyle,
                    fontWeight = FontWeight.SemiBold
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
                        style = bodyStyle,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(R.string.invoice_hours),
                        style = bodyStyle,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFE0E0E0))
                Spacer(modifier = Modifier.height(8.dp))

                if (isForBitmap)
                    InvoiceDataDetailsComplete(
                        kidsNames = kidsNames,
                        invoice = invoice,
                        headLineStyle = headLineStyle,
                        bodyStyle = bodyStyle
                    )
                else
                    // If it's for GUI, use lazy column and add weight so that it takes the free space
                    Box(modifier = Modifier.weight(1f)){
                        InvoiceDataDetailsLazy(
                            kidsNames = kidsNames,
                            invoice = invoice,
                            headLineStyle = headLineStyle,
                            bodyStyle = bodyStyle
                        )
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
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Text(
                            text = "Total",
                            style = titleStyle,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.surface
                        )
                        Text(
                            text = "${invoice.first().totalHours}h - ${String.format("%.2f", invoice.first().totalAmount)} CHF",
                            style = titleStyle,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.surface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InvoiceDataDetailsComplete(
    kidsNames: List<String>,
    invoice: List<InvoiceSummary>,
    headLineStyle: TextStyle,
    bodyStyle: TextStyle
){
    kidsNames.forEach { kid ->
        Text(
            text = kid,
            style = headLineStyle,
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
                    text = entry.date.format(DateTimeFormatter.ofPattern("EEEE dd")).capitalize(locale = Locale.current),
                    style = bodyStyle,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = entry.label.replace("from", stringResource(R.string.invoice_from)).replace("to", stringResource(R.string.invoice_to)),
                    style = bodyStyle,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
fun InvoiceDataDetailsLazy(
    kidsNames: List<String>,
    invoice: List<InvoiceSummary>,
    headLineStyle: TextStyle,
    bodyStyle: TextStyle
){
    LazyColumn {
        items(kidsNames){ kid ->
            Text(
                text = kid,
                style = headLineStyle,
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
                        text = entry.date.format(DateTimeFormatter.ofPattern("EEEE dd")).capitalize(locale = Locale.current),
                        style = bodyStyle,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = entry.label.replace("from", stringResource(R.string.invoice_from)).replace("to", stringResource(R.string.invoice_to)),
                        style = bodyStyle,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

private fun shareBitmap(context: Context, bitmap: Bitmap){
    val cachePath = File(context.cacheDir, "images")
    cachePath.mkdirs()
    val file = File(cachePath, "invoice_${System.currentTimeMillis()}.png")

    FileOutputStream(file).use { outputStream ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
    }

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(Intent.createChooser(shareIntent, "Share invoice"))
}