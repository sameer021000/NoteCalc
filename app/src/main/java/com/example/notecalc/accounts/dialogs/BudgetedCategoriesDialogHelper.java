package com.example.notecalc.accounts.dialogs;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.notecalc.MainActivity;
import com.example.notecalc.R;
import com.example.notecalc.accounts.models.Account;
import com.example.notecalc.core.ui.CustomDialogBuilder;
import com.example.notecalc.core.ui.ResponsiveUI;
import com.example.notecalc.core.ui.ThemeManager;
import com.example.notecalc.dashboard.DashboardHelper;
import com.example.notecalc.editor.ui.EditorUIHelper;
import com.example.notecalc.records.models.Record;
import com.example.notecalc.storage.core.StorageHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BudgetedCategoriesDialogHelper {

    public static void show(MainActivity activity, Account account) {
        if (activity == null || account == null) {
            return;
        }

        CustomDialogBuilder dialogBuilder = new CustomDialogBuilder(activity, R.layout.dialog_budgeted_categories);
        View dialogView = dialogBuilder.getView();
        final androidx.appcompat.app.AlertDialog dialog = dialogBuilder.getDialog();

        dialogView.setBackground(ResponsiveUI.createRoundedBg(
                activity,
                ThemeManager.getBgSecondaryColor(activity),
                ThemeManager.getBorderColor(activity), 1, 12f
        ));

        TextView tvAccountName = dialogView.findViewById(R.id.tv_budgeted_account_name);
        TextView tvActualBalance = dialogView.findViewById(R.id.tv_budgeted_actual_balance);
        TextView tvAvailableBalance = dialogView.findViewById(R.id.tv_budgeted_available_balance);
        View emptyStateLayout = dialogView.findViewById(R.id.layout_budgeted_empty_state);
        RecyclerView rvBudgetedCategories = dialogView.findViewById(R.id.rv_budgeted_categories);
        View btnClose = dialogView.findViewById(R.id.btn_budgeted_close);
        View btnAdd = dialogView.findViewById(R.id.btn_budgeted_add);

        tvAccountName.setText(account.getTitle());
        rvBudgetedCategories.setLayoutManager(new LinearLayoutManager(activity));

        final Runnable[] refreshHolder = new Runnable[1];
        refreshHolder[0] = () -> {
            Map<String, Double> budgets = account.getCategoryBudgets();
            double allottedBudget = 0.0;
            double availableAllottedBudget = 0.0;
            for (Map.Entry<String, Double> entry : budgets.entrySet()) {
                String cat = entry.getKey();
                double budgeted = entry.getValue() != null ? entry.getValue() : 0.0;
                double spent = 0.0;
                if (account.getRecords() != null) {
                    for (Record r : account.getRecords()) {
                        if (r.getCategory() != null && r.getCategory().trim().equalsIgnoreCase(cat)) {
                            spent += Math.abs(r.getAmount());
                        }
                    }
                }
                allottedBudget += budgeted;
                availableAllottedBudget += (budgeted - spent);
            }

            tvActualBalance.setText(String.format(Locale.getDefault(), "%.2f", allottedBudget));
            tvAvailableBalance.setText(String.format(Locale.getDefault(), "%.2f", availableAllottedBudget));
            if (budgets.isEmpty()) {
                emptyStateLayout.setVisibility(View.VISIBLE);
                rvBudgetedCategories.setVisibility(View.GONE);
            } else {
                emptyStateLayout.setVisibility(View.GONE);
                rvBudgetedCategories.setVisibility(View.VISIBLE);
                List<Map.Entry<String, Double>> entries = new ArrayList<>(budgets.entrySet());
                rvBudgetedCategories.setAdapter(new RecyclerView.Adapter<>() {
                    @NonNull
                    @Override
                    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                        LinearLayout row = new LinearLayout(activity);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setGravity(Gravity.CENTER_VERTICAL);
                        float density = activity.getResources().getDisplayMetrics().density;
                        int pad = (int) (12 * density);
                        row.setPadding(pad, pad, pad, pad);
                        RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        lp.bottomMargin = (int) (8 * density);
                        row.setLayoutParams(lp);
                        row.setBackground(ResponsiveUI.createRoundedBg(
                                activity, ThemeManager.getBgPrimaryColor(activity),
                                ThemeManager.getBorderColor(activity), 1, 8f));

                        LinearLayout textCol = new LinearLayout(activity);
                        textCol.setOrientation(LinearLayout.VERTICAL);
                        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                        textCol.setLayoutParams(textLp);

                        TextView tvTitle = new TextView(activity);
                        tvTitle.setId(android.R.id.text1);
                        tvTitle.setTextSize(14f);
                        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
                        tvTitle.setTextColor(activity.getColor(R.color.text_primary));

                        TextView tvSub = new TextView(activity);
                        tvSub.setId(android.R.id.text2);
                        tvSub.setTextSize(12f);
                        tvSub.setTextColor(activity.getColor(R.color.text_tertiary));

                        textCol.addView(tvTitle);
                        textCol.addView(tvSub);

                        ImageView btnDelete = new ImageView(activity);
                        btnDelete.setId(android.R.id.button1);
                        int iconSize = (int) (32 * density);
                        int iconPad = (int) (6 * density);
                        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
                        iconLp.setMarginStart((int) (8 * density));
                        btnDelete.setLayoutParams(iconLp);
                        btnDelete.setPadding(iconPad, iconPad, iconPad, iconPad);
                        btnDelete.setImageResource(android.R.drawable.ic_menu_delete);
                        btnDelete.setColorFilter(activity.getColor(R.color.error_red));

                        row.addView(textCol);
                        row.addView(btnDelete);
                        return new RecyclerView.ViewHolder(row) {};
                    }

                    @Override
                    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                        Map.Entry<String, Double> entry = entries.get(position);
                        String cat = entry.getKey();
                        double budgeted = entry.getValue() != null ? entry.getValue() : 0.0;
                        double spent = 0.0;
                        if (account.getRecords() != null) {
                            for (Record r : account.getRecords()) {
                                if (r.getCategory() != null && r.getCategory().trim().equalsIgnoreCase(cat)) {
                                    spent += Math.abs(r.getAmount());
                                }
                            }
                        }
                        double remaining = budgeted - spent;
                        TextView tv1 = holder.itemView.findViewById(android.R.id.text1);
                        TextView tv2 = holder.itemView.findViewById(android.R.id.text2);
                        tv1.setText(cat);
                        tv2.setText(String.format(Locale.getDefault(),
                                "Budget: %s  |  Spent: %s  |  Left: %s",
                                formatAmount(budgeted), formatAmount(spent), formatAmount(remaining)));
                        holder.itemView.setOnClickListener(v ->
                                AddBudgetDialogHelper.show(activity, account, cat, budgeted, refreshHolder[0]));

                        final double finalSpent = spent;
                        View btnDelete = holder.itemView.findViewById(android.R.id.button1);
                        ResponsiveUI.setupClickable(btnDelete, true, () -> showDeleteConfirmation(
                                activity, cat, budgeted, finalSpent, remaining, () -> {
                            account.removeCategoryBudget(cat);
                            StorageHelper.saveAppStorage(activity, activity.appStorage);
                            refreshHolder[0].run();
                            DashboardHelper.refreshDashboardList(activity);
                            if (activity.currentEditingAccount != null) {
                                EditorUIHelper.populateRecordsList(activity);
                            }
                            Toast.makeText(activity, "Budget removed for " + cat, Toast.LENGTH_SHORT).show();
                        }));
                    }

                    @Override
                    public int getItemCount() {
                        return entries.size();
                    }
                });
            }
        };

        refreshHolder[0].run();

        btnClose.setBackground(ResponsiveUI.createRoundedBg(
                activity,
                ThemeManager.getBgPrimaryColor(activity),
                0, 0, 8f
        ));
        btnAdd.setBackground(ResponsiveUI.createRoundedBg(
                activity,
                ThemeManager.getBgPrimaryColor(activity),
                0, 0, 8f
        ));

        ResponsiveUI.setupClickable(btnClose, true, dialog::dismiss);
        ResponsiveUI.setupClickable(btnAdd, true, () -> AddBudgetDialogHelper.show(activity, account, refreshHolder[0]));

        dialogBuilder.show();
    }

    private static void showDeleteConfirmation(MainActivity activity, String category, double budgeted, double spent, double remaining, Runnable onConfirm) {
        CustomDialogBuilder dialogBuilder = new CustomDialogBuilder(activity, R.layout.dialog_delete_category_budget);
        View dialogView = dialogBuilder.getView();
        final androidx.appcompat.app.AlertDialog confirmDialog = dialogBuilder.getDialog();

        dialogView.setBackground(ResponsiveUI.createRoundedBg(
                activity,
                ThemeManager.getBgSecondaryColor(activity),
                ThemeManager.getBorderColor(activity), 1, 12f
        ));

        TextView tvMsg = dialogView.findViewById(R.id.tv_delete_cat_budget_message);
        TextView tvDetails = dialogView.findViewById(R.id.tv_delete_cat_budget_details);
        View btnCancel = dialogView.findViewById(R.id.btn_delete_cat_budget_cancel);
        View btnDelete = dialogView.findViewById(R.id.btn_delete_cat_budget_confirm);

        tvMsg.setText(activity.getString(R.string.budgeted_categories_delete_message, category));
        tvDetails.setText(activity.getString(R.string.budgeted_categories_delete_details,
                formatAmount(budgeted), formatAmount(spent), formatAmount(remaining)));

        btnCancel.setBackground(ResponsiveUI.createRoundedBg(
                activity, ThemeManager.getBgPrimaryColor(activity), 0, 0, 8f));
        btnDelete.setBackground(ResponsiveUI.createRoundedBg(
                activity, ThemeManager.getBgPrimaryColor(activity), 0, 0, 8f));

        ResponsiveUI.setupClickable(btnCancel, true, confirmDialog::dismiss);
        ResponsiveUI.setupClickable(btnDelete, true, () -> {
            confirmDialog.dismiss();
            onConfirm.run();
        });

        dialogBuilder.show();
    }

    private static String formatAmount(double val) {
        if (Math.abs(val - Math.rint(val)) < 1e-9) {
            return String.valueOf((long) Math.rint(val));
        }
        return String.format(Locale.getDefault(), "%.2f", val);
    }
}
