package com.example.notecalc.accounts.dialogs;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.notecalc.MainActivity;
import com.example.notecalc.R;
import com.example.notecalc.accounts.models.Account;
import com.example.notecalc.core.ui.CustomDialogBuilder;
import com.example.notecalc.core.ui.ResponsiveUI;
import com.example.notecalc.core.ui.ThemeManager;
import com.example.notecalc.records.models.Record;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class AddBudgetDialogHelper {

    public static void show(MainActivity activity, Account account, Runnable onSaved) {
        if (activity == null || account == null) {
            return;
        }

        CustomDialogBuilder dialogBuilder = new CustomDialogBuilder(activity, R.layout.dialog_add_budget);
        View dialogView = dialogBuilder.getView();
        final AlertDialog dialog = dialogBuilder.getDialog();

        dialogView.setBackground(ResponsiveUI.createRoundedBg(
                activity,
                ThemeManager.getBgSecondaryColor(activity),
                ThemeManager.getBorderColor(activity), 1, 12f
        ));

        Spinner spinnerCategory = dialogView.findViewById(R.id.spinner_add_budget_category);
        EditText etNewCategory = dialogView.findViewById(R.id.et_add_budget_new_category);
        EditText etAmount = dialogView.findViewById(R.id.et_add_budget_amount);
        TextView tvAvailablePreview = dialogView.findViewById(R.id.tv_add_budget_available_preview);
        TextView tvSpentPreview = dialogView.findViewById(R.id.tv_add_budget_spent_preview);
        TextView tvWarning = dialogView.findViewById(R.id.tv_add_budget_warning);
        View btnCancel = dialogView.findViewById(R.id.btn_add_budget_cancel);
        View btnSave = dialogView.findViewById(R.id.btn_add_budget_save);

        etNewCategory.setBackground(ResponsiveUI.createRoundedBg(
                activity, ThemeManager.getBgPrimaryColor(activity), 0, 0, 8f));
        etAmount.setBackground(ResponsiveUI.createRoundedBg(
                activity, ThemeManager.getBgPrimaryColor(activity), 0, 0, 8f));
        btnCancel.setBackground(ResponsiveUI.createRoundedBg(
                activity, ThemeManager.getBgPrimaryColor(activity), 0, 0, 8f));
        btnSave.setBackground(ResponsiveUI.createRoundedBg(
                activity, ThemeManager.getBgPrimaryColor(activity), 0, 0, 8f));

        String newCategoryOption = activity.getString(R.string.add_budget_new_category_option);
        Set<String> categorySet = new LinkedHashSet<>();
        if (account.getRecords() != null) {
            for (Record r : account.getRecords()) {
                if (r.getCategory() != null && !r.getCategory().trim().isEmpty()) {
                    categorySet.add(r.getCategory().trim());
                }
            }
        }
        List<String> categoryOptions = new ArrayList<>(categorySet);
        categoryOptions.add(newCategoryOption);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                activity,
                android.R.layout.simple_spinner_item,
                categoryOptions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        double availableBalance = account.calculateTotal();

        Runnable updatePreview = () -> {
            double enteredAmount = 0.0;
            String rawAmount = etAmount.getText().toString().trim();
            if (!rawAmount.isEmpty()) {
                try {
                    enteredAmount = Double.parseDouble(rawAmount);
                } catch (NumberFormatException ignored) {
                    enteredAmount = 0.0;
                }
            }

            double availableAfter = Math.max(0.0, availableBalance - enteredAmount);
            tvAvailablePreview.setText(String.format(
                    Locale.getDefault(),
                    "%s %.2f",
                    activity.getString(R.string.add_budget_available_after),
                    availableAfter
            ));

            tvWarning.setVisibility(enteredAmount > availableBalance ? View.VISIBLE : View.GONE);

            String selected = (String) spinnerCategory.getSelectedItem();
            if (selected != null && !selected.equals(newCategoryOption)) {
                double alreadySpent = calculateCategorySpent(account, selected);
                if (alreadySpent > 0) {
                    tvSpentPreview.setVisibility(View.VISIBLE);
                    tvSpentPreview.setText(String.format(
                            Locale.getDefault(),
                            "%s %.2f",
                            activity.getString(R.string.add_budget_already_spent),
                            alreadySpent
                    ));
                } else {
                    tvSpentPreview.setVisibility(View.GONE);
                }
            } else {
                tvSpentPreview.setVisibility(View.GONE);
            }
        };

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = categoryOptions.get(position);
                etNewCategory.setVisibility(selected.equals(newCategoryOption) ? View.VISIBLE : View.GONE);
                updatePreview.run();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                etNewCategory.setVisibility(View.GONE);
            }
        });

        etAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePreview.run();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        updatePreview.run();

        ResponsiveUI.setupClickable(btnCancel, true, dialog::dismiss);
        ResponsiveUI.setupClickable(btnSave, true, () -> {
            String selected = (String) spinnerCategory.getSelectedItem();
            String categoryName = (selected != null && selected.equals(newCategoryOption))
                    ? etNewCategory.getText().toString().trim()
                    : (selected != null ? selected : "");

            if (categoryName.isEmpty()) {
                Toast.makeText(activity, R.string.add_budget_error_empty_category, Toast.LENGTH_SHORT).show();
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(etAmount.getText().toString().trim());
            } catch (NumberFormatException e) {
                amount = 0.0;
            }

            if (amount <= 0) {
                Toast.makeText(activity, R.string.add_budget_error_invalid_amount, Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(activity, "Budget saved: " + categoryName + " (" + String.format(Locale.getDefault(), "%.2f", amount) + ")", Toast.LENGTH_SHORT).show();
            if (onSaved != null) {
                onSaved.run();
            }
            dialog.dismiss();
        });

        dialogBuilder.show();
    }

    private static double calculateCategorySpent(Account account, String category) {
        double spent = 0.0;
        if (account.getRecords() != null) {
            for (Record r : account.getRecords()) {
                if (r.getCategory() != null && r.getCategory().trim().equalsIgnoreCase(category)) {
                    if (r.getAmount() < 0) {
                        spent += Math.abs(r.getAmount());
                    }
                }
            }
        }
        return spent;
    }
}
