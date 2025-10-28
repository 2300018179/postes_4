package com.annisa.postes_4

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.annisa.postes_4.AppDatabase
import com.annisa.postes_4.R
import com.annisa.postes_4.WargaAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), WargaAdapter.OnAdapterListener {

    private lateinit var db: AppDatabase
    private lateinit var adapter: WargaAdapter

    private lateinit var etNama: EditText
    private lateinit var etNik: EditText
    private lateinit var etKabupaten: EditText
    private lateinit var etKecamatan: EditText
    private lateinit var etDesa: EditText
    private lateinit var etRt: EditText
    private lateinit var etRw: EditText
    private lateinit var rgGender: RadioGroup
    private lateinit var spStatus: Spinner
    private lateinit var btnSimpan: Button
    private lateinit var btnReset: Button
    private lateinit var rvWarga: RecyclerView
    private lateinit var tvKosong: TextView

    private var wargaId: Int = 0 // Untuk mode update data

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = AppDatabase.getDatabase(this)

        etNama = findViewById(R.id.etNama)
        etNik = findViewById(R.id.etNik)
        etKabupaten = findViewById(R.id.etKabupaten)
        etKecamatan = findViewById(R.id.etKecamatan)
        etDesa = findViewById(R.id.etDesa)
        etRt = findViewById(R.id.etRt)
        etRw = findViewById(R.id.etRw)
        rgGender = findViewById(R.id.rgGender)
        spStatus = findViewById(R.id.spStatus)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnReset = findViewById(R.id.btnReset)
        rvWarga = findViewById(R.id.rvWarga)
        tvKosong = findViewById(R.id.tvKosong)

        spStatus.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Belum Menikah", "Menikah", "Cerai")
        )

        adapter = WargaAdapter(emptyList(), this)
        rvWarga.layoutManager = LinearLayoutManager(this)
        rvWarga.adapter = adapter

        db.wargaDao().getAll().observe(this) { data ->
            adapter.updateData(data)
            cekDataKosong(data)
        }

        btnSimpan.setOnClickListener { simpanData() }
        btnReset.setOnClickListener { resetData() }
    }

    private fun cekDataKosong(data: List<WargaEntity>) {
        if (data.isEmpty()) {
            tvKosong.visibility = View.VISIBLE
            rvWarga.visibility = View.GONE
        } else {
            tvKosong.visibility = View.GONE
            rvWarga.visibility = View.VISIBLE
        }
    }

    private fun simpanData() {
        val gender = when (rgGender.checkedRadioButtonId) {
            R.id.rbLaki -> "Laki-Laki"
            R.id.rbPerempuan -> "Perempuan"
            else -> ""
        }

        if (etNama.text.isEmpty() || etNik.text.isEmpty() || gender.isEmpty()) {
            Toast.makeText(this, "Lengkapi data wajib!", Toast.LENGTH_SHORT).show()
            return
        }

        val warga = WargaEntity(
            id = wargaId,
            nama = etNama.text.toString(),
            nik = etNik.text.toString(),
            kabupaten = etKabupaten.text.toString(),
            kecamatan = etKecamatan.text.toString(),
            desa = etDesa.text.toString(),
            rt = etRt.text.toString(),
            rw = etRw.text.toString(),
            jenisKelamin = gender,
            statusPernikahan = spStatus.selectedItem.toString()
        )

        CoroutineScope(Dispatchers.IO).launch {
            if (wargaId == 0) {
                db.wargaDao().insert(warga)
            } else {
                db.wargaDao().update(warga)
            }
        }

        Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
        clearInput()
    }

    private fun resetData() {
        CoroutineScope(Dispatchers.IO).launch {
            db.wargaDao().deleteAll()
        }
        Toast.makeText(this, "Semua data dihapus!", Toast.LENGTH_SHORT).show()
    }

    private fun clearInput() {
        etNama.text.clear()
        etNik.text.clear()
        etKabupaten.text.clear()
        etKecamatan.text.clear()
        etDesa.text.clear()
        etRt.text.clear()
        etRw.text.clear()
        rgGender.clearCheck()
        spStatus.setSelection(0)
        wargaId = 0
        btnSimpan.text = "SIMPAN DATA"
    }

    override fun onEdit(warga: WargaEntity) {
        wargaId = warga.id
        etNama.setText(warga.nama)
        etNik.setText(warga.nik)
        etKabupaten.setText(warga.kabupaten)
        etKecamatan.setText(warga.kecamatan)
        etDesa.setText(warga.desa)
        etRt.setText(warga.rt)
        etRw.setText(warga.rw)
        rgGender.check(if (warga.jenisKelamin == "Laki-Laki") R.id.rbLaki else R.id.rbPerempuan)
        spStatus.setSelection((spStatus.adapter as ArrayAdapter<String>).getPosition(warga.statusPernikahan))

        btnSimpan.text = "UPDATE"
    }

    override fun onDelete(warga: WargaEntity) {
        CoroutineScope(Dispatchers.IO).launch {
            db.wargaDao().delete(warga)
        }
        Toast.makeText(this, "Data dihapus", Toast.LENGTH_SHORT).show()
    }
}
