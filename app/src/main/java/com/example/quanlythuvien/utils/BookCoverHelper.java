package com.example.quanlythuvien.utils;

import android.content.Context;

import com.example.quanlythuvien.R;

/**
 * Tien ich nap anh bia sach tu ten tai nguyen drawable luu dang TEXT trong SQLite
 * (vi du: "img_book_01") bang getResources().getIdentifier(...).
 * Neu chua co tai nguyen tuong ung se tu dong dung anh du phong cua Goi 3.
 */
public final class BookCoverHelper {

    private BookCoverHelper() {
    }

    public static int resolveCoverDrawable(Context context, String tenAnhBia) {
        if (context == null || tenAnhBia == null || tenAnhBia.trim().isEmpty()) {
            return R.drawable.bg_book_placeholder_goi3;
        }
        int resId = context.getResources().getIdentifier(
                tenAnhBia.trim(),
                "drawable",
                context.getPackageName()
        );
        if (resId != 0) {
            return resId;
        }
        return R.drawable.bg_book_placeholder_goi3;
    }
}
