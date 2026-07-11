package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.testTag
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextLight
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Doctor
import com.example.data.Specialty
import com.example.viewmodel.MedicalViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun BookingScreen(
    viewModel: MedicalViewModel,
    onBookingSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Form inputs connected to ViewModel State
    val patientName by viewModel.patientName.collectAsState()
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val patientAge by viewModel.patientAge.collectAsState()
    val selectedSpecialty by viewModel.selectedSpecialty.collectAsState()
    val selectedDoctor by viewModel.selectedDoctor.collectAsState()
    val bookingDate by viewModel.bookingDate.collectAsState()
    val bookingTimeSlot by viewModel.bookingTimeSlot.collectAsState()
    val bookingNotes by viewModel.bookingNotes.collectAsState()
    val isFormValid by viewModel.isFormValid.collectAsState()
    val editingId by viewModel.editingAppointmentId.collectAsState()

    // Screen display controllers
    var specialtyDropdownExpanded by remember { mutableStateOf(false) }
    var doctorDropdownExpanded by remember { mutableStateOf(false) }
    var showSuccessReceipt by remember { mutableStateOf(false) }
    var receiptDoctorName by remember { mutableStateOf("") }
    var receiptDate by remember { mutableStateOf("") }
    var receiptTimeSlot by remember { mutableStateOf("") }

    // Dropdowns options
    val specialties = viewModel.specialties
    val doctorsFiltered = if (selectedSpecialty != null) {
        viewModel.getDoctorsBySpecialty(selectedSpecialty!!.id)
    } else {
        viewModel.doctors
    }

    // Generate Calendar Strip dates (Next 10 days)
    val calendarDates = remember {
        val list = mutableListOf<String>()
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale("ar", "PS"))
        val cal = Calendar.getInstance()
        // Format options
        for (i in 0..10) {
            list.add(formatter.format(cal.time))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    // Available Time Slots Capsules
    val availableTimeSlots = listOf(
        "09:00 ص", "10:00 ص", "11:00 ص", "12:00 م",
        "01:30 م", "03:00 م", "04:30 م", "06:00 م"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // 1. TITLE / TITLE BAR
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(vertical = 16.dp, horizontal = 20.dp)
            ) {
                Text(
                    text = if (editingId != null) "تعديل الموعد الطبي" else "حجز موعد جديد",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (editingId != null) "قم بتعديل بيانات الحجز المحددة أدناه" else "يرجى تعبئة الحقول لإتمام الحجز بنجاح",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. MAIN FORM CARD
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("booking_form")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Patient Name
                    Column {
                        Text(
                            text = "اسم المريض ثلاثي *",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = patientName,
                            onValueChange = { viewModel.setPatientName(it) },
                            placeholder = { Text("أدخل اسم المريض بالكامل", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("patient_name_input")
                        )
                    }

                    // Phone Number
                    Column {
                        Text(
                            text = "رقم الجوال *",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { viewModel.setPhoneNumber(it) },
                            placeholder = { Text("مثال: 0599123456", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Phone, null, tint = MaterialTheme.colorScheme.primary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("patient_phone_input")
                        )
                    }

                    // Patient Age
                    Column {
                        Text(
                            text = "عمر المريض بالسنوات *",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = patientAge,
                            onValueChange = { viewModel.setPatientAge(it) },
                            placeholder = { Text("مثال: 25", fontSize = 13.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            modifier = Modifier
                                .width(120.dp)
                                .testTag("patient_age_input")
                        )
                    }

                    // Select Specialty Dropdown
                    Column {
                        Text(
                            text = "العيادة / التخصص *",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedSpecialty?.name ?: "اختر العيادة الطبية",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = { specialtyDropdownExpanded = !specialtyDropdownExpanded }) {
                                        Icon(Icons.Default.ArrowDropDown, "Expand")
                                    }
                                },
                                leadingIcon = { Icon(Icons.Default.MedicalServices, null, tint = MaterialTheme.colorScheme.primary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { specialtyDropdownExpanded = true }
                                    .testTag("specialty_dropdown")
                            )

                            DropdownMenu(
                                expanded = specialtyDropdownExpanded,
                                onDismissRequest = { specialtyDropdownExpanded = false },
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .testTag("specialty_menu")
                            ) {
                                specialties.forEach { specialty ->
                                    DropdownMenuItem(
                                        text = { Text(specialty.name, fontSize = 13.sp) },
                                        onClick = {
                                            viewModel.setSelectedSpecialty(specialty)
                                            specialtyDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Select Doctor Dropdown (Filtered)
                    Column {
                        Text(
                            text = "الطبيب المعالج *",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedDoctor?.name ?: "اختر الطبيب",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = { doctorDropdownExpanded = !doctorDropdownExpanded }) {
                                        Icon(Icons.Default.ArrowDropDown, "Expand")
                                    }
                                },
                                leadingIcon = { Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { doctorDropdownExpanded = true }
                                    .testTag("doctor_dropdown")
                            )

                            DropdownMenu(
                                expanded = doctorDropdownExpanded,
                                onDismissRequest = { doctorDropdownExpanded = false },
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .testTag("doctor_menu")
                            ) {
                                doctorsFiltered.forEach { doctor ->
                                    DropdownMenuItem(
                                        text = { Text(doctor.name + " (" + doctor.title.take(15) + "...)", fontSize = 13.sp) },
                                        onClick = {
                                            viewModel.setSelectedDoctor(doctor)
                                            doctorDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. SELECTING DATE (Horizontal Strip)
            Text(
                text = "اختر تاريخ الزيارة *",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(calendarDates) { dateString ->
                    // Parse day and name for display
                    val isSelected = dateString == bookingDate
                    val cal = Calendar.getInstance()
                    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale("ar", "PS"))
                    val parsedDate = formatter.parse(dateString)
                    cal.time = parsedDate!!

                    val dayName = SimpleDateFormat("EEEE", Locale("ar", "PS")).format(cal.time)
                    val dayNum = SimpleDateFormat("d", Locale("ar", "PS")).format(cal.time)
                    val monthName = SimpleDateFormat("MMM", Locale("ar", "PS")).format(cal.time)

                    DateStripItem(
                        dayName = dayName,
                        dayNum = dayNum,
                        monthName = monthName,
                        isSelected = isSelected,
                        onClick = { viewModel.setBookingDate(dateString) },
                        modifier = Modifier.testTag("date_strip_item_$dateString")
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. SELECTING TIME SLOT
            Text(
                text = "اختر التوقيت المفضل *",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Custom Layout Grid for Time Slot Capsules
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Display in 4 columns / rows
                val chunks = availableTimeSlots.chunked(4)
                chunks.forEach { rowSlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowSlots.forEach { slot ->
                            val isSelected = slot == bookingTimeSlot
                            TimeCapsuleItem(
                                title = slot,
                                isSelected = isSelected,
                                onClick = { viewModel.setBookingTimeSlot(slot) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("time_slot_$slot")
                            )
                        }
                        // Fill extra spaces if any row has fewer elements than 4
                        if (rowSlots.size < 4) {
                            repeat(4 - rowSlots.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 5. ADDITIONAL MEDICAL NOTES
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ملاحظات طبية أو أعراض (اختياري)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = bookingNotes,
                        onValueChange = { viewModel.setBookingNotes(it) },
                        placeholder = { Text("أدخل أي أعراض تشعر بها أو ملاحظات تود إطلاع الطبيب عليها...", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.NoteAlt, null, tint = MaterialTheme.colorScheme.primary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(10.dp),
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("booking_notes_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 6. ACTION BUTTON
            Button(
                onClick = {
                    // Record details for receipt before reset
                    receiptDoctorName = selectedDoctor?.name ?: ""
                    receiptDate = bookingDate
                    receiptTimeSlot = bookingTimeSlot

                    viewModel.submitAppointment {
                        showSuccessReceipt = true
                    }
                },
                enabled = isFormValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = Color.LightGray
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 20.dp)
                    .testTag("submit_booking_button")
            ) {
                Text(
                    text = if (editingId != null) "تعديل وحفظ الموعد" else "تأكيد الحجز الطبي",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(36.dp))
        }

        // 7. SUCCESS RECEIPT OVERLAY WINDOW
        AnimatedVisibility(
            visible = showSuccessReceipt,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { /* Block taps */ },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .padding(16.dp)
                        .testTag("booking_receipt_dialog")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Success Badge
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Success",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (editingId != null) "تم تعديل الموعد بنجاح!" else "تم تأكيد الحجز بنجاح!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "تم حجز تذكرتك الطبية في عيادات مركز 7 أكتوبر الطبي، ونحن بانتظار زيارتك في الوقت المحدد.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Receipt Details
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.LightGray.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReceiptField(label = "الطبيب المعالج:", value = receiptDoctorName)
                            ReceiptField(label = "تاريخ الحجز:", value = receiptDate)
                            ReceiptField(label = "توقيت الحجز:", value = receiptTimeSlot)
                            ReceiptField(label = "طبيعة الموعد:", value = "زيارة عيادية استشارية")
                            ReceiptField(label = "حالة التذكرة:", value = "مؤكدة ومثبتة")
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                showSuccessReceipt = false
                                onBookingSuccess()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("close_receipt_button")
                        ) {
                            Text("الذهاب إلى مواعيدي", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DateStripItem(
    dayName: String,
    dayNum: String,
    monthName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .width(68.dp)
            .height(95.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = dayName.take(3), // Arabic days are beautiful when shortened
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dayNum,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = monthName,
                fontSize = 10.sp,
                color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color.LightGray
            )
        }
    }
}

@Composable
fun TimeCapsuleItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface
            )
            .border(
                width = 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ReceiptField(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(text = value, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
    }
}
