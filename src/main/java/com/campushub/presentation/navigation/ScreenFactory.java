package com.campushub.presentation.navigation;

import com.campushub.presentation.screens.ApprovalDetailsScreen;
import com.campushub.presentation.screens.ApprovalsScreen;
import com.campushub.presentation.screens.BaseScreen;
import com.campushub.presentation.screens.CalendarScreen;
import com.campushub.presentation.screens.CheckInScreen;
import com.campushub.presentation.screens.CreateReservationScreen;
import com.campushub.presentation.screens.DashboardScreen;
import com.campushub.presentation.screens.EditResourceScreen;
import com.campushub.presentation.screens.ManageResourcesScreen;
import com.campushub.presentation.screens.MyReservationsScreen;
import com.campushub.presentation.screens.NotificationsScreen;
import com.campushub.presentation.screens.ProfileScreen;
import com.campushub.presentation.screens.ReportsScreen;
import com.campushub.presentation.screens.ReservationDetailsScreen;
import com.campushub.presentation.screens.ResourceCatalogScreen;
import com.campushub.presentation.screens.ResourceDetailsScreen;
import com.campushub.presentation.screens.SearchScreen;
import com.campushub.presentation.screens.SettingsScreen;
import com.campushub.presentation.screens.UsersScreen;
import com.campushub.presentation.screens.WaitlistScreen;

/** Maps a {@link ScreenId} to the class that renders it. */
final class ScreenFactory {

    private ScreenFactory() {
    }

    static BaseScreen create(ScreenId id, AppContext ctx) {
        return switch (id) {
            case DASHBOARD -> new DashboardScreen(ctx);
            case RESOURCE_CATALOG -> new ResourceCatalogScreen(ctx);
            case RESOURCE_DETAILS -> new ResourceDetailsScreen(ctx);
            case MANAGE_RESOURCES -> new ManageResourcesScreen(ctx);
            case EDIT_RESOURCE -> new EditResourceScreen(ctx);
            case SEARCH -> new SearchScreen(ctx);
            case CREATE_RESERVATION -> new CreateReservationScreen(ctx);
            case MY_RESERVATIONS -> new MyReservationsScreen(ctx);
            case RESERVATION_DETAILS -> new ReservationDetailsScreen(ctx);
            case APPROVALS -> new ApprovalsScreen(ctx);
            case APPROVAL_DETAILS -> new ApprovalDetailsScreen(ctx);
            case WAITLISTS -> new WaitlistScreen(ctx);
            case CHECK_IN -> new CheckInScreen(ctx);
            case NOTIFICATIONS -> new NotificationsScreen(ctx);
            case CALENDAR -> new CalendarScreen(ctx);
            case REPORTS -> new ReportsScreen(ctx);
            case USERS -> new UsersScreen(ctx);
            case PROFILE -> new ProfileScreen(ctx);
            case SETTINGS -> new SettingsScreen(ctx);
        };
    }
}
