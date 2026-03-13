package in.co.greenwave.controller;

import java.io.Serializable;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import javax.faces.application.FacesMessage;

import in.co.greenwave.dao.UserDao;
import in.co.greenwave.utility.PasswordUtil;

@ManagedBean(name = "loginBean")
@SessionScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userId;
    private String password;

    private UserDao dao = new UserDao();

    // 🔐 LOGIN METHOD
    public String login() {

        try {
            // Encode password before checking DB
            String encodedPassword = PasswordUtil.encodePassword(password);

            boolean validUser = dao.validateUser(userId, encodedPassword);

            if (validUser) {

                // Store login session
                FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getSessionMap()
                    .put("LOGGED_IN", true);

                FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getSessionMap()
                    .put("LOGGED_USER", userId);

                return "/Main.xhtml?faces-redirect=true";
            }

            // If login fails
            FacesContext.getCurrentInstance()
                .addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "Login Failed", "Invalid Username or Password"));

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // 🔓 LOGOUT
    public String logout() {

        FacesContext.getCurrentInstance()
            .getExternalContext()
            .invalidateSession();

        return "/Login.xhtml?faces-redirect=true";
    }

    // GETTERS & SETTERS

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}