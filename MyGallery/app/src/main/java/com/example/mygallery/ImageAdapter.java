package com.example.mygallery;

import android.content.Context;
import android.net.Uri; // Import
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;

import java.util.ArrayList; // Import
import java.util.Arrays; // Import

public class ImageAdapter extends BaseAdapter {

    private Context mContext;
    // Sử dụng ArrayList<Object> để chứa cả Integer (từ drawable) và Uri (từ bộ nhớ)
    private ArrayList<Object> mImageItems;

    // Sửa hàm khởi tạo
    public ImageAdapter(Context c, Integer[] imageIds) {
        mContext = c;
        mImageItems = new ArrayList<>(Arrays.asList(imageIds));
    }

    // Hàm mới để thêm ảnh từ Uri
    public void addImage(Uri uri) {
        mImageItems.add(uri);
        notifyDataSetChanged(); // Quan trọng: Báo cho GridView biết dữ liệu đã thay đổi
    }

    @Override
    public int getCount() {
        return mImageItems.size();
    }

    @Override
    public Object getItem(int position) {
        return mImageItems.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ImageView imageView;
        if (convertView == null) {
            imageView = new ImageView(mContext);
            imageView.setLayoutParams(new GridView.LayoutParams(250, 250));
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setPadding(8, 8, 8, 8);
        } else {
            imageView = (ImageView) convertView;
        }

        // Lấy item tại vị trí
        Object item = mImageItems.get(position);

        // Kiểm tra xem item là Integer (drawable) hay Uri (bộ nhớ)
        if (item instanceof Integer) {
            // Là ảnh từ drawable
            imageView.setImageResource((Integer) item);
        } else if (item instanceof Uri) {
            // Là ảnh từ bộ nhớ
            imageView.setImageURI((Uri) item);
        }

        return imageView;
    }
}