package com.example.quanlythuvien.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.model.TheLoai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TheLoaiAdapter extends BaseAdapter {

    public interface OnTuyChonListener {
        void onTuyChon(View anchor, TheLoai theLoai);
    }

    private final Context context;
    private final OnTuyChonListener listener;
    private final List<TheLoai> list = new ArrayList<>();
    private final Map<Integer, Integer> soDauSach = new HashMap<>();

    public TheLoaiAdapter(Context context, OnTuyChonListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setData(List<TheLoai> data, Map<Integer, Integer> soDauSachTheoTheLoai) {
        list.clear();
        list.addAll(data);
        soDauSach.clear();
        soDauSach.putAll(soDauSachTheoTheLoai);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public TheLoai getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return list.get(position).getMaTheLoai();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_the_loai, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        TheLoai theLoai = getItem(position);
        String moTa = theLoai.getMoTa();
        Integer soSach = soDauSach.get(theLoai.getMaTheLoai());

        holder.tvTen.setText(theLoai.getTenTheLoai());
        holder.tvMoTa.setText(moTa);
        holder.tvMoTa.setVisibility(moTa == null || moTa.isEmpty() ? View.GONE : View.VISIBLE);
        holder.tvSoDauSach.setText(context.getString(R.string.so_dau_sach, soSach == null ? 0 : soSach));
        holder.btnTuyChon.setContentDescription(
                context.getString(R.string.mo_ta_nut_tuy_chon, theLoai.getTenTheLoai()));
        holder.btnTuyChon.setOnClickListener(v -> listener.onTuyChon(v, theLoai));
        return convertView;
    }

    private static class ViewHolder {
        final TextView tvTen;
        final TextView tvMoTa;
        final TextView tvSoDauSach;
        final ImageButton btnTuyChon;

        ViewHolder(View view) {
            tvTen = view.findViewById(R.id.tvTenTheLoai);
            tvMoTa = view.findViewById(R.id.tvMoTa);
            tvSoDauSach = view.findViewById(R.id.tvSoDauSach);
            btnTuyChon = view.findViewById(R.id.btnTuyChon);
        }
    }
}
