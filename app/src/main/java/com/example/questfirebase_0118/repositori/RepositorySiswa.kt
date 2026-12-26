package com.example.questfirebase_0118.repositori

import com.example.questfirebase_0118.modeldata.Siswa
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

interface RepositorySiswa {
    suspend fun getDataSiswa(): List<Siswa>
    suspend fun postDataSiswa(siswa: Siswa)
    suspend fun getSatuSiswa(id: Long): Siswa?
    suspend fun editSatuSiswa(id: Long, siswa: Siswa)
    suspend fun hapusSatuSiswa(id: Long)
}

class FirebaseRepositorySiswa : RepositorySiswa {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("siswa")

    override suspend fun getDataSiswa(): List<Siswa> {
        return try {
            collection.get().await().documents.map { doc ->
                val fallbackId = (doc.id.hashCode().toLong() and 0x7FFFFFFFL).takeIf { it != 0L } ?: 1L
                Siswa(
                    id = doc.getLong("id") ?: fallbackId,
                    nama = doc.getString("nama") ?: "",
                    alamat = doc.getString("alamat") ?: "",
                    telpon = doc.getString("telpon") ?: ""
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun postDataSiswa(siswa: Siswa) {
        val docRef = if (siswa.id == 0L) collection.document() else collection.document(siswa.id.toString())
        val generatedId = (docRef.id.hashCode().toLong() and 0x7FFFFFFFL).takeIf { it != 0L } ?: 1L
        val idFinal = siswa.id.takeIf { it != 0L } ?: generatedId
        val data = hashMapOf(
            "id" to idFinal,
            "nama" to siswa.nama.trim(),
            "alamat" to siswa.alamat.trim(),
            "telpon" to siswa.telpon.trim()
        )
        docRef.set(data).await()
    }

    override suspend fun getSatuSiswa(id: Long): Siswa? {
        return try {
            val matchedDoc = collection.whereEqualTo("id", id).get().await().documents.firstOrNull()
                ?: collection.document(id.toString()).get().await().takeIf { it.exists() }
            matchedDoc?.let { doc ->
                Siswa(
                    id = doc.getLong("id") ?: id,
                    nama = doc.getString("nama") ?: "",
                    alamat = doc.getString("alamat") ?: "",
                    telpon = doc.getString("telpon") ?: ""
                )
            }
        } catch (e: Exception) {
            println("Gagal baca data siswa : ${e.message}")
            null
        }
    }

    override suspend fun editSatuSiswa(id: Long, siswa: Siswa) {
        val existingDoc = collection.whereEqualTo("id", id).get().await().documents.firstOrNull()
        val docRef = existingDoc?.reference ?: collection.document(id.toString())
        val data = hashMapOf(
            "id" to id,
            "nama" to siswa.nama.trim(),
            "alamat" to siswa.alamat.trim(),
            "telpon" to siswa.telpon.trim()
        )
        docRef.set(data).await()
    }

    override suspend fun hapusSatuSiswa(id: Long) {
        val existingDoc = collection.whereEqualTo("id", id).get().await().documents.firstOrNull()
        val docRef = existingDoc?.reference ?: collection.document(id.toString())
        docRef.delete().await()
    }
}
