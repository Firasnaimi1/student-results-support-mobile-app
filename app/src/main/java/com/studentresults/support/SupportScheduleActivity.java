package com.studentresults.support;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class SupportScheduleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.bilal_activity_support_schedule);

        String email = getIntent().getStringExtra(firas_LoginActivity.EXTRA_EMAIL);

        RecyclerView recyclerView = findViewById(R.id.rvSupportSchedule);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new RequestAdapter(AppRepository.requests()));

        findViewById(R.id.btnMyResults).setOnClickListener(v -> {
            Intent intent = new Intent(this, ResultsActivity.class);
            if (email != null) {
                intent.putExtra(firas_LoginActivity.EXTRA_EMAIL, email);
            }
            startActivity(intent);
            finish();
        });
    }

    private static final class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {
        private final List<AppRepository.SupportRequest> requests;

        RequestAdapter(List<AppRepository.SupportRequest> requests) {
            this.requests = requests;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.bilal_item_support, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            AppRepository.SupportRequest request = requests.get(position);
            holder.subject.setText(request.subject);

            int background;
            int foreground;
            int label;
            switch (request.status) {
                case AppRepository.SupportRequest.ACCEPTED:
                    background = R.color.success_soft;
                    foreground = R.color.success;
                    label = R.string.status_accepted;
                    break;
                case AppRepository.SupportRequest.REFUSED:
                    background = R.color.danger_soft;
                    foreground = R.color.danger;
                    label = R.string.status_refused;
                    break;
                default:
                    background = R.color.warning_soft;
                    foreground = R.color.warning_text;
                    label = R.string.status_pending;
                    break;
            }

            holder.statusCard.setCardBackgroundColor(
                    ContextCompat.getColor(holder.itemView.getContext(), background));
            holder.status.setText(ContextCompat.getColor(holder.itemView.getContext(), foreground));
            holder.status.setText(label);

            if (TextUtils.isEmpty(request.date) || TextUtils.isEmpty(request.time)) {
                holder.dateTime.setVisibility(View.GONE);
            } else {
                holder.dateTime.setVisibility(View.VISIBLE);
                holder.dateTime.setText(holder.itemView.getContext()
                        .getString(R.string.date_time_format, request.date, request.time));
            }
        }

        @Override
        public int getItemCount() {
            return requests.size();
        }

        static final class ViewHolder extends RecyclerView.ViewHolder {
            final TextView subject;
            final MaterialCardView statusCard;
            final TextView status;
            final TextView dateTime;

            ViewHolder(View itemView) {
                super(itemView);
                subject = itemView.findViewById(R.id.tvSubject);
                statusCard = itemView.findViewById(R.id.cardStatus);
                status = itemView.findViewById(R.id.tvStatus);
                dateTime = itemView.findViewById(R.id.tvDateTime);
            }
        }
    }
}

