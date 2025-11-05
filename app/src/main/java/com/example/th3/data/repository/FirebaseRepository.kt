package com.example.th3.data.repository

import android.util.Log
import com.example.th3.data.model.LoaiSanPham
import com.example.th3.data.model.NhaCungCap
import com.example.th3.data.model.SanPham
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.GenericTypeIndicator
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirebaseRepository {
    private val firebaseDatabase: FirebaseDatabase
    
    init {
        // Enable persistence FIRST, before getting any references
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        } catch (e: Exception) {
            Log.w("FirebaseRepository", "Persistence already enabled or error: ${e.message}")
        }
        
        firebaseDatabase = FirebaseDatabase.getInstance()
    }
    
    private val database: DatabaseReference = firebaseDatabase.reference
    
    // Loại sản phẩm
    private val loaiSanPhamRef: DatabaseReference = database.child("loaiSanPham")
    // Nhà cung cấp
    private val nhaCungCapRef: DatabaseReference = database.child("nhaCungCap")
    // Sản phẩm
    private val sanPhamRef: DatabaseReference = database.child("sanPham")

    // ========== Loại sản phẩm ==========
    fun getAllLoaiSanPham(): Flow<List<LoaiSanPham>> = callbackFlow {
        try {
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    try {
                        val typeIndicator = object : GenericTypeIndicator<HashMap<String, Any>>() {}
                        val list = snapshot.children.mapNotNull { child ->
                            try {
                                val map = child.getValue(typeIndicator)
                                map?.let { LoaiSanPham.fromMap(it) }
                            } catch (e: Exception) {
                                Log.e("FirebaseRepository", "Lỗi parse loại sản phẩm: ${e.message}")
                                null
                            }
                        }
                        trySend(list)
                    } catch (e: Exception) {
                        Log.e("FirebaseRepository", "Lỗi xử lý dữ liệu loại sản phẩm: ${e.message}")
                        trySend(emptyList())
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseRepository", "Lỗi đọc loại sản phẩm: ${error.message}, Code: ${error.code}")
                    try {
                        trySend(emptyList())
                    } catch (e: Exception) {
                        // Flow might be closed already, ignore
                    }
                    try {
                        close(error.toException())
                    } catch (e: Exception) {
                        // Already closed, ignore
                    }
                }
            }
            loaiSanPhamRef.addValueEventListener(listener)
            awaitClose { 
                try {
                    loaiSanPhamRef.removeEventListener(listener)
                } catch (e: Exception) {
                    Log.e("FirebaseRepository", "Lỗi remove listener", e)
                }
            }
        } catch (e: Exception) {
            Log.e("FirebaseRepository", "Lỗi khởi tạo listener loại sản phẩm: ${e.message}", e)
            trySend(emptyList())
            close(e)
        }
    }

    fun addLoaiSanPham(loaiSanPham: LoaiSanPham) {
        loaiSanPhamRef.child(loaiSanPham.maLoai).setValue(loaiSanPham.toMap())
            .addOnSuccessListener {
                Log.d("FirebaseRepository", "Thêm loại sản phẩm thành công: ${loaiSanPham.maLoai}")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseRepository", "Lỗi thêm loại sản phẩm: ${loaiSanPham.maLoai}", e)
            }
    }

    // ========== Nhà cung cấp ==========
    fun getAllNhaCungCap(): Flow<List<NhaCungCap>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val typeIndicator = object : GenericTypeIndicator<HashMap<String, Any>>() {}
                val list = snapshot.children.mapNotNull { child ->
                    try {
                        val map = child.getValue(typeIndicator)
                        map?.let { NhaCungCap.fromMap(it) }
                    } catch (e: Exception) {
                        Log.e("FirebaseRepository", "Lỗi parse nhà cung cấp: ${e.message}")
                        null
                    }
                }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseRepository", "Lỗi đọc nhà cung cấp: ${error.message}, Code: ${error.code}")
                try {
                    trySend(emptyList())
                } catch (e: Exception) {
                    // Ignore
                }
                try {
                    close(error.toException())
                } catch (e: Exception) {
                    // Already closed, ignore
                }
            }
        }
        nhaCungCapRef.addValueEventListener(listener)
        awaitClose { nhaCungCapRef.removeEventListener(listener) }
    }

    fun addNhaCungCap(nhaCungCap: NhaCungCap) {
        nhaCungCapRef.child(nhaCungCap.maNhaCC).setValue(nhaCungCap.toMap())
            .addOnSuccessListener {
                Log.d("FirebaseRepository", "Thêm nhà cung cấp thành công: ${nhaCungCap.maNhaCC}")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseRepository", "Lỗi thêm nhà cung cấp: ${nhaCungCap.maNhaCC}", e)
            }
    }

    // ========== Sản phẩm ==========
    fun getAllSanPham(): Flow<List<SanPham>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val typeIndicator = object : GenericTypeIndicator<HashMap<String, Any>>() {}
                val list = snapshot.children.mapNotNull { child ->
                    try {
                        val map = child.getValue(typeIndicator)
                        map?.let { SanPham.fromMap(it) }
                    } catch (e: Exception) {
                        Log.e("FirebaseRepository", "Lỗi parse sản phẩm: ${e.message}")
                        null
                    }
                }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseRepository", "Lỗi đọc sản phẩm: ${error.message}, Code: ${error.code}")
                try {
                    trySend(emptyList())
                } catch (e: Exception) {
                    // Ignore
                }
                try {
                    close(error.toException())
                } catch (e: Exception) {
                    // Already closed, ignore
                }
            }
        }
        sanPhamRef.addValueEventListener(listener)
        awaitClose { sanPhamRef.removeEventListener(listener) }
    }

    fun addSanPham(sanPham: SanPham) {
        sanPhamRef.child(sanPham.maSP).setValue(sanPham.toMap())
            .addOnSuccessListener {
                Log.d("FirebaseRepository", "Thêm sản phẩm thành công: ${sanPham.maSP}")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseRepository", "Lỗi thêm sản phẩm: ${sanPham.maSP}", e)
            }
    }

    fun updateSanPham(sanPham: SanPham) {
        sanPhamRef.child(sanPham.maSP).setValue(sanPham.toMap())
            .addOnSuccessListener {
                Log.d("FirebaseRepository", "Cập nhật sản phẩm thành công: ${sanPham.maSP}")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseRepository", "Lỗi cập nhật sản phẩm: ${sanPham.maSP}", e)
            }
    }

    fun deleteSanPham(maSP: String) {
        sanPhamRef.child(maSP).removeValue()
    }

    // ========== Initialize sample data ==========
    fun initializeSampleData() {
        Log.d("FirebaseRepository", "Bắt đầu khởi tạo dữ liệu mẫu...")
        
        // Check if data already exists
        loaiSanPhamRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists() || snapshot.children.count() == 0) {
                    Log.d("FirebaseRepository", "Chưa có dữ liệu, đang thêm dữ liệu mẫu...")
                    addSampleData()
                } else {
                    Log.d("FirebaseRepository", "Đã có dữ liệu, bỏ qua khởi tạo")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseRepository", "Lỗi kiểm tra dữ liệu: ${error.message}")
                // Thử thêm dữ liệu mẫu nếu có lỗi
                addSampleData()
            }
        })
    }
    
    private fun addSampleData() {
        // Add sample LoaiSanPham
        val loai1 = LoaiSanPham("LSP001", "Laptop Gaming", listOf("laptop"))
        val loai2 = LoaiSanPham("LSP002", "Laptop Văn phòng", listOf("laptop"))
        val loai3 = LoaiSanPham("LSP003", "Điện thoại Android", listOf("điện thoại"))
        val loai4 = LoaiSanPham("LSP004", "Điện thoại iOS", listOf("điện thoại"))
        val loai5 = LoaiSanPham("LSP005", "Tai nghe", listOf("phụ kiện"))
        val loai6 = LoaiSanPham("LSP006", "Sạc dự phòng", listOf("phụ kiện"))
        val loai7 = LoaiSanPham("LSP007", "Laptop Đồ họa", listOf("laptop"))
        
        addLoaiSanPham(loai1)
        addLoaiSanPham(loai2)
        addLoaiSanPham(loai3)
        addLoaiSanPham(loai4)
        addLoaiSanPham(loai5)
        addLoaiSanPham(loai6)
        addLoaiSanPham(loai7)

        // Add sample NhaCungCap
        val ncc1 = NhaCungCap("NCC001", "Công ty ABC", "abc@example.com", "123 Đường ABC, Quận 1, TP.HCM")
        val ncc2 = NhaCungCap("NCC002", "Công ty XYZ", "xyz@example.com", "456 Đường XYZ, Quận 2, TP.HCM")
        val ncc3 = NhaCungCap("NCC003", "Công ty DEF", "def@example.com", "789 Đường DEF, Quận 3, TP.HCM")
        val ncc4 = NhaCungCap("NCC004", "Công ty GHI", "ghi@example.com", "321 Đường GHI, Quận 4, TP.HCM")
        
        addNhaCungCap(ncc1)
        addNhaCungCap(ncc2)
        addNhaCungCap(ncc3)
        addNhaCungCap(ncc4)
        
        Log.d("FirebaseRepository", "Đã gửi yêu cầu thêm dữ liệu mẫu")
    }
}

