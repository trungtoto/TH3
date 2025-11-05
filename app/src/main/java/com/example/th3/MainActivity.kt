package com.example.th3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.th3.data.repository.FirebaseRepository
import com.example.th3.data.model.*
import com.example.th3.ui.dialog.AddEditSanPhamDialog
import com.example.th3.ui.screen.LoaiSanPhamScreen
import com.example.th3.ui.screen.SanPhamScreen
import com.example.th3.ui.theme.TH3Theme
import java.util.*

class MainActivity : ComponentActivity() {
    private val repository = FirebaseRepository()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        try {
            // Initialize sample data
            repository.initializeSampleData()
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Lỗi khởi tạo dữ liệu mẫu", e)
        }
        
        setContent {
            TH3Theme {
                MainScreen(repository)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(repository: FirebaseRepository) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var selectedProductForEdit by remember { mutableStateOf<SanPham?>(null) }
    
    // Collect data from Firebase
    val allLoaiSanPham = repository.getAllLoaiSanPham().collectAsState(initial = emptyList())
    val allNhaCungCap = repository.getAllNhaCungCap().collectAsState(initial = emptyList())
    val allSanPham = repository.getAllSanPham().collectAsState(initial = emptyList())
    
    // Filtered and sorted data
    var filteredLoaiSanPham by remember { mutableStateOf<List<LoaiSanPham>>(emptyList()) }
    var filteredSanPham by remember { mutableStateOf<List<SanPham>>(emptyList()) }
    var fromYearFilter by remember { mutableStateOf<Int?>(null) }
    var toYearFilter by remember { mutableStateOf<Int?>(null) }
    
    // Search state for LoaiSanPham
    var searchText by remember { mutableStateOf("") }
    var selectedCategories by remember { mutableStateOf<Set<String>>(emptySet()) }
    
    // Update filtered LoaiSanPham when data or search changes
    LaunchedEffect(allLoaiSanPham.value, searchText, selectedCategories) {
        var filtered = allLoaiSanPham.value
        
        // Filter by search text
        if (searchText.isNotBlank()) {
            filtered = filtered.filter { 
                it.tenLoai.contains(searchText, ignoreCase = true) 
            }
        }
        
        // Filter by categories
        if (selectedCategories.isNotEmpty()) {
            filtered = filtered.filter { loai ->
                loai.danhMuc.any { it in selectedCategories }
            }
        }
        
        filteredLoaiSanPham = filtered
    }
    
    // Update filtered and sorted SanPham when data or filters change
    LaunchedEffect(allSanPham.value, fromYearFilter, toYearFilter) {
        var filtered = allSanPham.value
        
        // Filter by year range
        if (fromYearFilter != null || toYearFilter != null) {
            filtered = filtered.filter { sanPham ->
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = sanPham.ngayNhap
                val year = calendar.get(Calendar.YEAR)
                
                val fromMatch = fromYearFilter == null || year >= fromYearFilter!!
                val toMatch = toYearFilter == null || year <= toYearFilter!!
                
                fromMatch && toMatch
            }
        }
        
        // Sort: by ngayNhap descending, then by gia descending
        filtered = filtered.sortedWith(
            compareByDescending<SanPham> { it.ngayNhap }
                .thenByDescending { it.gia }
        )
        
        filteredSanPham = filtered
    }
    
    // Create maps for display
    val loaiSanPhamMap = remember(allLoaiSanPham.value) {
        allLoaiSanPham.value.associate { it.maLoai to it.tenLoai }
    }
    
    val nhaCungCapMap = remember(allNhaCungCap.value) {
        allNhaCungCap.value.associate { it.maNhaCC to it.hoTen }
    }
    
    // Calculate statistics
    val calculateStatistics: () -> Map<String, Int> = {
        val loaiMap = allLoaiSanPham.value.associate { it.maLoai to it.danhMuc }
        val stats = mutableMapOf<String, Int>()
        
        filteredSanPham.forEach { sanPham ->
            val categories = loaiMap[sanPham.maLoai] ?: emptyList()
            categories.forEach { category ->
                stats[category] = stats.getOrDefault(category, 0) + 1
            }
        }
        
        stats
    }
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    label = { Text("Loại sản phẩm") },
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                    label = { Text("Sản phẩm") },
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 }
                )
            }
        },
        floatingActionButton = {
            if (selectedTabIndex == 1) {
                FloatingActionButton(
                    onClick = {
                        selectedProductForEdit = null
                        showAddProductDialog = true
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Thêm sản phẩm")
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTabIndex) {
                0 -> LoaiSanPhamScreen(
                    loaiSanPhamList = filteredLoaiSanPham,
                    onSearch = { text, categories ->
                        searchText = text
                        selectedCategories = categories
                    }
                )
                1 -> SanPhamScreen(
                    sanPhamList = filteredSanPham,
                    loaiSanPhamMap = loaiSanPhamMap,
                    nhaCungCapMap = nhaCungCapMap,
                    onFilter = { fromYear, toYear ->
                        fromYearFilter = fromYear
                        toYearFilter = toYear
                    },
                    onStatistics = calculateStatistics,
                    onProductClick = { sanPham ->
                        selectedProductForEdit = sanPham
                        showAddProductDialog = true
                    }
                )
            }
        }
    }
    
    // Show add/edit dialog
    if (showAddProductDialog) {
        AddEditSanPhamDialog(
            sanPham = selectedProductForEdit,
            loaiSanPhamList = allLoaiSanPham.value.map { it.maLoai to it.tenLoai },
            nhaCungCapList = allNhaCungCap.value.map { it.maNhaCC to it.hoTen },
            existingProducts = allSanPham.value, // Truyền danh sách sản phẩm để generate mã
            onDismiss = {
                showAddProductDialog = false
                selectedProductForEdit = null
            },
            onSave = { sanPham ->
                if (selectedProductForEdit == null) {
                    repository.addSanPham(sanPham)
                } else {
                    repository.updateSanPham(sanPham)
                }
            }
        )
    }
}
