package com.example.dogadoptioncenter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class DogAdapter extends ArrayAdapter<Dog> {

    public DogAdapter(Context context, ArrayList<Dog> dogs) {
        super(context, 0, dogs);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.row_dog, parent, false);
        }

        Dog dog = getItem(position);

        TextView tvRowName = convertView.findViewById(R.id.tvRowName);
        TextView tvRowSize = convertView.findViewById(R.id.tvRowSize);
        TextView tvRowAge = convertView.findViewById(R.id.tvRowAge);
        TextView tvRowBreed = convertView.findViewById(R.id.tvRowBreed);

        tvRowName.setText(dog.getName());
        tvRowSize.setText(dog.getSize());
        tvRowBreed.setText(dog.getBreed());
        tvRowAge.setText(dog.getAge() + " שנים");

        return convertView;
    }
}