package com.example.rentalagreementgenerator.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.StyleSpan
import com.example.rentalagreementgenerator.model.RentalAgreement
import java.io.File
import java.io.FileOutputStream

object RentalAgreementPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_LEFT = 48f
    private const val MARGIN_RIGHT = 547f
    private const val CONTENT_WIDTH = MARGIN_RIGHT - MARGIN_LEFT // 499f
    private const val MARGIN_TOP = 50f

    fun generatePdf(context: Context, agreement: RentalAgreement): File {
        val pdfDocument = PdfDocument()

        // Page 1
        renderPage1(pdfDocument, agreement)

        // Page 2
        renderPage2(pdfDocument, agreement)

        // Page 3
        renderPage3(pdfDocument, agreement)

        // Page 4
        renderPage4(pdfDocument, agreement)

        // Page 5
        renderPage5(pdfDocument, agreement)

        val outputDir = File(context.cacheDir, "generated_agreements")
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }
        val safeLandlord = agreement.landlord.name.replace("\\s+".toRegex(), "_").ifEmpty { "Landlord" }
        val safeTenant = agreement.tenant.name.replace("\\s+".toRegex(), "_").ifEmpty { "Tenant" }
        val file = File(outputDir, "Rental_Agreement_${safeLandlord}_${safeTenant}.pdf")

        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        return file
    }

    private fun renderPage1(pdfDocument: PdfDocument, agreement: RentalAgreement) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        var y = 638f // Page 1 starts title in lower half as per template

        // Title: RENTAL AGREEMENT
        val titlePaint = TextPaint().apply {
            color = Color.parseColor("#1B2A4A")
            textSize = 15f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("RENTAL AGREEMENT", PAGE_WIDTH / 2f, y, titlePaint)
        y += 24f

        // Preamble Text with bold "Agreement" and bold execution date
        val preamble = "THIS RENTAL AGREEMENT (the \"**Agreement**\") is made and executed at ${agreement.executionCity} on this **${agreement.executionDate}**, by and between"
        y = drawRichParagraph(
            canvas, preamble, MARGIN_LEFT, y, CONTENT_WIDTH,
            textSize = 9.5f, typeface = Typeface.SERIF, align = Layout.Alignment.ALIGN_CENTER
        )
        y += 18f

        // Landlord Name in bold
        val lName = agreement.landlord.name.ifEmpty { "XXXX" }
        val lPaint = TextPaint().apply {
            color = Color.BLACK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText(lName, MARGIN_LEFT, y, lPaint)
        y += 15f

        // Landlord Address & boilerplate with bold "Landlord" and "FIRST PART;"
        val lAddress = agreement.landlord.address.ifEmpty { "XXXX" }
        val lPhone = if (agreement.landlord.phone.isNotBlank() && agreement.landlord.phone != "XXXX") " (Phone: ${agreement.landlord.phone})" else ""
        val landlordBlock = "$lAddress$lPhone (hereinafter referred to as the \"**Landlord**\", which expression shall, unless repugnant to the context or meaning thereof, include his legal heirs, executors, administrators, legal representatives, and permitted assigns) of the **FIRST PART;**"

        drawRichParagraph(
            canvas, landlordBlock, MARGIN_LEFT, y, CONTENT_WIDTH,
            textSize = 9.5f, typeface = Typeface.SERIF, align = Layout.Alignment.ALIGN_NORMAL
        )

        drawPageNumber(canvas, 1)
        pdfDocument.finishPage(page)
    }

    private fun renderPage2(pdfDocument: PdfDocument, agreement: RentalAgreement) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 2).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        var y = MARGIN_TOP

        // AND Header
        val andPaint = TextPaint().apply {
            color = Color.BLACK
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("AND", PAGE_WIDTH / 2f, y, andPaint)
        y += 24f

        // Tenant Name in bold
        val tName = agreement.tenant.name.ifEmpty { "XXXX" }
        val tPaint = TextPaint().apply {
            color = Color.BLACK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText(tName, MARGIN_LEFT, y, tPaint)
        y += 14f

        // Tenant Address & Phone
        val tAddress = agreement.tenant.address.ifEmpty { "XXXX" }
        val tPhone = if (agreement.tenant.phone.isNotBlank() && agreement.tenant.phone != "XXXX") "Phone: ${agreement.tenant.phone}" else "XXXX"
        val tIdRef = if (agreement.tenant.idRef.isNotBlank() && agreement.tenant.idRef != "XXXX") "ID Ref: ${agreement.tenant.idRef}" else "XXXX"

        y = drawRichParagraph(canvas, tAddress, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y = drawRichParagraph(canvas, "$tPhone, $tIdRef", MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)

        val tenantBoilerplate = "(hereinafter referred to as the \"**Tenant**\", which expression shall, unless repugnant to the context or meaning thereof, include his legal heirs, executors, administrators, legal representatives, and permitted assigns) of the **SECOND PART.**"
        y = drawRichParagraph(canvas, tenantBoilerplate, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 10f

        // WHEREAS:
        y = drawBoldHeader(canvas, "WHEREAS:", MARGIN_LEFT, y)
        y += 4f

        // Recitals A, B, C with bold "Leased Premises"
        val recitalA = "A. The Landlord is the sole, absolute, and lawful owner of the multi-family residential premises situated at ${agreement.property.ownerPremisesAddress}."
        y = drawRichParagraph(canvas, recitalA, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val recitalB = "B. The specific portion demised under this Agreement consists of an independent, distinct residential unit situated on the ${agreement.property.floorLocation}, measuring a total carpet area of approximately ${agreement.property.carpetAreaSqFt} square feet, and comprising ${agreement.property.unitDescription}, together with all inbuilt fixtures, wares, and inventory described in Annexure-A (hereinafter collectively referred to as the \"**Leased Premises**\")."
        y = drawRichParagraph(canvas, recitalB, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val recitalC = "C. At the explicit request of the Tenant, the Landlord has agreed to grant a lease of the Leased Premises for bonafide residential use only, subject to the strict adherence to the mutual terms and conditions set forth hereinafter."
        y = drawRichParagraph(canvas, recitalC, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 10f

        // NOW THEREFORE
        y = drawBoldHeader(canvas, "NOW, THEREFORE, IT IS MUTUALLY AGREED BY AND BETWEEN THE PARTIES AS FOLLOWS:", MARGIN_LEFT, y)
        y += 8f

        // 1. TERM OF LEASE & RENEWAL
        y = drawBoldHeader(canvas, "1. TERM OF LEASE & RENEWAL", MARGIN_LEFT, y)
        y += 4f

        val clause1_1 = "**1.1 Lease Term:** The lease shall commence on **${agreement.commencementDate}** and stand terminated automatically by efflux of time on **${agreement.terminationDate}** (**a fixed period of ${agreement.durationMonths} months**), unless terminated earlier in strict compliance with the provisions of this Agreement."
        y = drawRichParagraph(canvas, clause1_1, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val clause1_2 = "**1.2 Renewal:** Any extension shall be at the sole discretion of the Landlord, finalized via a fresh written agreement at least ${agreement.financials.renewalNoticeDays} days prior to expiration. Upon mutual renewal, the running monthly rent shall escalate by **five percent (${agreement.financials.renewalEscalationPercent.toInt()}%)** over the immediate preceding monthly rent."
        y = drawRichParagraph(canvas, clause1_2, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 10f

        // 2. RENT & ONLINE PAYMENT LOGISTICS
        y = drawBoldHeader(canvas, "2. RENT & ONLINE PAYMENT LOGISTICS", MARGIN_LEFT, y)
        y += 4f

        val formattedRent = "%,d".format(agreement.financials.monthlyRent.toLong())
        val clause2_1 = "**2.1 Monthly Rent:** The Tenant shall pay a fixed monthly rent of **₹$formattedRent/- (${agreement.financials.monthlyRentWords})**, clear of all deductions, bank charges, or withholdings. The rent is exclusive of independent utility charges."
        y = drawRichParagraph(canvas, clause2_1, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val clause2_2 = "**2.2 Due Date:** Rent shall be payable in advance on or before the **${agreement.financials.rentDueDateDay} day of each English Calendar Month** (the \"**Due Date**\"). Time is of the absolute essence for all payment obligations."
        y = drawRichParagraph(canvas, clause2_2, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val clause2_3 = "**2.3 Electronic Mode of Payment:** With the exclusive exception of the initial cash deposit acknowledged in Clause 3, all payments shall be made strictly via electronic transfers to the Landlord's account specified below:"
        y = drawRichParagraph(canvas, clause2_3, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 4f

        // Bank details bullets
        val bIndent = MARGIN_LEFT + 18f
        val bWidth = CONTENT_WIDTH - 18f
        y = drawBulletItem(canvas, "Beneficiary Name: ${agreement.bank.beneficiaryName.ifEmpty { "XXXX" }}", bIndent, y, bWidth)
        y = drawBulletItem(canvas, "Bank Name: ${agreement.bank.bankName.ifEmpty { "XXXX" }}", bIndent, y, bWidth)
        y = drawBulletItem(canvas, "Account Number: ${agreement.bank.accountNumber.ifEmpty { "XXXX" }}", bIndent, y, bWidth)
        y = drawBulletItem(canvas, "IFSC Code: ${agreement.bank.ifscCode.ifEmpty { "XXXX" }}", bIndent, y, bWidth)
        y = drawBulletItem(canvas, "UPI ID: ${agreement.bank.upiId.ifEmpty { "XXXX" }}", bIndent, y, bWidth)
        y += 4f

        val clause2_4 = "**2.4 Digital Ledger Receipts:** Bank transfer electronic confirmations, ledger updates, or UPI e-receipt advices shall serve as final absolute proof of payment. Separate written receipts for online transfers will not be issued."
        y = drawRichParagraph(canvas, clause2_4, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 10f

        // 3. SECURITY DEPOSIT BREAKDOWN
        y = drawBoldHeader(canvas, "3. SECURITY DEPOSIT BREAKDOWN", MARGIN_LEFT, y)
        y += 4f

        val formattedDeposit = "%,d".format(agreement.deposit.totalDepositAmount.toLong())
        val clause3_1 = "**3.1 Security Deposit:** The Tenant has deposited an interest-free sum of **₹$formattedDeposit/- (${agreement.deposit.totalDepositWords})** as an essential security matrix for performance, broken down precisely as follows:"
        drawRichParagraph(canvas, clause3_1, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)

        drawPageNumber(canvas, 2)
        pdfDocument.finishPage(page)
    }

    private fun renderPage3(pdfDocument: PdfDocument, agreement: RentalAgreement) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 3).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        var y = MARGIN_TOP

        val formattedAdv = "%,d".format(agreement.deposit.bookingAdvanceAmount.toLong())
        val clause3_1_a = "**a. Booking Advance Component: ₹$formattedAdv/- (${agreement.deposit.bookingAdvanceWords})** paid as an initial booking advance via ${agreement.deposit.bookingAdvancePaymentMode.ifEmpty { "XXXX" }} explicitly agree that this advance component forms an integral part of the total Security Deposit and shall be fully refundable upon the expiry or sooner termination of this Agreement, subject to the standard adjustment deductions outlined herein."
        y = drawRichParagraph(canvas, clause3_1_a, MARGIN_LEFT + 8f, y, CONTENT_WIDTH - 8f, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 10f

        val formattedCash = "%,d".format(agreement.deposit.cashDepositAmount.toLong())
        val clause3_1_b = "**b. Cash Deposit Component: ₹$formattedCash/- (${agreement.deposit.cashDepositWords})** paid in physical currency/Cash concurrently with the execution of this contract. This signed Agreement serves as the Tenant's valid, absolute receipt for the cash component. Both parties explicitly agree that this component shall be fully refundable upon the expiry or sooner termination of this Agreement.**3.2 Adjustments:** The Security Deposit shall not be adjusted or balanced unilaterally by the Tenant against ongoing monthly rent installments under any circumstances during the lease subsistence."
        y = drawRichParagraph(canvas, clause3_1_b, MARGIN_LEFT + 8f, y, CONTENT_WIDTH - 8f, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 12f

        // 4. DELAYS, ACCRUED FEES & SUMMARY EVICTION
        y = drawBoldHeader(canvas, "4. DELAYS, ACCRUED FEES & SUMMARY EVICTION", MARGIN_LEFT, y)
        y += 4f

        val formattedLate = "%,d".format(agreement.financials.dailyLateFee.toLong())
        val clause4_1 = "**4.1 Late Payment Fee:** Non-payment of rent by the 4th day of the calendar month triggers an immediate default. A late payment fee of **₹$formattedLate/- (${agreement.financials.dailyLateFeeWords})** per day attaches automatically from the 5th day until actual rectification and full payment."
        y = drawRichParagraph(canvas, clause4_1, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val clause4_2 = "**4.2 Liquidated Damages:** The daily late fee is explicitly contracted as a genuine pre-estimate of administrative damages and financial friction suffered by the Landlord and is not a penalty clause."
        y = drawRichParagraph(canvas, clause4_2, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val clause4_3 = "**4.3 Summary Eviction:** If the monthly rent along with accrued daily fees remains unpaid for more than 7 days past the Due Date (i.e., past the 11th of the calendar month), the Landlord possesses an absolute right to terminate this lease immediately and summary-evict the Tenant. Minor partial remittances will be appropriated toward accrued fees first, then toward utility arrears, and lastly toward rent principal."
        y = drawRichParagraph(canvas, clause4_3, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 12f

        // 5. UTILITY CHARGES & METER RULES
        y = drawBoldHeader(canvas, "5. UTILITY CHARGES & METER RULES", MARGIN_LEFT, y)
        y += 4f

        val clause5_1 = "**5.1 Electricity & Water:** The Tenant shall pay for electricity usage directly to BESCOM based on sub-meter readings. Water charges are shared on a proportionate basis, and the Tenant shall pay exactly **${agreement.financials.waterChargePercent}% (${agreement.financials.waterChargePercentWords})** of the building's cumulative water bill to the Landlord within 3 days of notification."
        y = drawRichParagraph(canvas, clause5_1, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val clause5_2 = "**5.2 Clearances:** The Landlord warrants clearance of all bills up to initial possession. The Tenant is strictly liable for utility readings accumulated up to the exact exit date."
        y = drawRichParagraph(canvas, clause5_2, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 12f

        // 6. MAINTENANCE, REPAIRS & PROHIBITIONS
        y = drawBoldHeader(canvas, "6. MAINTENANCE, REPAIRS & PROHIBITIONS", MARGIN_LEFT, y)
        y += 4f

        val clause6_1 = "**6.1 Baseline Window:** A baseline period of **three (${agreement.financials.baselineInspectionWeeks}) weeks** from the commencement date (**${agreement.commencementDate}**) is granted to the Tenant to test all installations. Pre-existing defects reported within this window will be repaired by the Landlord at his own cost. Thereafter, the premises are deemed accepted in flawless condition."
        y = drawRichParagraph(canvas, clause6_1, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val clause6_2 = "**6.2 Minor vs. Major Repairs:** Routine day-to-day minor repairs (tap washers, plumbing leaks, electrical bulbs, geyser elements, chimney cleaning) shall be executed by the Tenant at his own expense. Major structural defects not caused by the Tenant's negligence will be managed by the Landlord upon written notice."
        y = drawRichParagraph(canvas, clause6_2, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val clause6_3 = "**6.3 Entry & Modifications:** The Landlord reserves the right to enter for inspection or repairs up to once a month, subject to a 24-hour advance notice (except in emergency situations). The Tenant is completely prohibited from executing structural changes, carpentry alterations, wall drilling, or paint revisions without prior written permission."
        y = drawRichParagraph(canvas, clause6_3, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 12f

        // 7. TENANT COVENANTS & COMMERCIAL RESTRICTIONS
        y = drawBoldHeader(canvas, "7. TENANT COVENANTS & COMMERCIAL RESTRICTIONS", MARGIN_LEFT, y)
        y += 4f

        val clause7_1 = "**7.1 Absolute Subletting Ban:** The Leased Premises shall be used strictly and exclusively for bonafide residential use by the Tenant and his immediate family. Subletting, transferring possession, licensing, or hosting co-living variants is strictly prohibited. Commercial activities, home businesses, salons, coaching, or paying-guest (PG) operations are completely forbidden."
        y = drawRichParagraph(canvas, clause7_1, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val clause7_2 = "**7.2 Long-Term Guests:** Any unauthorized person residing on the premises for a continuous period exceeding 15 days without written consent from the Landlord shall constitute a material breach, triggering lease cancellation and deposit"
        drawRichParagraph(canvas, clause7_2, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)

        drawPageNumber(canvas, 3)
        pdfDocument.finishPage(page)
    }

    private fun renderPage4(pdfDocument: PdfDocument, agreement: RentalAgreement) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 4).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        var y = MARGIN_TOP

        // Continuation of 7.2
        val clause7_2_cont = "forfeiture. The Tenant shall fully indemnify and hold the Landlord harmless from any losses, liabilities, or third-party damage claims arising out of his occupancy."
        y = drawRichParagraph(canvas, clause7_2_cont, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 14f

        // 8. LOCK-IN PERIOD & VOLUNTARY TERMINATION
        y = drawBoldHeader(canvas, "8. LOCK-IN PERIOD & VOLUNTARY TERMINATION", MARGIN_LEFT, y)
        y += 4f

        val clause8_1 = "**8.1 Mandatory Lock-In:** This lease is subject to a strict lock-in period of **3 (Three) months (${agreement.financials.lockInPeriodText})**. Neither party can terminate the lease during this lock-in. Early vacation during this window makes the Tenant contractually liable for the remainder of the lock-in rent."
        y = drawRichParagraph(canvas, clause8_1, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val clause8_2 = "**8.2 Notice Period Post Lock-In:** Following the lock-in duration, either party may terminate this agreement by providing a clear **${agreement.financials.noticePeriodMonths} (${agreement.financials.noticePeriodMonthsWords}) months' prior written notice** via registered post, email, or WhatsApp. This notice condition is entirely inapplicable in situations of a standard non-payment default under Clause 4.3."
        y = drawRichParagraph(canvas, clause8_2, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        val clause8_3 = "**8.3 Alienation:** If the Landlord transfers or alienates his property title to a third party, the Landlord can terminate the tenancy after serving a standard two (2) months' written notice. Force majeure events or complete habitability failure allows termination without penalty."
        y = drawRichParagraph(canvas, clause8_3, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 14f

        // 9. EXIT MANDATES, REFUNDS & OVERSTAY DAMAGES
        y = drawBoldHeader(canvas, "9. EXIT MANDATES, REFUNDS & OVERSTAY DAMAGES", MARGIN_LEFT, y)
        y += 4f

        val formattedDeposit = "%,d".format(agreement.deposit.totalDepositAmount.toLong())
        val clause9_1 = "**9.1 Exit Handover and Refund Process:** The Landlord shall refund the total Security Deposit pool of **₹$formattedDeposit/- (${agreement.deposit.totalDepositWords})** to the Tenant strictly at the time of the Tenant vacating and handing over vacant, clean, and peaceful physical possession of the Leased Premises. This refund shall be executed only after making the mandatory deductions specified in Clause 9.2, alongside adjustments for any running utility arrears, outstanding daily late fees, or physical damage costs caused by the negligence of the Tenant or his invitees (excluding normal wear and tear). Should the Landlord fail or delay in refunding the legitimate balance of the deposit upon a valid, mutually agreed exit handover, the Tenant shall be contractually entitled to retain quiet physical possession of the premises without any liability to pay rent or maintenance charges until the exact refund is physically or electronically dispatched."
        y = drawRichParagraph(canvas, clause9_1, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 8f

        val clause9_2_title = "**9.2 Fixed and Mandatory Deductions (Painting, Cleaning & Utilities)**"
        y = drawRichParagraph(canvas, clause9_2_title, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.8f, typeface = Typeface.SERIF)
        y += 4f

        val clause9_2_intro = "The Tenant explicitly acknowledges that the Leased Premises is delivered newly painted and professionally cleaned at the inception of this tenancy. Consequently, upon the expiration or sooner termination of this Agreement, the Landlord shall make the following fixed, mandatory, and non-negotiable deductions from the Security Deposit matrix prior to processing the final refund:"
        y = drawRichParagraph(canvas, clause9_2_intro, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 6f

        // Bullets with inline bold
        val formattedRent = "%,d".format(agreement.financials.monthlyRent.toLong())
        val bIndent = MARGIN_LEFT + 18f
        val bWidth = CONTENT_WIDTH - 18f
        val bulletPaintCleaning = "**Painting and Cleaning Charges:** A fixed sum equivalent to exactly one (1) month's rent (**₹$formattedRent/-**) shall be automatically deducted for painting and deep cleaning the premises. The Tenant agrees that this deduction is mandatory and absolute, operating completely irrespective of the actual length of occupancy or the final visual condition of the walls. The Tenant explicitly waives any legal right to contest or challenge this deduction under the guise or defense of natural wear and tear."
        y = drawRichBulletItem(canvas, bulletPaintCleaning, bIndent, y, bWidth)
        y += 4f

        val bulletFinalUtils = "**Final Utility Settlements:** All outstanding water supply charges (calculated at the Tenant's mandatory **${agreement.financials.waterChargePercent}%** shared ratio) and electricity bill balances accumulated up to the exact day of physical vacancy shall be fully calculated and deducted from the deposit pool unless independent proof of clearance from the relevant public authorities is provided by the Tenant at handover."
        y = drawRichBulletItem(canvas, bulletFinalUtils, bIndent, y, bWidth)
        y += 8f

        val formattedOverstay = "%,d".format(agreement.financials.overstayMonthlyAmount.toLong())
        val clause9_3 = "**9.3 Severe Overstay Trespass Damages:** Failure by the Tenant to vacate and deliver peaceful possession of the Leased Premises immediately upon the finality of lease expiration or sooner legal termination shall automatically classify the Tenant's continuing occupation as an unlawful trespasser. For any such unauthorized overstay period, the Tenant shall be contractually bound to pay liquidated damages calculated at exactly twice the running monthly rent rate (i.e., **₹$formattedOverstay/- per month, or part thereof on a pro-rata basis**). Both parties explicitly contract that this overstay damage rate stands completely separate from, and independent of, any running daily late payment penalties accrued under Clause 4.1. Furthermore, the generation, billing, or payment of these overstay damages shall never be construed to imply a lease extension, a waiver of default, or prevent the Landlord from pursuing summary eviction laws under local jurisdiction."
        drawRichParagraph(canvas, clause9_3, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)

        drawPageNumber(canvas, 4)
        pdfDocument.finishPage(page)
    }

    private fun renderPage5(pdfDocument: PdfDocument, agreement: RentalAgreement) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 5).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        var y = MARGIN_TOP

        // 10. MISCELLANEOUS & GOVERNING LAW
        y = drawBoldHeader(canvas, "10. MISCELLANEOUS & GOVERNING LAW", MARGIN_LEFT, y)
        y += 4f

        val clause10_1 = "**10.1 Covenants:** The Landlord warrants clear marketable property title, prior clearance of municipal taxes, and absence of undisclosed legal encumbrances. This Agreement is executed in duplicate copies, both possessing equal legal standing. Territorial disputes or eviction suits arising under this Agreement shall fall strictly under the exclusive jurisdiction of the competent civil courts at ${agreement.executionCity}."
        y = drawRichParagraph(canvas, clause10_1, MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 18f

        // ANNEXURE - A Header
        val annTitlePaint = TextPaint().apply {
            color = Color.parseColor("#1B2A4A")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("ANNEXURE - A", PAGE_WIDTH / 2f, y, annTitlePaint)
        y += 14f
        canvas.drawText("INVENTORY OF FITTINGS, FIXTURES & UTILITIES", PAGE_WIDTH / 2f, y, annTitlePaint)
        y += 14f

        // Table
        val col1Width = 160f
        val col2Width = 170f
        val col3Width = CONTENT_WIDTH - col1Width - col2Width // 169f
        val rowHeight = 22f
        val tableStartX = MARGIN_LEFT

        // Header background (Dark Blue #18345B)
        val headerBgPaint = Paint().apply {
            color = Color.parseColor("#18345B")
            style = Paint.Style.FILL
        }
        canvas.drawRect(tableStartX, y, MARGIN_RIGHT, y + rowHeight, headerBgPaint)

        // Header text paint
        val headerTextPaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        val textYOffset = 15f
        canvas.drawText("Furniture Item", tableStartX + (col1Width / 2f), y + textYOffset, headerTextPaint)
        canvas.drawText("Appliances Provided", tableStartX + col1Width + (col2Width / 2f), y + textYOffset, headerTextPaint)
        canvas.drawText("Fittings Count", tableStartX + col1Width + col2Width + (col3Width / 2f), y + textYOffset, headerTextPaint)
        y += rowHeight

        // Row cells
        val cellBgPaintEven = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val cellBgPaintOdd = Paint().apply {
            color = Color.parseColor("#F3F7FA")
            style = Paint.Style.FILL
        }
        val cellBorderPaint = Paint().apply {
            color = Color.parseColor("#C8D4E2")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val cellTextPaint = TextPaint().apply {
            color = Color.parseColor("#222222")
            textSize = 9f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }

        agreement.inventoryList.forEachIndexed { index, item ->
            val bgPaint = if (index % 2 == 0) cellBgPaintEven else cellBgPaintOdd
            canvas.drawRect(tableStartX, y, MARGIN_RIGHT, y + rowHeight, bgPaint)
            canvas.drawRect(tableStartX, y, MARGIN_RIGHT, y + rowHeight, cellBorderPaint)

            // Inner vertical lines
            canvas.drawLine(tableStartX + col1Width, y, tableStartX + col1Width, y + rowHeight, cellBorderPaint)
            canvas.drawLine(tableStartX + col1Width + col2Width, y, tableStartX + col1Width + col2Width, y + rowHeight, cellBorderPaint)

            val rowY = y + 14.5f
            canvas.drawText(item.furnitureItem, tableStartX + 8f, rowY, cellTextPaint)
            canvas.drawText(item.appliancesProvided, tableStartX + col1Width + 8f, rowY, cellTextPaint)
            canvas.drawText(item.fittingsCount, tableStartX + col1Width + col2Width + 8f, rowY, cellTextPaint)

            y += rowHeight
        }
        y += 24f

        // Witness Whereof in Italics
        val inWitness = "IN WITNESS WHEREOF, the Landlord and the Tenant have set their respective hands and seals to this Rental Agreement on the day and year first written above in the presence of the subscribing witnesses:"
        y = drawRichParagraph(canvas, "<i>$inWitness</i>", MARGIN_LEFT, y, CONTENT_WIDTH, textSize = 9.5f, typeface = Typeface.SERIF)
        y += 36f

        // Signatures Side by Side
        val colWidth = CONTENT_WIDTH / 2f
        val leftX = MARGIN_LEFT
        val rightX = MARGIN_LEFT + colWidth + 10f

        val sigHeaderPaint = TextPaint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val sigTextPaint = TextPaint().apply {
            color = Color.BLACK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.DKGRAY
            strokeWidth = 1f
        }

        // Landlord Signature Block
        canvas.drawLine(leftX, y, leftX + colWidth - 20f, y, linePaint)
        canvas.drawText("LANDLORD SIGNATURE", leftX, y + 15f, sigHeaderPaint)
        canvas.drawText(agreement.landlord.name.ifEmpty { "XXXX" }, leftX, y + 30f, sigTextPaint)
        canvas.drawText("ID Ref: ${agreement.landlord.idRef.ifEmpty { "XXXX" }}", leftX, y + 44f, sigTextPaint)

        // Tenant Signature Block
        canvas.drawLine(rightX, y, rightX + colWidth - 20f, y, linePaint)
        canvas.drawText("TENANT SIGNATURE", rightX, y + 15f, sigHeaderPaint)
        canvas.drawText(agreement.tenant.name.ifEmpty { "XXXX" }, rightX, y + 30f, sigTextPaint)
        canvas.drawText("ID Ref: ${agreement.tenant.idRef.ifEmpty { "XXXX" }}", rightX, y + 44f, sigTextPaint)
        y += 75f

        // Witnesses Side by Side
        canvas.drawText("WITNESS ONE:", leftX, y, sigHeaderPaint)
        canvas.drawText("WITNESS TWO:", rightX, y, sigHeaderPaint)
        y += 18f

        val w1 = agreement.witnesses
        val wLine1 = if (w1.witness1Name.isNotBlank()) w1.witness1Name else "____________________________"
        val wLine2 = if (w1.witness2Name.isNotBlank()) w1.witness2Name else "____________________________"

        val wAddr1 = if (w1.witness1Address.isNotBlank()) w1.witness1Address else "____________________________"
        val wAddr2 = if (w1.witness2Address.isNotBlank()) w1.witness2Address else "____________________________"

        val wPhone1 = if (w1.witness1Phone.isNotBlank()) w1.witness1Phone else "____________________________"
        val wPhone2 = if (w1.witness2Phone.isNotBlank()) w1.witness2Phone else "____________________________"

        canvas.drawText("Signature: ______________________", leftX, y, sigTextPaint)
        canvas.drawText("Signature: ______________________", rightX, y, sigTextPaint)
        y += 15f

        canvas.drawText("Name: $wLine1", leftX, y, sigTextPaint)
        canvas.drawText("Name: $wLine2", rightX, y, sigTextPaint)
        y += 15f

        canvas.drawText("Address: $wAddr1", leftX, y, sigTextPaint)
        canvas.drawText("Address: $wAddr2", rightX, y, sigTextPaint)
        y += 15f

        canvas.drawText("Phone: $wPhone1", leftX, y, sigTextPaint)
        canvas.drawText("Phone: $wPhone2", rightX, y, sigTextPaint)

        drawPageNumber(canvas, 5)
        pdfDocument.finishPage(page)
    }

    private fun drawBoldHeader(canvas: Canvas, text: String, x: Float, y: Float): Float {
        val paint = TextPaint().apply {
            color = Color.parseColor("#1B2A4A")
            textSize = 9.8f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val staticLayout = StaticLayout.Builder.obtain(text, 0, text.length, paint, CONTENT_WIDTH.toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, 1.15f)
            .setIncludePad(false)
            .build()

        canvas.save()
        canvas.translate(x, y)
        staticLayout.draw(canvas)
        canvas.restore()
        return y + staticLayout.height
    }

    private fun drawRichBulletItem(canvas: Canvas, formattedText: String, x: Float, y: Float, width: Float): Float {
        val bulletPaint = TextPaint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("•", x - 10f, y + 10f, bulletPaint)

        val paint = TextPaint().apply {
            color = Color.parseColor("#1A202C")
            textSize = 9.3f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }
        val spanned = parseSpans(formattedText)
        val staticLayout = StaticLayout.Builder.obtain(spanned, 0, spanned.length, paint, width.toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, 1.25f)
            .setIncludePad(false)
            .build()

        canvas.save()
        canvas.translate(x, y)
        staticLayout.draw(canvas)
        canvas.restore()
        return y + staticLayout.height + 3f
    }

    private fun drawBulletItem(canvas: Canvas, text: String, x: Float, y: Float, width: Float): Float {
        return drawRichBulletItem(canvas, text, x, y, width)
    }

    private fun drawRichParagraph(
        canvas: Canvas,
        formattedText: String,
        x: Float,
        y: Float,
        width: Float,
        textSize: Float = 9.5f,
        typeface: Typeface = Typeface.SERIF,
        align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
    ): Float {
        val paint = TextPaint().apply {
            color = Color.parseColor("#1A202C")
            this.textSize = textSize
            this.typeface = Typeface.create(typeface, Typeface.NORMAL)
            isAntiAlias = true
        }

        val spanned = parseSpans(formattedText)
        val staticLayout = StaticLayout.Builder.obtain(spanned, 0, spanned.length, paint, width.toInt())
            .setAlignment(align)
            .setLineSpacing(0f, 1.28f)
            .setIncludePad(false)
            .build()

        canvas.save()
        canvas.translate(x, y)
        staticLayout.draw(canvas)
        canvas.restore()

        return y + staticLayout.height
    }

    private fun parseSpans(text: String): CharSequence {
        val builder = SpannableStringBuilder()
        var i = 0
        while (i < text.length) {
            if (text.startsWith("**", i)) {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    val boldContent = text.substring(i + 2, end)
                    val startSpan = builder.length
                    builder.append(boldContent)
                    builder.setSpan(StyleSpan(Typeface.BOLD), startSpan, builder.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    i = end + 2
                    continue
                }
            }
            if (text.startsWith("<i>", i)) {
                val end = text.indexOf("</i>", i + 3)
                if (end != -1) {
                    val italicContent = text.substring(i + 3, end)
                    val startSpan = builder.length
                    builder.append(italicContent)
                    builder.setSpan(StyleSpan(Typeface.ITALIC), startSpan, builder.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    i = end + 4
                    continue
                }
            }
            builder.append(text[i])
            i++
        }
        return builder
    }

    private fun drawPageNumber(canvas: Canvas, pageNumber: Int) {
        val pageNumberPaint = TextPaint().apply {
            color = Color.DKGRAY
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        canvas.drawText(pageNumber.toString(), MARGIN_RIGHT, 810f, pageNumberPaint)
    }

    fun renderPdfToBitmaps(file: File): List<Bitmap> {
        val bitmaps = mutableListOf<Bitmap>()
        try {
            val fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(fileDescriptor)
            val pageCount = renderer.pageCount

            for (i in 0 until pageCount) {
                val page = renderer.openPage(i)
                val scale = 2
                val bitmap = Bitmap.createBitmap(page.width * scale, page.height * scale, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                bitmaps.add(bitmap)
            }
            renderer.close()
            fileDescriptor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return bitmaps
    }
}
