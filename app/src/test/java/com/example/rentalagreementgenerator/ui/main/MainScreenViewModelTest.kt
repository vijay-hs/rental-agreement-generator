package com.example.rentalagreementgenerator.ui.main

import com.example.rentalagreementgenerator.model.RentalAgreement
import com.example.rentalagreementgenerator.ui.RentalAgreementViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MainScreenViewModelTest {

    @Test
    fun defaultAgreement_containsStandardTemplateValues() = runTest {
        val viewModel = RentalAgreementViewModel()
        val agreement = viewModel.agreement.first()

        assertNotNull(agreement)
        assertEquals("Bengaluru, Karnataka", agreement.executionCity)
        assertEquals(11550.0, agreement.financials.monthlyRent)
        assertEquals(100000.0, agreement.deposit.totalDepositAmount)
        assertEquals(5, agreement.inventoryList.size)
    }

    @Test
    fun updateLandlordAndTenant_updatesStateCorrectly() = runTest {
        val viewModel = RentalAgreementViewModel()

        viewModel.updateLandlord(
            name = "John Doe",
            address = "123 Main St, Bangalore",
            phone = "+91 9988776655"
        )
        viewModel.updateTenant(
            name = "Jane Smith",
            address = "456 Park Ave, Bangalore",
            phone = "+91 9112233445"
        )

        val updated = viewModel.agreement.first()
        assertEquals("John Doe", updated.landlord.name)
        assertEquals("123 Main St, Bangalore", updated.landlord.address)
        assertEquals("+91 9988776655", updated.landlord.phone)

        assertEquals("Jane Smith", updated.tenant.name)
        assertEquals("456 Park Ave, Bangalore", updated.tenant.address)
        assertEquals("+91 9112233445", updated.tenant.phone)
    }

    @Test
    fun sampleData_populatesAllSections() = runTest {
        val viewModel = RentalAgreementViewModel()
        viewModel.fillSampleData()

        val sample = viewModel.agreement.first()
        assertEquals("Ramesh Kumar Sharma", sample.landlord.name)
        assertEquals("Dr. Ananya Iyer", sample.tenant.name)
        assertEquals(11550.0, sample.financials.monthlyRent)
        assertEquals("State Bank of India", sample.bank.bankName)
        assertEquals(5, sample.inventoryList.size)
        assertEquals("Suresh Patel", sample.witnesses.witness1Name)
    }
}
