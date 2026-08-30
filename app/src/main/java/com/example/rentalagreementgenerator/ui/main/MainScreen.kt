package com.example.rentalagreementgenerator.ui.main

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rentalagreementgenerator.model.InventoryItem
import com.example.rentalagreementgenerator.ui.PdfGenerationState
import com.example.rentalagreementgenerator.ui.PdfPreviewDialog
import com.example.rentalagreementgenerator.ui.RentalAgreementViewModel
import com.example.rentalagreementgenerator.ui.components.AgreementSectionCard
import com.example.rentalagreementgenerator.ui.components.AgreementTextField
import com.example.rentalagreementgenerator.ui.components.FormSubHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: RentalAgreementViewModel = viewModel()
) {
    val agreement by viewModel.agreement.collectAsStateWithLifecycle()
    val pdfState by viewModel.pdfState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val listState = rememberLazyListState()

    var showSampleFilledToast by remember { mutableStateOf(false) }

    if (showSampleFilledToast) {
        LaunchedEffect(Unit) {
            Toast.makeText(context, "Loaded Sample Agreement Data!", Toast.LENGTH_SHORT).show()
            showSampleFilledToast = false
        }
    }

    var expandedSection by remember { mutableIntStateOf(0) } // 0: Parties, 1: Property/Dates, 2: Rent/Bank, 3: Deposit/Fees, 4: Inventory, 5: Witnesses

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Rental Agreement Maker",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Standard 5-Page Agreement Template",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.fillSampleData()
                            showSampleFilledToast = true
                        }
                    ) {
                        Icon(imageVector = Icons.Default.AutoFixHigh, contentDescription = "Fill Sample")
                    }
                    IconButton(
                        onClick = {
                            viewModel.resetToTemplateDefaults()
                            Toast.makeText(context, "Reset to Template Defaults", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(imageVector = Icons.Default.RestartAlt, contentDescription = "Reset")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 12.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.fillSampleData()
                            showSampleFilledToast = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Quick Fill")
                    }

                    Button(
                        onClick = {
                            viewModel.generatePdf(context)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.8f),
                        enabled = pdfState !is PdfGenerationState.Generating
                    ) {
                        if (pdfState is PdfGenerationState.Generating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Creating PDF...")
                        } else {
                            Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate 5-Page PDF")
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Quick Info Banner
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Bengaluru Standard Tenancy Format",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Enter Landlord & Tenant details below. Output produces the complete 5-page legal agreement with inventory table.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // SECTION 1: PARTIES (Landlord & Tenant Details)
            item {
                AgreementSectionCard(
                    title = "Parties Information",
                    subtitle = "Landlord & Tenant details (First & Second Part)",
                    icon = Icons.Default.People,
                    isExpanded = expandedSection == 0,
                    onToggleExpand = { expandedSection = if (expandedSection == 0) -1 else 0 },
                    badgeText = "Required"
                ) {
                    FormSubHeader(title = "1. LANDLORD DETAILS (FIRST PART)")

                    AgreementTextField(
                        value = agreement.landlord.name,
                        onValueChange = { viewModel.updateLandlord(name = it) },
                        label = "Landlord Full Name *",
                        placeholder = "e.g. Ramesh Kumar Sharma",
                        leadingIcon = Icons.Default.Person
                    )

                    AgreementTextField(
                        value = agreement.landlord.address,
                        onValueChange = { viewModel.updateLandlord(address = it) },
                        label = "Landlord Address *",
                        placeholder = "e.g. 3rd Main Road, Vinayaka Layout, Vijayanagar, Bangalore, Karnataka, 560040",
                        leadingIcon = Icons.Default.Home,
                        singleLine = false,
                        maxLines = 3
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.landlord.phone,
                            onValueChange = { viewModel.updateLandlord(phone = it) },
                            label = "Landlord Phone *",
                            placeholder = "+91 98450 12345",
                            leadingIcon = Icons.Default.Phone,
                            keyboardType = KeyboardType.Phone,
                            modifier = Modifier.weight(1f)
                        )
                        AgreementTextField(
                            value = agreement.landlord.idRef,
                            onValueChange = { viewModel.updateLandlord(idRef = it) },
                            label = "Landlord ID / Aadhaar",
                            placeholder = "Aadhaar / PAN",
                            leadingIcon = Icons.Default.Badge,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    FormSubHeader(title = "2. TENANT DETAILS (SECOND PART)")

                    AgreementTextField(
                        value = agreement.tenant.name,
                        onValueChange = { viewModel.updateTenant(name = it) },
                        label = "Tenant Full Name *",
                        placeholder = "e.g. Dr. Ananya Iyer",
                        leadingIcon = Icons.Default.PersonOutline
                    )

                    AgreementTextField(
                        value = agreement.tenant.address,
                        onValueChange = { viewModel.updateTenant(address = it) },
                        label = "Tenant Permanent / Current Address *",
                        placeholder = "e.g. Flat 302, Sai Residency, 5th Cross, Malleshwaram, Bangalore, 560003",
                        leadingIcon = Icons.Default.LocationOn,
                        singleLine = false,
                        maxLines = 3
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.tenant.phone,
                            onValueChange = { viewModel.updateTenant(phone = it) },
                            label = "Tenant Phone *",
                            placeholder = "+91 97421 98765",
                            leadingIcon = Icons.Default.PhoneAndroid,
                            keyboardType = KeyboardType.Phone,
                            modifier = Modifier.weight(1f)
                        )
                        AgreementTextField(
                            value = agreement.tenant.idRef,
                            onValueChange = { viewModel.updateTenant(idRef = it) },
                            label = "Tenant ID / PAN",
                            placeholder = "PAN / Aadhaar",
                            leadingIcon = Icons.Default.Badge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // SECTION 2: PROPERTY & LEASE TIMELINE
            item {
                AgreementSectionCard(
                    title = "Property & Lease Timeline",
                    subtitle = "Premises address, area, dates & term",
                    icon = Icons.Default.Apartment,
                    isExpanded = expandedSection == 1,
                    onToggleExpand = { expandedSection = if (expandedSection == 1) -1 else 1 }
                ) {
                    FormSubHeader(title = "LEASED PREMISES SPECIFICATIONS")

                    AgreementTextField(
                        value = agreement.property.ownerPremisesAddress,
                        onValueChange = { viewModel.updateProperty(ownerPremisesAddress = it) },
                        label = "Leased Property Full Address",
                        placeholder = "No. 108, 12th Main, BEL Layout 2nd Phase, Bharathnagar, Bangalore, 560091",
                        leadingIcon = Icons.Default.Place,
                        singleLine = false,
                        maxLines = 3
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.property.carpetAreaSqFt,
                            onValueChange = { viewModel.updateProperty(carpetAreaSqFt = it) },
                            label = "Carpet Area (sq ft)",
                            placeholder = "439.25",
                            leadingIcon = Icons.Default.SquareFoot,
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                        AgreementTextField(
                            value = agreement.property.floorLocation,
                            onValueChange = { viewModel.updateProperty(floorLocation = it) },
                            label = "Floor / Unit Portion",
                            placeholder = "ground floor of said building",
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    AgreementTextField(
                        value = agreement.property.unitDescription,
                        onValueChange = { viewModel.updateProperty(unitDescription = it) },
                        label = "Rooms & Accommodation Description",
                        placeholder = "one (1) bedroom, one (1) living room, one (1) kitchen, one (1) bathroom...",
                        singleLine = false,
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    FormSubHeader(title = "EXECUTION & TENANCY DATES")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.executionCity,
                            onValueChange = { viewModel.updateAgreementDates(city = it) },
                            label = "Execution City",
                            placeholder = "Bengaluru, Karnataka",
                            modifier = Modifier.weight(1f)
                        )
                        AgreementTextField(
                            value = agreement.executionDate,
                            onValueChange = { viewModel.updateAgreementDates(execDate = it) },
                            label = "Execution Date",
                            placeholder = "1st day of August, 2026",
                            modifier = Modifier.weight(1.3f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.commencementDate,
                            onValueChange = { viewModel.updateAgreementDates(commenceDate = it) },
                            label = "Commencement Date",
                            placeholder = "01st August 2026",
                            modifier = Modifier.weight(1f)
                        )
                        AgreementTextField(
                            value = agreement.terminationDate,
                            onValueChange = { viewModel.updateAgreementDates(termDate = it) },
                            label = "Termination Date",
                            placeholder = "30th June 2027",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // SECTION 3: RENT & ONLINE PAYMENT LOGISTICS
            item {
                AgreementSectionCard(
                    title = "Rent & Online Payment",
                    subtitle = "Monthly rent, due date & Landlord bank/UPI",
                    icon = Icons.Default.AccountBalance,
                    isExpanded = expandedSection == 2,
                    onToggleExpand = { expandedSection = if (expandedSection == 2) -1 else 2 }
                ) {
                    FormSubHeader(title = "MONTHLY RENT")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.financials.monthlyRent.toInt().toString(),
                            onValueChange = {
                                val rent = it.toDoubleOrNull() ?: 0.0
                                viewModel.updateFinancials(monthlyRent = rent)
                            },
                            label = "Monthly Rent (₹) *",
                            placeholder = "11550",
                            leadingIcon = Icons.Default.CurrencyRupee,
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        AgreementTextField(
                            value = agreement.financials.rentDueDateDay,
                            onValueChange = { viewModel.updateFinancials(dueDateDay = it) },
                            label = "Due Date (Day of Month)",
                            placeholder = "4th",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    AgreementTextField(
                        value = agreement.financials.monthlyRentWords,
                        onValueChange = { viewModel.updateFinancials(monthlyRentWords = it) },
                        label = "Monthly Rent in Words",
                        placeholder = "Rupees Eleven Thousand Five Hundred Fifty only"
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    FormSubHeader(title = "LANDLORD BANK ACCOUNT & UPI DETAILS (CLAUSE 2.3)")

                    AgreementTextField(
                        value = agreement.bank.beneficiaryName,
                        onValueChange = { viewModel.updateBank(beneficiary = it) },
                        label = "Beneficiary Name",
                        placeholder = "Landlord Name",
                        leadingIcon = Icons.Default.Person
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.bank.bankName,
                            onValueChange = { viewModel.updateBank(bank = it) },
                            label = "Bank Name",
                            placeholder = "State Bank of India / HDFC",
                            modifier = Modifier.weight(1f)
                        )
                        AgreementTextField(
                            value = agreement.bank.ifscCode,
                            onValueChange = { viewModel.updateBank(ifsc = it) },
                            label = "IFSC Code",
                            placeholder = "SBIN0004521",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.bank.accountNumber,
                            onValueChange = { viewModel.updateBank(account = it) },
                            label = "Account Number",
                            placeholder = "302948571029",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1.2f)
                        )
                        AgreementTextField(
                            value = agreement.bank.upiId,
                            onValueChange = { viewModel.updateBank(upi = it) },
                            label = "UPI ID / VPA",
                            placeholder = "landlord@upi",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // SECTION 4: SECURITY DEPOSIT & CLAUSES
            item {
                AgreementSectionCard(
                    title = "Deposit, Fees & Deductions",
                    subtitle = "Security deposit split, late fee, lock-in & penalties",
                    icon = Icons.Default.Security,
                    isExpanded = expandedSection == 3,
                    onToggleExpand = { expandedSection = if (expandedSection == 3) -1 else 3 }
                ) {
                    FormSubHeader(title = "SECURITY DEPOSIT BREAKDOWN (CLAUSE 3)")

                    AgreementTextField(
                        value = agreement.deposit.totalDepositAmount.toInt().toString(),
                        onValueChange = {
                            val total = it.toDoubleOrNull() ?: 0.0
                            viewModel.updateDeposit(total = total)
                        },
                        label = "Total Security Deposit (₹) *",
                        placeholder = "100000",
                        leadingIcon = Icons.Default.CurrencyRupee,
                        keyboardType = KeyboardType.Number
                    )

                    AgreementTextField(
                        value = agreement.deposit.totalDepositWords,
                        onValueChange = { viewModel.updateDeposit(totalWords = it) },
                        label = "Total Deposit in Words",
                        placeholder = "Rupees One Lakh only"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.deposit.bookingAdvanceAmount.toInt().toString(),
                            onValueChange = {
                                val adv = it.toDoubleOrNull() ?: 0.0
                                viewModel.updateDeposit(advance = adv)
                            },
                            label = "Advance Paid (₹)",
                            placeholder = "10000",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        AgreementTextField(
                            value = agreement.deposit.cashDepositAmount.toInt().toString(),
                            onValueChange = {
                                val cash = it.toDoubleOrNull() ?: 0.0
                                viewModel.updateDeposit(cash = cash)
                            },
                            label = "Cash Deposit (₹)",
                            placeholder = "90000",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    AgreementTextField(
                        value = agreement.deposit.bookingAdvancePaymentMode,
                        onValueChange = { viewModel.updateDeposit(advanceMode = it) },
                        label = "Advance Mode / Reference",
                        placeholder = "UPI Ref # or Online transfer"
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    FormSubHeader(title = "FEES & RESTRICTIONS (CLAUSES 4, 5, 8, 9)")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.financials.dailyLateFee.toInt().toString(),
                            onValueChange = {
                                val fee = it.toDoubleOrNull() ?: 0.0
                                viewModel.updateFinancials(dailyLateFee = fee)
                            },
                            label = "Daily Late Fee (₹)",
                            placeholder = "200",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        AgreementTextField(
                            value = agreement.financials.waterChargePercent.toString(),
                            onValueChange = {
                                val pct = it.toIntOrNull() ?: 30
                                viewModel.updateFinancials(waterSharePercent = pct)
                            },
                            label = "Water Bill Share %",
                            placeholder = "30",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.financials.lockInPeriodText,
                            onValueChange = { viewModel.updateFinancials(lockInPeriodText = it) },
                            label = "Lock-in Window",
                            placeholder = "01st August 2026 to 31st October 2026",
                            modifier = Modifier.weight(1.4f)
                        )
                        AgreementTextField(
                            value = agreement.financials.noticePeriodMonths.toString(),
                            onValueChange = {
                                val m = it.toIntOrNull() ?: 2
                                viewModel.updateFinancials(noticeMonths = m)
                            },
                            label = "Notice (Months)",
                            placeholder = "2",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }
            }

            // SECTION 5: ANNEXURE-A INVENTORY TABLE
            item {
                AgreementSectionCard(
                    title = "Annexure - A Inventory",
                    subtitle = "Fittings, fixtures & appliances list (Page 5 Table)",
                    icon = Icons.Default.TableChart,
                    isExpanded = expandedSection == 4,
                    onToggleExpand = { expandedSection = if (expandedSection == 4) -1 else 4 },
                    badgeText = "${agreement.inventoryList.size} Rows"
                ) {
                    FormSubHeader(title = "FIXTURES & UTILITIES TABLE")

                    agreement.inventoryList.forEachIndexed { index, item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Row #${index + 1}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    if (agreement.inventoryList.size > 1) {
                                        IconButton(
                                            onClick = { viewModel.removeInventoryItem(index) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AgreementTextField(
                                        value = item.furnitureItem,
                                        onValueChange = { viewModel.updateInventoryItem(index, item.copy(furnitureItem = it)) },
                                        label = "Furniture",
                                        modifier = Modifier.weight(1f)
                                    )
                                    AgreementTextField(
                                        value = item.appliancesProvided,
                                        onValueChange = { viewModel.updateInventoryItem(index, item.copy(appliancesProvided = it)) },
                                        label = "Appliances",
                                        modifier = Modifier.weight(1f)
                                    )
                                    AgreementTextField(
                                        value = item.fittingsCount,
                                        onValueChange = { viewModel.updateInventoryItem(index, item.copy(fittingsCount = it)) },
                                        label = "Fittings",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.addInventoryItem(InventoryItem(furnitureItem = "Item", appliancesProvided = "N/A", fittingsCount = "N/A"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Inventory Row")
                    }
                }
            }

            // SECTION 6: WITNESSES
            item {
                AgreementSectionCard(
                    title = "Witnesses Information",
                    subtitle = "Witness One & Witness Two details",
                    icon = Icons.Default.HowToReg,
                    isExpanded = expandedSection == 5,
                    onToggleExpand = { expandedSection = if (expandedSection == 5) -1 else 5 }
                ) {
                    FormSubHeader(title = "WITNESS ONE")

                    AgreementTextField(
                        value = agreement.witnesses.witness1Name,
                        onValueChange = { viewModel.updateWitnesses(w1Name = it) },
                        label = "Witness 1 Name",
                        placeholder = "e.g. Suresh Patel",
                        leadingIcon = Icons.Default.Person
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.witnesses.witness1Address,
                            onValueChange = { viewModel.updateWitnesses(w1Addr = it) },
                            label = "Witness 1 Address",
                            placeholder = "Vijayanagar, Bangalore",
                            modifier = Modifier.weight(1.3f)
                        )
                        AgreementTextField(
                            value = agreement.witnesses.witness1Phone,
                            onValueChange = { viewModel.updateWitnesses(w1Phone = it) },
                            label = "Phone",
                            placeholder = "+91 98860 11223",
                            keyboardType = KeyboardType.Phone,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    FormSubHeader(title = "WITNESS TWO")

                    AgreementTextField(
                        value = agreement.witnesses.witness2Name,
                        onValueChange = { viewModel.updateWitnesses(w2Name = it) },
                        label = "Witness 2 Name",
                        placeholder = "e.g. Vikram Menon",
                        leadingIcon = Icons.Default.Person
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgreementTextField(
                            value = agreement.witnesses.witness2Address,
                            onValueChange = { viewModel.updateWitnesses(w2Addr = it) },
                            label = "Witness 2 Address",
                            placeholder = "BEL Layout, Bangalore",
                            modifier = Modifier.weight(1.3f)
                        )
                        AgreementTextField(
                            value = agreement.witnesses.witness2Phone,
                            onValueChange = { viewModel.updateWitnesses(w2Phone = it) },
                            label = "Phone",
                            placeholder = "+91 99001 44556",
                            keyboardType = KeyboardType.Phone,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Bottom Spacing
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // PDF Preview Dialog
    if (pdfState is PdfGenerationState.Success) {
        val success = pdfState as PdfGenerationState.Success
        PdfPreviewDialog(
            file = success.file,
            bitmaps = success.bitmaps,
            onDismiss = { viewModel.dismissPdfPreview() },
            onShare = { viewModel.sharePdf(context, it) },
            onPrint = { act, f -> viewModel.printPdf(act, f) }
        )
    }

    if (pdfState is PdfGenerationState.Error) {
        val error = (pdfState as PdfGenerationState.Error).message
        AlertDialog(
            onDismissRequest = { viewModel.dismissPdfPreview() },
            title = { Text("PDF Generation Failed") },
            text = { Text(error) },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissPdfPreview() }) {
                    Text("OK")
                }
            }
        )
    }
}
