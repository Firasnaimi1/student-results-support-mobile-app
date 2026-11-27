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

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ManageSupportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.malak_activity_manage_support);

        RecyclerView recyclerView = findViewById(R.id.rvSupportRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new RequestAdapter(AppRepository.requests()));

        findViewById(R.id.btnEnterGrade).setOnClickListener(v ->
                startActivity(new Intent(this, AddResultActivity.class)));
    }

    private static final class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {
        private final List<AppRepository.SupportRequest> requests;

        RequestAdapter(List<AppRepository.SupportRequest> requests) {
            this.requests = requests;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.malak_item_support_request, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            AppRepository.SupportRequest request = requests.get(position);
            holder.student.setText(request.student);
            holder.subject.setText(request.subject);
            holder.remark.setText(request.remark);
            holder.date.setText(request.date);
            holder.time.setText(request.time);

            Context context = holder.itemView.getContext();

            holder.date.setOnClickListener(v -> showDatePicker(
                    context, holder.getBindingAdapterPosition(), request));
            holder.time.setOnClickListener(v -> showTimePicker(
                    context, holder.getBindingAdapterPosition(), request));

            holder.accept.setOnClickListener(v -> {
                if (TextUtils.isEmpty(request.date)) {
                    showDatePicker(context, holder.getBindingAdapterPosition(), request);
                    return;
                }
                if (TextUtils.isEmpty(request.time)) {
                    showTimePicker(context, holder.getBindingAdapterPosition(), request);
                    return;
                }
                request.status = AppRepository.SupportRequest.ACCEPTED;
                notifyItemChanged(holder.getBindingAdapterPosition());
            });

            holder.refuse.setOnClickListener(v -> {
                request.status = AppRepository.SupportRequest.REFUSED;
                notifyItemChanged(holder.getBindingAdapterPosition());
            });
        }

        @Override
        public int getItemCount() {
            return requests.size();
        }

        private void showDatePicker(Context context, int position, AppRepository.SupportRequest request) {
            if (position == RecyclerView.NO_POSITION) {
                return;
            }
            Calendar now = Calendar.getInstance();
            new DatePickerDialog(context, (view, year, month, day) -> {
                request.date = String.format(Locale.FRANCE, "%02d/%02d/%04d", day, month + 1, year);
                notifyItemChanged(position);
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
        }

        private void showTimePicker(Context context, int position, AppRepository.SupportRequest request) {
            if (position == RecyclerView.NO_POSITION) {
                return;
            }
            Calendar now = Calendar.getInstance();
            new TimePickerDialog(context, (view, hour, minute) -> {
                request.time = String.format(Locale.FRANCE, "%02d:%02d", hour, minute);
                notifyItemChanged(position);
            }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show();
        }

        static final class ViewHolder extends RecyclerView.ViewHolder {
            final TextView student;
            final TextView subject;
            final TextView remark;
            final EditText date;
            final EditText time;
            final MaterialButton accept;
            final MaterialButton refuse;

            ViewHolder(View itemView) {
                super(itemView);
                student = itemView.findViewById(R.id.tvStudentName);
                subject = itemView.findViewById(R.id.tvSubject);
                remark = itemView.findViewById(R.id.tvRemark);
                date = (TextInputEditText) itemView.findViewById(R.id.etDate);
                time = (TextInputEditText) itemView.findViewById(R.id.etTime);
                accept = itemView.findViewById(R.id.btnAccept);
                refuse = itemView.findViewById(R.id.btnRefuse);
            }
        }
    }
}
