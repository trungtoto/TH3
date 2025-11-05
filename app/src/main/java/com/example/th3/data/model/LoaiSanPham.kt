package com.example.th3.data.model

data class LoaiSanPham(
    val maLoai: String = "",
    val tenLoai: String = "",
    val danhMuc: List<String> = emptyList() // ["laptop", "điện thoại", "phụ kiện"]
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "maLoai" to maLoai,
            "tenLoai" to tenLoai,
            "danhMuc" to danhMuc
        )
    }

    companion object {
        fun fromMap(map: Map<String, Any>): LoaiSanPham {
            return LoaiSanPham(
                maLoai = map["maLoai"] as? String ?: "",
                tenLoai = map["tenLoai"] as? String ?: "",
                danhMuc = (map["danhMuc"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            )
        }
    }
}

