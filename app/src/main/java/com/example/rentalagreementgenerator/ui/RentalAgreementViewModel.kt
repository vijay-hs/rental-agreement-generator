package com.example.rentalagreementgenerator.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintManager
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalagreementgenerator.model.*
import com.example.rentalagreementgenerator.pdf.RentalAgreementPdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

sealed interface PdfGenerationState {
    object Idle : PdfGenerationState
    object Generating : PdfGenerationState
    data class Success(val file: File, val bitmaps: List<Bitmap>) : PdfGenerationState
    data class Error(val message: String) : PdfGenerationState
}

class RentalAgreementViewModel : ViewModel() {

    private val _agreement = MutableStateFlow(RentalAgreement.defaultTemplate())
    val agreement: StateFlow<RentalAgreement> = _agreement.asStateFlow()

    private val _pdfState = MutableStateFlow<PdfGenerationState>(PdfGenerationState.Idle)
    val pdfState: StateFlow<PdfGenerationState> = _pdfState.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun updateLandlord(
        name: String? = null,
        address: String? = null,
        phone: String? = null,
        idRef: String? = null
    ) {
        _agreement.update { current ->
            current.copy(
                landlord = current.landlord.copy(
                    name = name ?: current.landlord.name,
                    address = address ?: current.landlord.address,
                    phone = phone ?: current.landlord.phone,
                    idRef = idRef ?: current.landlord.idRef
                )
            )
        }
    }

    fun updateTenant(
        name: String? = null,
        address: String? = null,
        phone: String? = null,
        idRef: String? = null
    ) {
        _agreement.update { current ->
            current.copy(
                tenant = current.tenant.copy(
                    name = name ?: current.tenant.name,
                    address = address ?: current.tenant.address,
                    phone = phone ?: current.tenant.phone,
                    idRef = idRef ?: current.tenant.idRef
                )
            )
        }
    }

    fun updateProperty(
        ownerPremisesAddress: String? = null,
        carpetAreaSqFt: String? = null,
        unitDescription: String? = null,
        floorLocation: String? = null
    ) {
        _agreement.update { current ->
            current.copy(
                property = current.property.copy(
                    ownerPremisesAddress = ownerPremisesAddress ?: current.property.ownerPremisesAddress,
                    carpetAreaSqFt = carpetAreaSqFt ?: current.property.carpetAreaSqFt,
                    unitDescription = unitDescription ?: current.property.unitDescription,
                    floorLocation = floorLocation ?: current.property.floorLocation
                )
            )
        }
    }

    fun updateAgreementDates(
        city: String? = null,
        execDate: String? = null,
        commenceDate: String? = null,
        termDate: String? = null,
        months: Int? = null
    ) {
        _agreement.update { current ->
            current.copy(
                executionCity = city ?: current.executionCity,
                executionDate = execDate ?: current.executionDate,
                commencementDate = commenceDate ?: current.commencementDate,
                terminationDate = termDate ?: current.terminationDate,
                durationMonths = months ?: current.durationMonths
            )
        }
    }

    fun updateFinancials(
        monthlyRent: Double? = null,
        monthlyRentWords: String? = null,
        dueDateDay: String? = null,
        dailyLateFee: Double? = null,
        dailyLateFeeWords: String? = null,
        waterSharePercent: Int? = null,
        waterShareWords: String? = null,
        renewalNoticeDays: Int? = null,
        renewalEscalation: Double? = null,
        lockInMonths: Int? = null,
        lockInPeriodText: String? = null,
        noticeMonths: Int? = null,
        noticeMonthsWords: String? = null,
        overstayAmount: Double? = null
    ) {
        _agreement.update { current ->
            val updatedRent = monthlyRent ?: current.financials.monthlyRent
            val updatedOverstay = overstayAmount ?: (updatedRent * 2)
            current.copy(
                financials = current.financials.copy(
                    monthlyRent = updatedRent,
                    monthlyRentWords = monthlyRentWords ?: current.financials.monthlyRentWords,
                    rentDueDateDay = dueDateDay ?: current.financials.rentDueDateDay,
                    dailyLateFee = dailyLateFee ?: current.financials.dailyLateFee,
                    dailyLateFeeWords = dailyLateFeeWords ?: current.financials.dailyLateFeeWords,
                    waterChargePercent = waterSharePercent ?: current.financials.waterChargePercent,
                    waterChargePercentWords = waterShareWords ?: current.financials.waterChargePercentWords,
                    renewalNoticeDays = renewalNoticeDays ?: current.financials.renewalNoticeDays,
                    renewalEscalationPercent = renewalEscalation ?: current.financials.renewalEscalationPercent,
                    lockInMonths = lockInMonths ?: current.financials.lockInMonths,
                    lockInPeriodText = lockInPeriodText ?: current.financials.lockInPeriodText,
                    noticePeriodMonths = noticeMonths ?: current.financials.noticePeriodMonths,
                    noticePeriodMonthsWords = noticeMonthsWords ?: current.financials.noticePeriodMonthsWords,
                    overstayMonthlyAmount = updatedOverstay
                )
            )
        }
    }

    fun updateBank(
        beneficiary: String? = null,
        bank: String? = null,
        account: String? = null,
        ifsc: String? = null,
        upi: String? = null
    ) {
        _agreement.update { current ->
            current.copy(
                bank = current.bank.copy(
                    beneficiaryName = beneficiary ?: current.bank.beneficiaryName,
                    bankName = bank ?: current.bank.bankName,
                    accountNumber = account ?: current.bank.accountNumber,
                    ifscCode = ifsc ?: current.bank.ifscCode,
                    upiId = upi ?: current.bank.upiId
                )
            )
        }
    }

    fun updateDeposit(
        total: Double? = null,
        totalWords: String? = null,
        advance: Double? = null,
        advanceWords: String? = null,
        advanceMode: String? = null,
        cash: Double? = null,
        cashWords: String? = null
    ) {
        _agreement.update { current ->
            current.copy(
                deposit = current.deposit.copy(
                    totalDepositAmount = total ?: current.deposit.totalDepositAmount,
                    totalDepositWords = totalWords ?: current.deposit.totalDepositWords,
                    bookingAdvanceAmount = advance ?: current.deposit.bookingAdvanceAmount,
                    bookingAdvanceWords = advanceWords ?: current.deposit.bookingAdvanceWords,
                    bookingAdvancePaymentMode = advanceMode ?: current.deposit.bookingAdvancePaymentMode,
                    cashDepositAmount = cash ?: current.deposit.cashDepositAmount,
                    cashDepositWords = cashWords ?: current.deposit.cashDepositWords
                )
            )
        }
    }

    fun updateWitnesses(
        w1Name: String? = null,
        w1Addr: String? = null,
        w1Phone: String? = null,
        w2Name: String? = null,
        w2Addr: String? = null,
        w2Phone: String? = null
    ) {
        _agreement.update { current ->
            current.copy(
                witnesses = current.witnesses.copy(
                    witness1Name = w1Name ?: current.witnesses.witness1Name,
                    witness1Address = w1Addr ?: current.witnesses.witness1Address,
                    witness1Phone = w1Phone ?: current.witnesses.witness1Phone,
                    witness2Name = w2Name ?: current.witnesses.witness2Name,
                    witness2Address = w2Addr ?: current.witnesses.witness2Address,
                    witness2Phone = w2Phone ?: current.witnesses.witness2Phone
                )
            )
        }
    }

    fun updateInventoryItem(index: Int, item: InventoryItem) {
        _agreement.update { current ->
            val list = current.inventoryList.toMutableList()
            if (index in list.indices) {
                list[index] = item
            }
            current.copy(inventoryList = list)
        }
    }

    fun addInventoryItem(item: InventoryItem) {
        _agreement.update { current ->
            current.copy(inventoryList = current.inventoryList + item)
        }
    }

    fun removeInventoryItem(index: Int) {
        _agreement.update { current ->
            val list = current.inventoryList.toMutableList()
            if (index in list.indices) {
                list.removeAt(index)
            }
            current.copy(inventoryList = list)
        }
    }

    fun fillSampleData() {
        _agreement.value = RentalAgreement.sampleAgreement()
    }

    fun resetToTemplateDefaults() {
        _agreement.value = RentalAgreement.defaultTemplate()
    }

    fun generatePdf(context: Context, onComplete: ((File) -> Unit)? = null) {
        viewModelScope.launch {
            _pdfState.value = PdfGenerationState.Generating
            try {
                val file = withContext(Dispatchers.IO) {
                    RentalAgreementPdfGenerator.generatePdf(context, _agreement.value)
                }
                val bitmaps = withContext(Dispatchers.IO) {
                    RentalAgreementPdfGenerator.renderPdfToBitmaps(file)
                }
                _pdfState.value = PdfGenerationState.Success(file, bitmaps)
                onComplete?.invoke(file)
            } catch (e: Exception) {
                _pdfState.value = PdfGenerationState.Error(e.localizedMessage ?: "Failed to generate PDF")
            }
        }
    }

    fun dismissPdfPreview() {
        _pdfState.value = PdfGenerationState.Idle
    }

    fun sharePdf(context: Context, file: File) {
        try {
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Rental Agreement - ${agreement.value.tenant.name}")
                putExtra(Intent.EXTRA_TEXT, "Attached is the 5-page Rental Agreement between ${agreement.value.landlord.name} and ${agreement.value.tenant.name}.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Rental Agreement PDF"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun printPdf(activity: Activity, file: File) {
        try {
            val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
            val jobName = "Rental_Agreement_${agreement.value.tenant.name}"

            val printAdapter = object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: android.os.CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: android.os.Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled()
                        return
                    }
                    val info = android.print.PrintDocumentInfo.Builder(file.name)
                        .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(5)
                        .build()
                    callback?.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out android.print.PageRange>?,
                    destination: android.os.ParcelFileDescriptor?,
                    cancellationSignal: android.os.CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    try {
                        FileInputStream(file).use { input ->
                            FileOutputStream(destination?.fileDescriptor).use { output ->
                                input.copyTo(output)
                            }
                        }
                        callback?.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.message)
                    }
                }
            }

            printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
