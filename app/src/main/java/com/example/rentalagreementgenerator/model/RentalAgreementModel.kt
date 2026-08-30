package com.example.rentalagreementgenerator.model

import java.io.Serializable

data class LandlordDetails(
    val name: String = "XXXX",
    val address: String = "3rd Main Road, Vinayaka Layout, Vijayanagar, Bangalore, Karnataka, 560040, India",
    val phone: String = "+91 98765 43210",
    val idRef: String = "XXXX"
) : Serializable

data class TenantDetails(
    val name: String = "XXXX",
    val address: String = "XXXX",
    val phone: String = "XXXX",
    val idRef: String = "XXXX"
) : Serializable

data class PropertyDetails(
    val ownerPremisesAddress: String = "No. 108, 12th Main, BEL Layout 2nd Phase, Bharathnagar, Bangalore, Karnataka, 560091, India",
    val carpetAreaSqFt: String = "439.25",
    val unitDescription: String = "one (1) bedroom, one (1) living room, one (1) kitchen, one (1) bathroom, a dedicated puja room, and a utility area",
    val floorLocation: String = "ground floor of said building"
) : Serializable

data class LeaseFinancials(
    val monthlyRent: Double = 11550.0,
    val monthlyRentWords: String = "Rupees Eleven Thousand Five Hundred Fifty only",
    val rentDueDateDay: String = "4th",
    val renewalNoticeDays: Int = 30,
    val renewalEscalationPercent: Double = 5.0,
    val dailyLateFee: Double = 200.0,
    val dailyLateFeeWords: String = "Rupees Two Hundred only",
    val evictionGraceDays: Int = 7,
    val waterChargePercent: Int = 30,
    val waterChargePercentWords: String = "Thirty Percent",
    val baselineInspectionWeeks: Int = 3,
    val baselineInspectionWeeksWords: String = "Three",
    val guestContinuousDaysLimit: Int = 15,
    val lockInMonths: Int = 3,
    val lockInPeriodText: String = "01st August 2026 to 31st October 2026",
    val noticePeriodMonths: Int = 2,
    val noticePeriodMonthsWords: String = "Two",
    val paintingDeductionMonths: Int = 1,
    val overstayMultiplier: Int = 2,
    val overstayMonthlyAmount: Double = 23100.0
) : Serializable

data class BankDetails(
    val beneficiaryName: String = "XXXX",
    val bankName: String = "XXXX",
    val accountNumber: String = "XXXX",
    val ifscCode: String = "XXXX",
    val upiId: String = "XXXX"
) : Serializable

data class SecurityDeposit(
    val totalDepositAmount: Double = 100000.0,
    val totalDepositWords: String = "Rupees One Lakh only",
    val bookingAdvanceAmount: Double = 10000.0,
    val bookingAdvanceWords: String = "Rupees Ten Thousand only",
    val bookingAdvancePaymentMode: String = "XXXX",
    val cashDepositAmount: Double = 90000.0,
    val cashDepositWords: String = "Rupees Ninety Thousand only"
) : Serializable

data class InventoryItem(
    val furnitureItem: String,
    val appliancesProvided: String,
    val fittingsCount: String
) : Serializable

data class WitnessDetails(
    val witness1Name: String = "",
    val witness1Address: String = "",
    val witness1Phone: String = "",
    val witness2Name: String = "",
    val witness2Address: String = "",
    val witness2Phone: String = ""
) : Serializable

data class RentalAgreement(
    val executionCity: String = "Bengaluru, Karnataka",
    val executionDate: String = "1st day of August, 2026",
    val commencementDate: String = "01st August 2026",
    val terminationDate: String = "30th June 2027",
    val durationMonths: Int = 11,
    val landlord: LandlordDetails = LandlordDetails(),
    val tenant: TenantDetails = TenantDetails(),
    val property: PropertyDetails = PropertyDetails(),
    val financials: LeaseFinancials = LeaseFinancials(),
    val bank: BankDetails = BankDetails(),
    val deposit: SecurityDeposit = SecurityDeposit(),
    val inventoryList: List<InventoryItem> = defaultInventory(),
    val witnesses: WitnessDetails = WitnessDetails()
) : Serializable {
    companion object {
        fun defaultInventory(): List<InventoryItem> = listOf(
            InventoryItem(furnitureItem = "Wardrobe - 2 Nos.", appliancesProvided = "Geyser - 1 No.", fittingsCount = "LED Light - 4 Nos."),
            InventoryItem(furnitureItem = "TV Shelf - 1 No.", appliancesProvided = "Kitchen Chimney - 1 No.", fittingsCount = "LED Tubelights - 2 Nos."),
            InventoryItem(furnitureItem = "Crockery Unit - 1 No.", appliancesProvided = "Ceiling Fans - 2 Nos.", fittingsCount = "Exhaust Fan - 1 No."),
            InventoryItem(furnitureItem = "Dressing Unit - 1 No.", appliancesProvided = "N/A", fittingsCount = "Wash Basin - 1 No."),
            InventoryItem(furnitureItem = "Curtain Rods - 5 Nos.", appliancesProvided = "N/A", fittingsCount = "N/A")
        )

        fun defaultTemplate(): RentalAgreement = RentalAgreement()

        fun sampleAgreement(): RentalAgreement = RentalAgreement(
            executionCity = "Bengaluru, Karnataka",
            executionDate = "1st day of August, 2026",
            commencementDate = "01st August 2026",
            terminationDate = "30th June 2027",
            durationMonths = 11,
            landlord = LandlordDetails(
                name = "Ramesh Kumar Sharma",
                address = "3rd Main Road, Vinayaka Layout, Vijayanagar, Bangalore, Karnataka, 560040, India",
                phone = "+91 98450 12345",
                idRef = "Aadhaar: 4589 1234 5678"
            ),
            tenant = TenantDetails(
                name = "Dr. Ananya Iyer",
                address = "Flat 302, Sai Residency, 5th Cross, Malleshwaram, Bangalore, Karnataka, 560003",
                phone = "+91 97421 98765",
                idRef = "PAN: ABCDI9876F"
            ),
            property = PropertyDetails(
                ownerPremisesAddress = "No. 108, 12th Main, BEL Layout 2nd Phase, Bharathnagar, Bangalore, Karnataka, 560091, India",
                carpetAreaSqFt = "439.25",
                unitDescription = "one (1) bedroom, one (1) living room, one (1) kitchen, one (1) bathroom, a dedicated puja room, and a utility area",
                floorLocation = "ground floor of said building"
            ),
            financials = LeaseFinancials(
                monthlyRent = 11550.0,
                monthlyRentWords = "Rupees Eleven Thousand Five Hundred Fifty only",
                rentDueDateDay = "4th",
                renewalNoticeDays = 30,
                renewalEscalationPercent = 5.0,
                dailyLateFee = 200.0,
                dailyLateFeeWords = "Rupees Two Hundred only",
                evictionGraceDays = 7,
                waterChargePercent = 30,
                waterChargePercentWords = "Thirty Percent",
                baselineInspectionWeeks = 3,
                baselineInspectionWeeksWords = "Three",
                guestContinuousDaysLimit = 15,
                lockInMonths = 3,
                lockInPeriodText = "01st August 2026 to 31st October 2026",
                noticePeriodMonths = 2,
                noticePeriodMonthsWords = "Two",
                paintingDeductionMonths = 1,
                overstayMultiplier = 2,
                overstayMonthlyAmount = 23100.0
            ),
            bank = BankDetails(
                beneficiaryName = "Ramesh Kumar Sharma",
                bankName = "State Bank of India",
                accountNumber = "302948571029",
                ifscCode = "SBIN0004521",
                upiId = "rameshsharma@oksbi"
            ),
            deposit = SecurityDeposit(
                totalDepositAmount = 100000.0,
                totalDepositWords = "Rupees One Lakh only",
                bookingAdvanceAmount = 10000.0,
                bookingAdvanceWords = "Rupees Ten Thousand only",
                bookingAdvancePaymentMode = "Google Pay UPI (Ref: 4239847120)",
                cashDepositAmount = 90000.0,
                cashDepositWords = "Rupees Ninety Thousand only"
            ),
            inventoryList = defaultInventory(),
            witnesses = WitnessDetails(
                witness1Name = "Suresh Patel",
                witness1Address = "No. 45, 2nd Cross, Vijayanagar, Bangalore",
                witness1Phone = "+91 98860 11223",
                witness2Name = "Vikram Menon",
                witness2Address = "No. 12, 10th Main, BEL Layout, Bangalore",
                witness2Phone = "+91 99001 44556"
            )
        )
    }
}
