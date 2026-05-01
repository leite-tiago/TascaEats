package pt.ul.fc.css.tascaeats.client;

import pt.ul.fc.css.tascaeats.grpc.User;

/**
 * Armazena a informação do utilizador autenticado durante a sessão.
 */
public class Session {
    private static Session instance;
    private User loggedUser;

    private Session() {}

    public static synchronized Session getInstance() {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }

    public User getLoggedUser() {
        return loggedUser;
    }

    public void setLoggedUser(User loggedUser) {
        this.loggedUser = loggedUser;
    }

    public boolean isLoggedIn() {
        return loggedUser != null;
    }

    public void logout() {
        loggedUser = null;
    }
}
