package Controller;

import View.MainView;
import Controller.BDD.CurrentUser;

public class GuestController {
    private static final int GUEST_USER_ID = -2;
    private MainView mainView;

    public GuestController(MainView mainView) {
        this.mainView = mainView;
    }

    public void handleGuestLogin() {
        // Définir l'utilisateur comme invité
        CurrentUser.getInstance().setUserId(GUEST_USER_ID);
        System.out.println("Connexion en tant qu'invité");
        mainView.showPage("HomePage");
    }

    public static boolean isGuest() {
        return CurrentUser.getInstance().getUserId() == GUEST_USER_ID;
    }
}