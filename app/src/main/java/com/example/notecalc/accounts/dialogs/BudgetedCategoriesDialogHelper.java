package com.example.notecalc.accounts.dialogs;

import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.notecalc.MainActivity;
import com.example.notecalc.R;
import com.example.notecalc.accounts.models.Account;
import com.example.notecalc.core.ui.CustomDialogBuilder;
import com.example.notecalc.core.ui.ResponsiveUI;

import java.util.Locale;

public class BudgetedCategoriesDialogHelper {

    public static void show(MainActivity activity, Account account) {
        if (activity == null || account == null) {
            return;
        }

        CustomDialogBuilder dialogBuilder = new CustomDialogBuilder(activity, R.layout.dialog_budgeted_categories);
        View dialogView = dialogBuilder.getView();
        final androidx.appcompat.app.AlertDialog dialog = dialogBuilder.getDialog();

        TextView tvAccountName = dialogView.findViewById(R.id.tv_budgeted_account_name);
        TextView tvActualBalance = dialogView.findViewById(R.id.tv_budgeted_actual_balance);
        TextView tvAvailableBalance = dialogView.findViewById(R.id.tv_budgeted_available_balance);
        View emptyStateLayout = dialogView.findViewById(R.id.layout_budgeted_empty_state);
        View rvBudgetedCategories = dialogView.findViewById(R.id.rv_budgeted_categories);
        View btnClose = dialogView.findViewById(R.id.btn_budgeted_close);
        View btnAdd = dialogView.findViewById(R.id.btn_budgeted_add);

        double actualBalance = account.calculateTotal();
        String formattedBalance = String.format(Locale.getDefault(), "%.2f", actualBalance);

        tvAccountName.setText(account.getTitle());
        tvActualBalance.setText(formattedBalance);
        tvAvailableBalance.setText(formattedBalance);

        // Empty state by default until budgeted categories data model is wired
        emptyStateLayout.setVisibility(View.VISIBLE);
        rvBudgetedCategories.setVisibility(View.GONE);

        ResponsiveUI.setupClickable(btnClose, false, dialog::dismiss);
        ResponsiveUI.setupClickable(btnAdd, false, () -> {
            Toast.makeText(activity, "Add Budget coming soon", Toast.LENGTH_SHORT).show();
        });

        dialogBuilder.show();
    }
}
