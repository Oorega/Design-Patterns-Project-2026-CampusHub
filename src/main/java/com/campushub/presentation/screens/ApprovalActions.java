package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.FormField;
import com.campushub.presentation.components.ModalDialog;
import com.campushub.presentation.viewmodel.ApprovalItem;
import com.campushub.presentation.viewmodel.ApprovalState;
import com.campushub.presentation.navigation.AppContext;
import javafx.scene.control.TextArea;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Approve / reject flows shared by the approvals list and the approval details screen . */
final class ApprovalActions {

    private ApprovalActions() {
    }

    /** Returns true when the request was approved. */
    static boolean approve(AppContext ctx, ApprovalItem a) {
        String warning = a.safetyRequired() && !a.safetyTrainingComplete()
                ? "\n\nWarning: " + a.requesterName() + "'s Laboratory Safety training is missing or expired."
                : "";
        if (ModalDialog.confirm(ctx, "Approve request?", "Approve " + a.resourceName() + " for " + a.requesterName()
                + " on " + a.date() + " (" + a.timeRange() + ")?" + warning, "Approve", false)) {
            var result = ctx.store().decide(a.id(), ApprovalState.APPROVED, ctx.currentUser().name(), "");
            if (!result.isOk()) {
                ctx.toast(result.error(), BadgeKind.DANGER);
                return false;
            }
            ctx.toast("Request approved.", BadgeKind.SUCCESS);
            return true;
        }
        return false;
    }

    /** Returns true when the request was rejected. */
    static boolean reject(AppContext ctx, ApprovalItem a) {
        TextArea reason = new TextArea();
        reason.setPromptText("Reason shown to the requester");
        reason.setPrefRowCount(3);
        reason.setWrapText(true);
        FormField field = new FormField("Reason for rejection", reason);
        Label intro = new Label("Reject " + a.resourceName() + " for " + a.requesterName() + "?");
        intro.setWrapText(true);
        VBox content = new VBox(12, intro, field);
        boolean ok = ModalDialog.form(ctx, "Reject request", content, "Reject",
                () -> field.require(!reason.getText().isBlank(), "Please give a reason."));
        if (ok) {
            var result = ctx.store().decide(a.id(), ApprovalState.REJECTED, ctx.currentUser().name(), reason.getText().trim());
            if (!result.isOk()) {
                ctx.toast(result.error(), BadgeKind.DANGER);
                return false;
            }
            ctx.toast("Request rejected.", BadgeKind.DANGER);
        }
        return ok;
    }
}
