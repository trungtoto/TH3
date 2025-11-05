package com.example.th3.data.model

data class SanPham(
    val maSP: String = "",
    val maLoai: String = "",
    val maNhaCC: String = "",
    val tenSanPham: String = "",
    val ngayNhap: Long = 0L, // Timestamp in milliseconds
    val gia: Double = 0.0
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "maSP" to maSP,
            "maLoai" to maLoai,
            "maNhaCC" to maNhaCC,
            "tenSanPham" to tenSanPham,
            "ngayNhap" to ngayNhap,
            "gia" to gia
        )
    }

    companion object {
        fun fromMap(map: Map<String, Any>): SanPham {
            return SanPham(
                maSP = map["maSP"] as? String ?: "",
                maLoai = map["maLoai"] as? String ?: "",
                maNhaCC = map["maNhaCC"] as? String ?: "",
                tenSanPham = map["tenSanPham"] as? String ?: "",
                ngayNhap = (map["ngayNhap"] as? Long) ?: 0L,
                gia = (map["gia"] as? Number)?.toDouble() ?: 0.0
            )
        }
    }
}

