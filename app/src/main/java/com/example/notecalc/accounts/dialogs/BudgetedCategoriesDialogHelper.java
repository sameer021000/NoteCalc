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
                                "Budget: %.2f  |  Spent: %.2f  |  Left: %.2f",
                                budgeted, spent, remaining));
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
        float density = activity.getResources().getDisplayMetrics().density;
        int pad = (int) (20 * density);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(pad, pad, pad, pad);
        container.setBackground(ResponsiveUI.createRoundedBg(
                activity,
                ThemeManager.getBgSecondaryColor(activity),
                ThemeManager.getBorderColor(activity), 1, 12f));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(R.string.budgeted_categories_delete_title);
        tvTitle.setTextSize(18f);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        tvTitle.setTextColor(activity.getColor(R.color.text_primary));

        TextView tvMsg = new TextView(activity);
        tvMsg.setText(activity.getString(R.string.budgeted_categories_delete_message, category));
        tvMsg.setTextSize(14f);
        tvMsg.setTextColor(activity.getColor(R.color.text_secondary));
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        msgLp.topMargin = (int) (10 * density);
        tvMsg.setLayoutParams(msgLp);

        TextView tvDetails = new TextView(activity);
        tvDetails.setText(activity.getString(R.string.budgeted_categories_delete_details, budgeted, spent, remaining));
        tvDetails.setTextSize(12f);
        tvDetails.setTypeface(null, android.graphics.Typeface.BOLD);
        tvDetails.setTextColor(activity.getColor(R.color.text_primary));
        LinearLayout.LayoutParams detailsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        detailsLp.topMargin = (int) (8 * density);
        tvDetails.setLayoutParams(detailsLp);

        TextView tvNote = new TextView(activity);
        tvNote.setText(R.string.budgeted_categories_delete_note);
        tvNote.setTextSize(12f);
        tvNote.setTextColor(activity.getColor(R.color.text_tertiary));
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteLp.topMargin = (int) (6 * density);
        tvNote.setLayoutParams(noteLp);

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = (int) (18 * density);
        btnRow.setLayoutParams(rowLp);

        int btnPadH = (int) (18 * density);
        int btnPadV = (int) (10 * density);

        TextView btnCancel = new TextView(activity);
        btnCancel.setText(R.string.budgeted_categories_delete_cancel);
        btnCancel.setTextSize(14f);
        btnCancel.setTextColor(activity.getColor(R.color.text_primary));
        btnCancel.setPadding(btnPadH, btnPadV, btnPadH, btnPadV);
        btnCancel.setBackground(ResponsiveUI.createRoundedBg(
                activity, ThemeManager.getBgPrimaryColor(activity), 0, 0, 8f));

        TextView btnDelete = new TextView(activity);
        btnDelete.setText(R.string.budgeted_categories_delete_confirm);
        btnDelete.setTextSize(14f);
        btnDelete.setTypeface(null, android.graphics.Typeface.BOLD);
        btnDelete.setTextColor(activity.getColor(R.color.error_red));
        btnDelete.setPadding(btnPadH, btnPadV, btnPadH, btnPadV);
        LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        delLp.setMarginStart((int) (8 * density));
        btnDelete.setLayoutParams(delLp);
        btnDelete.setBackground(ResponsiveUI.createRoundedBg(
                activity, ThemeManager.getBgPrimaryColor(activity), 0, 0, 8f));

        btnRow.addView(btnCancel);
        btnRow.addView(btnDelete);
        container.addView(tvTitle);
        container.addView(tvMsg);
        container.addView(tvDetails);
        container.addView(tvNote);
        container.addView(btnRow);

        androidx.appcompat.app.AlertDialog confirmDialog = new androidx.appcompat.app.AlertDialog.Builder(activity, R.style.CustomDialogTheme)
                .setView(container)
                .create();
        if (confirmDialog.getWindow() != null) {
            confirmDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        ResponsiveUI.setupClickable(btnCancel, true, confirmDialog::dismiss);
        ResponsiveUI.setupClickable(btnDelete, true, () -> {
            confirmDialog.dismiss();
            onConfirm.run();
        });

        confirmDialog.show();
    }
}
