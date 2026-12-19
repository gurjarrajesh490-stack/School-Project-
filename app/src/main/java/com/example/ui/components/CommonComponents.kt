package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AppSettingsEntity
import com.example.data.BranchEntity
import com.example.data.DateUtils
import com.example.data.FeePaymentEntity
import com.example.data.StudentEntity
import com.example.data.UserSession
import com.example.ui.theme.PastelAmberAccent
import com.example.ui.theme.PastelAmberBg
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelMintBg
import com.example.ui.theme.PastelPeachAccent
import com.example.ui.theme.PastelPeachBg
import com.example.ui.theme.PastelRoseAccent
import com.example.ui.theme.PastelRoseBg
import com.example.ui.theme.PastelSkyAccent
import com.example.ui.theme.PastelSkyBg
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.WarmYellow

object ExternalActions {
    fun openWhatsApp(context: Context, phone: String, message: String): Boolean {
        return try {
            val digits = phone.filter { it.isDigit() }.let {
                if (it.length == 10) "91$it" else it
            }
            val encoded = Uri.encode(message)
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits?text=$encoded"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(context: Context, subject: String, text: String) {
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, "Share Receipt"))
        } catch (_: Exception) {
        }
    }

    fun printReceiptHtml(
        context: Context,
        settings: AppSettingsEntity,
        payment: FeePaymentEntity,
        branch: BranchEntity?,
        student: StudentEntity?
    ): Boolean {
        return try {
            val webView = WebView(context)
            val html = """
                <html><body style="font-family: sans-serif; padding: 24px; color: #0F172A;">
                <div style="border: 2px solid #1D4ED8; border-radius: 16px; padding: 20px;">
                    <h2 style="color: #1D4ED8; margin: 0;">${settings.brandName}</h2>
                    <p style="margin: 4px 0; color: #475569;">${branch?.name ?: "Main Branch"} — ${branch?.address ?: ""}</p>
                    <p style="margin: 4px 0; color: #475569;">Phone: ${branch?.phone ?: settings.phone}</p>
                    <hr style="border: none; border-top: 1px solid #CBD5E1; margin: 14px 0;" />
                    <h3 style="margin: 0 0 10px 0;">FEE PAYMENT RECEIPT</h3>
                    <table style="width: 100%; border-collapse: collapse; font-size: 14px;">
                        <tr><td style="padding: 6px 0;"><b>Receipt No:</b></td><td>${payment.receiptNo}</td></tr>
                        <tr><td style="padding: 6px 0;"><b>Date:</b></td><td>${DateUtils.formatDisplay(payment.paymentDate)}</td></tr>
                        <tr><td style="padding: 6px 0;"><b>Student:</b></td><td>${payment.studentName} (${student?.batch ?: ""})</td></tr>
                        <tr><td style="padding: 6px 0;"><b>Parent:</b></td><td>${student?.parentName ?: "-"}</td></tr>
                        <tr><td style="padding: 6px 0;"><b>Membership Plan:</b></td><td>${payment.planName}</td></tr>
                        <tr><td style="padding: 6px 0;"><b>Payment Mode:</b></td><td>${payment.paymentMode}</td></tr>
                        <tr><td style="padding: 6px 0;"><b>Remarks:</b></td><td>${payment.remarks}</td></tr>
                    </table>
                    <div style="margin-top: 16px; background: #DBEAFE; padding: 12px; border-radius: 10px;">
                        <b style="font-size: 18px; color: #1E3A8A;">Amount Paid: ${DateUtils.formatInr(payment.amount, settings.currencySymbol)}</b>
                        ${if (student != null) "<div style='margin-top: 4px;'>Remaining Balance: ${DateUtils.formatInr(student.dueAmount, settings.currencySymbol)}</div>" else ""}
                    </div>
                    <p style="margin-top: 20px; font-size: 12px; color: #64748B;">This is a computer-generated digital fee receipt from ${settings.brandName}.</p>
                </div>
                </body></html>
            """.trimIndent()
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    val adapter = view.createPrintDocumentAdapter("Receipt_${payment.receiptNo}")
                    printManager?.print(
                        "Fee_Receipt_${payment.receiptNo}",
                        adapter,
                        PrintAttributes.Builder().build()
                    )
                }
            }
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openUpiApp(
        context: Context,
        upiId: String,
        payeeName: String,
        amount: Int,
        note: String
    ): Boolean {
        return try {
            val safeAmount = amount.coerceAtLeast(1)
            val uri = Uri.parse(
                "upi://pay?pa=${Uri.encode(upiId.trim())}" +
                    "&pn=${Uri.encode(payeeName.trim())}" +
                    "&am=$safeAmount" +
                    "&cu=INR" +
                    "&tn=${Uri.encode(note.trim())}"
            )
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun printHtmlReport(context: Context, jobName: String, html: String): Boolean {
        return try {
            val webView = WebView(context)
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    val adapter = view.createPrintDocumentAdapter(jobName)
                    printManager?.print(jobName, adapter, PrintAttributes.Builder().build())
                }
            }
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            true
        } catch (_: Exception) {
            false
        }
    }
}

@Composable
fun AdminTopHeader(
    settings: AppSettingsEntity,
    session: UserSession,
    branches: List<BranchEntity>,
    selectedBranchId: Int?,
    onSelectBranch: (Int?) -> Unit,
    onLogout: () -> Unit,
    moduleTitle: String? = null,
    onBack: (() -> Unit)? = null
) {
    var branchMenuOpen by remember { mutableStateOf(false) }
    val isOwner = session is UserSession.FranchiseOwner
    val effectiveBranchId = when (session) {
        is UserSession.Principal -> session.branchId
        is UserSession.FranchiseOwner -> selectedBranchId
        else -> null
    }
    val currentBranchLabel = if (effectiveBranchId == null) {
        "Franchise Master Overview (${branches.size} Schools)"
    } else {
        branches.find { it.id == effectiveBranchId }?.name ?: "Franchise School"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(RoyalBlue, RoyalBlueDark)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("module_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = moduleTitle ?: settings.brandName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = WarmYellow,
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    text = if (isOwner) "FRANCHISE OWNER" else "SCHOOL PRINCIPAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlueDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            if (moduleTitle != null) {
                                Text(
                                    text = currentBranchLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onLogout,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .testTag("logout_switch_role_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.cd_logout),
                        tint = Color.White
                    )
                }
            }

            // Branch switcher bar
            Box {
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = isOwner) { branchMenuOpen = true }
                        .testTag("branch_switcher_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isOwner) Icons.Default.Apartment else Icons.Default.Lock,
                                contentDescription = stringResource(R.string.cd_branch_switcher),
                                tint = WarmYellow,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = currentBranchLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isOwner) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = Color.White
                            )
                        } else {
                            Text(
                                text = "My School",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmYellow
                            )
                        }
                    }
                }

                DropdownMenu(
                    expanded = branchMenuOpen,
                    onDismissRequest = { branchMenuOpen = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Franchise Master Overview (${branches.size} Schools)",
                                fontWeight = if (selectedBranchId == null) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onSelectBranch(null)
                            branchMenuOpen = false
                        }
                    )
                    branches.forEach { branch ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = branch.name,
                                        fontWeight = if (selectedBranchId == branch.id) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Text(
                                        text = branch.cityArea,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                onSelectBranch(branch.id)
                                branchMenuOpen = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PastelKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    bgColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .border(1.dp, accentColor.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF334155),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusPill(status: String, modifier: Modifier = Modifier) {
    val normalized = status.uppercase()
    val (label, bg, fg) = when (normalized) {
        "ACTIVE", "PRESENT", "CONVERTED", "RESOLVED", "PAID", "APPROVED", "FULL", "SLEPT_WELL", "HAPPY" -> Triple(
            normalized.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
            PastelMintBg,
            PastelMintAccent
        )
        "EXPIRING_SOON", "HALF_DAY", "LEAVE", "VISITED", "PENDING", "HALF", "SHORT_NAP", "SLEEPY", "PLAYFUL" -> Triple(
            normalized.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
            PastelAmberBg,
            PastelAmberAccent
        )
        "DUE", "ABSENT", "ON_LEAVE", "REJECTED", "SKIPPED", "CRANKY", "SUSPENDED" -> Triple(
            normalized.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
            PastelRoseBg,
            PastelRoseAccent
        )
        "NEW", "AWAKE" -> Triple(
            if (normalized == "NEW") "New Lead" else "Awake",
            PastelSkyBg,
            PastelSkyAccent
        )
        else -> Triple(status.replace("_", " "), PastelPeachBg, PastelPeachAccent)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(99.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun UpiQrCard(
    upiId: String,
    payeeName: String,
    amount: Int,
    currencySymbol: String,
    onCopyUpi: () -> Unit,
    onOpenUpiApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cleanUpi = upiId.ifBlank { "littlebloom@upi" }
    val matrixSize = 15
    val pattern = remember(cleanUpi, amount) {
        val seed = (cleanUpi + amount.toString()).hashCode()
        List(matrixSize) { r ->
            List(matrixSize) { c ->
                val inTopLeft = r < 4 && c < 4
                val inTopRight = r < 4 && c >= matrixSize - 4
                val inBottomLeft = r >= matrixSize - 4 && c < 4
                when {
                    inTopLeft -> r == 0 || r == 3 || c == 0 || c == 3 || (r in 1..2 && c in 1..2 && (r == c || r != c))
                    inTopRight -> r == 0 || r == 3 || c == matrixSize - 4 || c == matrixSize - 1
                    inBottomLeft -> r == matrixSize - 4 || r == matrixSize - 1 || c == 0 || c == 3
                    else -> {
                        val h = ((r * 31 + c * 17 + seed) xor (seed ushr ((r + c) % 16)))
                        (h and 1) == 0
                    }
                }
            }
        }
    }

    Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, RoyalBlue.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.QrCode2, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                Text(
                    text = "Pay School via UPI",
                    style = MaterialTheme.typography.titleSmall,
                    color = RoyalBlueDark
                )
            }

            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .size(144.dp)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                    .padding(10.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cellW = size.width / matrixSize
                    val cellH = size.height / matrixSize
                    for (r in 0 until matrixSize) {
                        for (c in 0 until matrixSize) {
                            if (pattern[r][c]) {
                                drawRect(
                                    color = Color(0xFF0F172A),
                                    topLeft = Offset(c * cellW, r * cellH),
                                    size = Size(cellW * 0.92f, cellH * 0.92f)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Preview QR • Use button below for real UPI app payment",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = PastelSkyBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = payeeName,
                            style = MaterialTheme.typography.labelSmall,
                            color = PastelSkyAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = cleanUpi,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF0F172A)
                        )
                    }
                    TextButton(
                        onClick = onCopyUpi,
                        modifier = Modifier.testTag("copy_upi_id_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy")
                    }
                }
            }

            Button(
                onClick = onOpenUpiApp,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_upi_app_button")
            ) {
                Text(
                    text = if (amount > 0) "Open UPI App • Pay ${DateUtils.formatInr(amount, currencySymbol)}"
                    else "Open UPI App"
                )
            }
        }
    }
}

@Composable
fun ContactFooter(settings: AppSettingsEntity, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Phone,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = settings.phone,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun FeeReceiptDialog(
    settings: AppSettingsEntity,
    payment: FeePaymentEntity,
    branch: BranchEntity?,
    student: StudentEntity?,
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Branded Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(RoyalBlue, RoyalBlueDark)))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = settings.brandName,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(color = WarmYellow, shape = RoundedCornerShape(99.dp)) {
                                Text(
                                    text = "PAID",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlueDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = branch?.name ?: "Play School Branch",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmYellow
                        )
                        val branchAddress = branch?.address
                        if (!branchAddress.isNullOrBlank()) {
                            Text(
                                text = branchAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = PastelMintAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Digital Fee Receipt",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = payment.receiptNo,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                ReceiptRow("Payment Date", DateUtils.formatDisplay(payment.paymentDate))
                ReceiptRow("Student Name", payment.studentName)
                if (student != null) {
                    ReceiptRow("Batch & Parent", "${student.batch} • ${student.parentName}")
                }
                ReceiptRow("Membership Plan", payment.planName)
                ReceiptRow("Payment Mode", payment.paymentMode)
                if (payment.remarks.isNotBlank()) {
                    ReceiptRow("Remarks", payment.remarks)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = PastelMintBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Amount Received",
                                style = MaterialTheme.typography.labelMedium,
                                color = PastelMintAccent
                            )
                            if (student != null) {
                                Text(
                                    text = "Balance Due: ${DateUtils.formatInr(student.dueAmount, settings.currencySymbol)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF334155)
                                )
                            }
                        }
                        Text(
                            text = DateUtils.formatInr(payment.amount, settings.currencySymbol),
                            style = MaterialTheme.typography.headlineMedium,
                            color = PastelMintAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val shareBody = buildString {
                                appendLine("🧾 ${settings.brandName} — Fee Receipt")
                                appendLine("Branch: ${branch?.name ?: ""}")
                                appendLine("Receipt No: ${payment.receiptNo}")
                                appendLine("Date: ${DateUtils.formatDisplay(payment.paymentDate)}")
                                appendLine("Student: ${payment.studentName}")
                                appendLine("Plan: ${payment.planName}")
                                appendLine("Amount Paid: ${DateUtils.formatInr(payment.amount, settings.currencySymbol)} (${payment.paymentMode})")
                                if (student != null) {
                                    appendLine("Balance Due: ${DateUtils.formatInr(student.dueAmount, settings.currencySymbol)}")
                                }
                                appendLine("Contact: ${settings.phone}")
                            }
                            ExternalActions.shareText(context, "Fee Receipt ${payment.receiptNo}", shareBody)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_receipt_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }

                    Button(
                        onClick = {
                            val ok = ExternalActions.printReceiptHtml(context, settings, payment, branch, student)
                            onFeedback(if (ok) "Opening Android Print dialog…" else "Print service unavailable on this device")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("print_receipt_button")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Print")
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("close_receipt_button")
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
