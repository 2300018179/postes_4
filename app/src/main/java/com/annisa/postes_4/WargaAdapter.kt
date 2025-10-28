package com.annisa.postes_4

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WargaAdapter(
    private var wargaList: List<WargaEntity>,
    private val listener: OnAdapterListener
) : RecyclerView.Adapter<WargaAdapter.WargaViewHolder>() {

    inner class WargaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNama)
        val tvNik: TextView = view.findViewById(R.id.tvNik)
        val tvAlamat: TextView = view.findViewById(R.id.tvAlamat)
        val btnEdit: Button = view.findViewById(R.id.btnEdit)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WargaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_item_warga, parent, false)
        return WargaViewHolder(view)
    }

    override fun onBindViewHolder(holder: WargaViewHolder, position: Int) {
        val warga = wargaList[position]
        holder.tvNama.text = warga.nama
        holder.tvNik.text = warga.nik
        holder.tvAlamat.text = "${warga.desa}, ${warga.kecamatan}, ${warga.kabupaten}"

        holder.btnEdit.setOnClickListener {
            listener.onEdit(warga)
        }

        holder.btnDelete.setOnClickListener {
            listener.onDelete(warga)
        }
    }

    override fun getItemCount(): Int = wargaList.size

    fun updateData(newList: List<WargaEntity>) {
        wargaList = newList
        notifyDataSetChanged()
    }

    interface OnAdapterListener {
        fun onEdit(warga: WargaEntity)
        fun onDelete(warga: WargaEntity)
    }
}
