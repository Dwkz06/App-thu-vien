package com.example.quanlythuvien.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.model.Sach;
import com.example.quanlythuvien.utils.BookCoverHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Custom BaseAdapter ap dung mau ViewHolder cho danh sach dau sach man hinh Doc gia.
 */
public class SachDocGiaAdapter extends BaseAdapter {

    private final Context context;
    private final int layoutId;
    private final List<Sach> danhSachSach;
    private final LayoutInflater inflater;
    private final Map<Integer, String> mapTenTheLoai;

    public SachDocGiaAdapter(Context context, int layoutId, List<Sach> danhSachSach) {
        this.context = context;
        this.layoutId = layoutId;
        this.danhSachSach = danhSachSach;
        this.inflater = LayoutInflater.from(context);
        this.mapTenTheLoai = new HashMap<>();
    }

    public void setTenTheLoaiMap(Map<Integer, String> mapMoi) {
        mapTenTheLoai.clear();
        if (mapMoi != null) {
            mapTenTheLoai.putAll(mapMoi);
        }
    }

    @Override
    public int getCount() {
        return danhSachSach != null ? danhSachSach.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return danhSachSach.get(position);
    }

    @Override
    public long getItemId(int position) {
        return danhSachSach.get(position).getMaSach();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(layoutId, parent, false);
            holder = new ViewHolder();
            holder.imgAnhBia = convertView.findViewById(R.id.img_anh_bia_sach);
            holder.tvTenSach = convertView.findViewById(R.id.tv_ten_sach);
            holder.tvTacGiaMaCode = convertView.findViewById(R.id.tv_tac_gia_ma_code);
            holder.tvTheLoai = convertView.findViewById(R.id.tv_the_loai_sach);
            holder.tvTinhTrangKho = convertView.findViewById(R.id.tv_tinh_trang_kho);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Sach sach = danhSachSach.get(position);
        holder.imgAnhBia.setImageResource(
                BookCoverHelper.resolveCoverDrawable(context, sach.getAnhBia())
        );
        holder.tvTenSach.setText(sach.getTenSach());

        String tacGia = sach.getTacGia() != null ? sach.getTacGia() : "";
        String maCode = sach.getMaCode() != null ? sach.getMaCode() : "";
        holder.tvTacGiaMaCode.setText(tacGia + " • " + maCode);

        String tenTheLoai = context.getString(R.string.goi3_category_unknown);
        if (sach.getMaTheLoai() != null && mapTenTheLoai.containsKey(sach.getMaTheLoai())) {
            tenTheLoai = mapTenTheLoai.get(sach.getMaTheLoai());
        }
        holder.tvTheLoai.setText(tenTheLoai);

        if (sach.getSoLuongCon() > 0) {
            holder.tvTinhTrangKho.setText(context.getString(
                    R.string.goi3_stock_available,
                    sach.getSoLuongCon(),
                    sach.getTongSoLuong()
            ));
            holder.tvTinhTrangKho.setTextColor(ContextCompat.getColor(context, R.color.colorSuccess));
            holder.tvTinhTrangKho.setBackgroundResource(R.drawable.bg_stock_ok_goi3);
        } else {
            holder.tvTinhTrangKho.setText(context.getString(
                    R.string.goi3_stock_out,
                    sach.getTongSoLuong()
            ));
            holder.tvTinhTrangKho.setTextColor(ContextCompat.getColor(context, R.color.colorDanger));
            holder.tvTinhTrangKho.setBackgroundResource(R.drawable.bg_stock_out_goi3);
        }

        return convertView;
    }

    private static class ViewHolder {
        ImageView imgAnhBia;
        TextView tvTenSach;
        TextView tvTacGiaMaCode;
        TextView tvTheLoai;
        TextView tvTinhTrangKho;
    }
}
