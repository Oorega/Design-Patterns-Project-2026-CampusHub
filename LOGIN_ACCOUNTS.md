# CampusHub – how to log in

On the first run the app creates `campushub.db` and fills it with the accounts below.
Sign in with the **email or university ID**, and the password **`campus123`** (the same for every account).

| Name | Role | Email | University ID | What you can do |
|---|---|---|---|---|
| Nour Hassan | Student | nour.hassan@campushub.edu | S-2024-1182 | Search, reserve (max 2 h, 3 active), waitlist, own reservations. Lab-safety training is *expired*, so labs are refused (good for testing the rule). |
| Omar Khaled | Teaching Assistant | omar.khaled@campushub.edu | TA-2022-0457 | Reserve (max 3 h, 5 active), valid safety training. |
| Dr. Layla Mansour | Faculty | layla.mansour@campushub.edu | F-1009 | Reserve (max 6 h, 10 active), valid safety training. |
| Karim Adel | Staff | karim.adel@campushub.edu | ST-3301 | Manager: approvals, check-in/no-show, manage resources, reports. |
| Salma Fathy | Administrator | salma.fathy@campushub.edu | AD-0001 | Everything, including Users. |

## Notes
- The role comes from the account; to try another role, log out and sign in with another account.
- New users added in the **Users** screen get the initial password `campus123`; anyone can change theirs in **Settings → Change password**.
- To start again from a clean database, close the app and delete `campushub.db` (in the folder you run the app from). It is re-created and re-filled on the next start.
- The seeded data contains no reservations; create some to see approvals, waitlists, calendar and reports.
