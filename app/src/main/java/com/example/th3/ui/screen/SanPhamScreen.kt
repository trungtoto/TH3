package com.example.th3.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.th3.data.model.SanPham
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SanPhamScreen(
    sanPhamList: List<SanPham>,
    loaiSanPhamMap: Map<String, String>,
    nhaCungCapMap: Map<String, String>,
    onFilter: (Int?, Int?) -> Unit,
    onStatistics: () -> Map<String, Int>,
    onProductClick: (SanPham) -> Unit = {}
) {
    var fromYear by remember { mutableStateOf<Int?>(null) }
    var toYear by remember { mutableStateOf<Int?>(null) }
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Filter section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Lọc theo thời gian",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = fromYear?.toString() ?: "",
                        onValueChange = { 
                            fromYear = it.toIntOrNull()
                            onFilter(fromYear, toYear)
                        },
                        label = { Text("Từ năm") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = toYear?.toString() ?: "",
                        onValueChange = { 
                            toYear = it.toIntOrNull()
                            onFilter(fromYear, toYear)
                        },
                        label = { Text("Đến năm") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Statistics section
        val statistics = onStatistics()
        if (statistics.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Thống kê theo danh mục",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    statistics.forEach { (category, count) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("$category:")
                            Text(
                                "$count sản phẩm",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // List of products
        if (sanPhamList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Không có dữ liệu")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sanPhamList) { sanPham ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProductClick(sanPham) },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Mã SP: ${sanPham.maSP}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tên: ${sanPham.tenSanPham}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Loại: ${loaiSanPhamMap[sanPham.maLoai] ?: sanPham.maLoai}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Nhà cung cấp: ${nhaCungCapMap[sanPham.maNhaCC] ?: sanPham.maNhaCC}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Ngày nhập: ${dateFormat.format(Date(sanPham.ngayNhap))}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Giá: ${String.format("%,.0f", sanPham.gia)} VNĐ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

