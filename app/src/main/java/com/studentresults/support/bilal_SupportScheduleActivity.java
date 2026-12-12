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

public class bilal_SupportScheduleActivity extends AppCompatActivity {

    private bilal_DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.bilal_activity_support_schedule);

        dbHelper = new bilal_DatabaseHelper(this);

        String email = getIntent().getStringExtra(firas_LoginActivity.EXTRA_EMAIL);

        RecyclerView recyclerView = findViewById(R.id.rvSupportSchedule);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<bilal_DatabaseHelper.Demande> demandes = dbHelper.getToutesLesDemandes();
        recyclerView.setAdapter(new DemandeAdapter(demandes));

        findViewById(R.id.btnMyResults).setOnClickListener(v -> {
            Intent intent = new Intent(this, ResultsActivity.class);
            if (email != null) {
                intent.putExtra(firas_LoginActivity.EXTRA_EMAIL, email);
            }
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }

    private static final class DemandeAdapter extends RecyclerView.Adapter<DemandeAdapter.ViewHolder> {
        private final List<bilal_DatabaseHelper.Demande> demandes;

        DemandeAdapter(List<bilal_DatabaseHelper.Demande> demandes) {
            this.demandes = demandes;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.bilal_item_support, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            bilal_DatabaseHelper.Demande demande = demandes.get(position);
            holder.subject.setText(demande.matiere);

            int background;
            int foreground;
            int label;
            String statut = demande.statut == null ? bilal_DatabaseHelper.STATUT_EN_ATTENTE : demande.statut;
            switch (statut) {
                case bilal_DatabaseHelper.STATUT_ACCEPTEE:
                    background = R.color.success_soft;
                    foreground = R.color.success;
                    label = R.string.status_accepted;
                    break;
                case bilal_DatabaseHelper.STATUT_REFUSEE:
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
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), foreground));
            holder.status.setText(label);

            String date = demande.dateSeance;
            String heure = demande.heureSeance;
            if (TextUtils.isEmpty(date) || TextUtils.isEmpty(heure)) {
                holder.dateTime.setVisibility(View.GONE);
            } else {
                holder.dateTime.setVisibility(View.VISIBLE);
                holder.dateTime.setText(holder.itemView.getContext()
                        .getString(R.string.date_time_format, date, heure));
            }
        }

        @Override
        public int getItemCount() {
            return demandes.size();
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
