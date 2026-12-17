package com.studentresults.support;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ManageSupportActivity extends AppCompatActivity {

    private DataBaseHelper databaseHelper;
    private SessionManager session;
    private RequestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.malak_activity_manage_support);

        session = new SessionManager(this);
        if (!session.guard(this, true)) {
            return;
        }

        databaseHelper = new DataBaseHelper(this);

        RecyclerView recyclerView = findViewById(R.id.rvSupportRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestAdapter(new ArrayList<>(), databaseHelper);
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btnEnterGrade).setOnClickListener(v ->
                startActivity(new Intent(this, AddResultActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> session.logout(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRequests();
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }

    private void loadRequests() {
        adapter.submit(databaseHelper.getToutesLesDemandes());
    }

    private static final class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {
        private final List<DataBaseHelper.Demande> requests;
        private final DataBaseHelper databaseHelper;

        RequestAdapter(List<DataBaseHelper.Demande> requests, DataBaseHelper databaseHelper) {
            this.requests = requests;
            this.databaseHelper = databaseHelper;
        }

        void submit(List<DataBaseHelper.Demande> newRequests) {
            requests.clear();
            requests.addAll(newRequests);
            notifyDataSetChanged();
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.malak_item_support_request, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            DataBaseHelper.Demande request = requests.get(position);
            Context context = holder.itemView.getContext();

            holder.student.setText(request.etudiant);
            holder.subject.setText(request.matiere);
            holder.remark.setText(request.remarque);
            holder.date.setText(request.dateSeance == null ? "" : request.dateSeance);
            holder.time.setText(request.heureSeance == null ? "" : request.heureSeance);

            String statut = request.statut == null ? DataBaseHelper.STATUT_EN_ATTENTE : request.statut;
            boolean enAttente = DataBaseHelper.STATUT_EN_ATTENTE.equals(statut);
            int label;
            int color;
            if (DataBaseHelper.STATUT_ACCEPTEE.equals(statut)) {
                label = R.string.status_accepted;
                color = R.color.success;
            } else if (DataBaseHelper.STATUT_REFUSEE.equals(statut)) {
                label = R.string.status_refused;
                color = R.color.danger;
            } else {
                label = R.string.status_pending;
                color = R.color.warning_text;
            }
            holder.status.setText(label);
            holder.status.setTextColor(ContextCompat.getColor(context, color));

            holder.accept.setVisibility(enAttente ? View.VISIBLE : View.GONE);
            holder.refuse.setVisibility(enAttente ? View.VISIBLE : View.GONE);
            holder.date.setOnClickListener(null);
            holder.time.setOnClickListener(null);
            holder.accept.setOnClickListener(null);
            holder.refuse.setOnClickListener(null);
            if (!enAttente) {
                return;
            }

            holder.date.setOnClickListener(v -> {
                int adapterPosition = holder.getBindingAdapterPosition();
                if (adapterPosition == RecyclerView.NO_POSITION) {
                    return;
                }
                showDatePicker(context, requests.get(adapterPosition), adapterPosition);
            });

            holder.time.setOnClickListener(v -> {
                int adapterPosition = holder.getBindingAdapterPosition();
                if (adapterPosition == RecyclerView.NO_POSITION) {
                    return;
                }
                showTimePicker(context, requests.get(adapterPosition), adapterPosition);
            });

            holder.accept.setOnClickListener(v -> {
                int adapterPosition = holder.getBindingAdapterPosition();
                if (adapterPosition == RecyclerView.NO_POSITION) {
                    return;
                }
                DataBaseHelper.Demande current = requests.get(adapterPosition);
                if (TextUtils.isEmpty(current.dateSeance)) {
                    Toast.makeText(context, R.string.error_field_required, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (TextUtils.isEmpty(current.heureSeance)) {
                    Toast.makeText(context, R.string.error_field_required, Toast.LENGTH_SHORT).show();
                    return;
                }
                databaseHelper.mettreAJourStatut(
                        current.id,
                        DataBaseHelper.STATUT_ACCEPTEE,
                        current.dateSeance,
                        current.heureSeance);
                current.statut = DataBaseHelper.STATUT_ACCEPTEE;
                notifyItemChanged(adapterPosition);
                Toast.makeText(context, R.string.status_accepted, Toast.LENGTH_SHORT).show();
            });

            holder.refuse.setOnClickListener(v -> {
                int adapterPosition = holder.getBindingAdapterPosition();
                if (adapterPosition == RecyclerView.NO_POSITION) {
                    return;
                }
                DataBaseHelper.Demande current = requests.get(adapterPosition);
                databaseHelper.mettreAJourStatut(
                        current.id,
                        DataBaseHelper.STATUT_REFUSEE,
                        null,
                        null);
                current.statut = DataBaseHelper.STATUT_REFUSEE;
                current.dateSeance = null;
                current.heureSeance = null;
                notifyItemChanged(adapterPosition);
                Toast.makeText(context, R.string.status_refused, Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public int getItemCount() {
            return requests.size();
        }

        private void showDatePicker(Context context, DataBaseHelper.Demande request, int position) {
            Calendar now = Calendar.getInstance();
            new DatePickerDialog(context, (view, year, month, day) -> {
                request.dateSeance = String.format(Locale.FRANCE, "%02d/%02d/%04d", day, month + 1, year);
                notifyItemChanged(position);
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
        }

        private void showTimePicker(Context context, DataBaseHelper.Demande request, int position) {
            Calendar now = Calendar.getInstance();
            new TimePickerDialog(context, (view, hour, minute) -> {
                request.heureSeance = String.format(Locale.FRANCE, "%02d:%02d", hour, minute);
                notifyItemChanged(position);
            }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show();
        }

        static final class ViewHolder extends RecyclerView.ViewHolder {
            final TextView student;
            final TextView subject;
            final TextView remark;
            final TextView status;
            final EditText date;
            final EditText time;
            final MaterialButton accept;
            final MaterialButton refuse;

            ViewHolder(View itemView) {
                super(itemView);
                student = itemView.findViewById(R.id.tvStudentName);
                subject = itemView.findViewById(R.id.tvSubject);
                remark = itemView.findViewById(R.id.tvRemark);
                status = itemView.findViewById(R.id.tvStatus);
                date = (TextInputEditText) itemView.findViewById(R.id.etDate);
                time = (TextInputEditText) itemView.findViewById(R.id.etTime);
                accept = itemView.findViewById(R.id.btnAccept);
                refuse = itemView.findViewById(R.id.btnRefuse);
            }
        }
    }
}
