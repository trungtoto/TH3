package com.example.th3.data.model

data class NhaCungCap(
    val maNhaCC: String = "",
    val hoTen: String = "",
    val email: String = "",
    val diaChi: String = ""
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "maNhaCC" to maNhaCC,
            "hoTen" to hoTen,
            "email" to email,
            "diaChi" to diaChi
        )
    }

    companion object {
        fun fromMap(map: Map<String, Any>): NhaCungCap {
            return NhaCungCap(
                maNhaCC = map["maNhaCC"] as? String ?: "",
                hoTen = map["hoTen"] as? String ?: "",
                email = map["email"] as? String ?: "",
                diaChi = map["diaChi"] as? String ?: ""
            )
        }
    }
}

