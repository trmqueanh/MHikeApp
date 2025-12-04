package com.example.mhike;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class ObservationAdapter extends ArrayAdapter<Observation> {

    public ObservationAdapter(@NonNull Context context, @NonNull List<Observation> observations) {
        super(context, 0, observations);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        Observation obs = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_observation, parent, false);
        }

        TextView tvObservation = convertView.findViewById(R.id.tvObservation);
        TextView tvObsTime = convertView.findViewById(R.id.tvObsTime);
        TextView tvComments = convertView.findViewById(R.id.tvComments);

        tvObservation.setText("📝 " + obs.getObservation());
        tvObsTime.setText("⏰ " + obs.getTime());
        tvComments.setText("💬 " + obs.getComment());

        return convertView;
    }
}
