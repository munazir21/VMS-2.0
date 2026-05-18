package in.co.greenwave.controller;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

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
	/*
	 * public String login() {
	 * 
	 * if (password == null || userId == null) {
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
	 * "Fields cannot be empty")); return null; }
	 * 
	 * try { String encodedPassword = PasswordUtil.encodePassword(password); boolean
	 * validUser = dao.validateUser(userId, encodedPassword);
	 * 
	 * if (validUser) { FacesContext.getCurrentInstance() .getExternalContext()
	 * .getSessionMap() .put("LOGGED_IN", true);
	 * 
	 * return "Main?faces-redirect=true"; }
	 * 
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Login Failed",
	 * "Invalid Username or Password"));
	 * 
	 * } catch (Exception e) { e.printStackTrace(); }
	 * 
	 * return null; }
	 */
    
    
	/*
	 * public String login() {
	 * 
	 * if (userId == null || userId.trim().isEmpty() || password == null ||
	 * password.trim().isEmpty()) {
	 * 
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
	 * "Fields cannot be empty"));
	 * 
	 * return null; }
	 * 
	 * 
	 * try { String encodedPassword = PasswordUtil.encodePassword(password); boolean
	 * validUser = dao.validateUser(userId, encodedPassword);
	 * 
	 * if (validUser) {
	 * 
	 * String role = dao.getUserRole(userId);
	 * 
	 * FacesContext.getCurrentInstance() .getExternalContext() .getSessionMap()
	 * .put("LOGGED_IN", true);
	 * 
	 * FacesContext.getCurrentInstance() .getExternalContext() .getSessionMap()
	 * .put("LOGGED_USER", userId);
	 * 
	 * FacesContext.getCurrentInstance() .getExternalContext() .getSessionMap()
	 * .put("ROLE", role); List<String> permissions =
	 * dao.getUserPermissions(userId);
	 * 
	 * FacesContext.getCurrentInstance() .getExternalContext() .getSessionMap()
	 * .put("PERMISSIONS", permissions);
	 * 
	 * if ("ADMIN".equalsIgnoreCase(role)) { return
	 * "/DashBoard.xhtml?faces-redirect=true"; } else { return
	 * "/DashBoard.xhtml?faces-redirect=true"; } }
	 * 
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Login Failed",
	 * "Invalid Username or Password"));
	 * 
	 * } catch (Exception e) { e.printStackTrace(); }
	 * 
	 * return null;
	 */
    //}
    
    public String login() {

        if (userId == null || userId.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {

            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Error", "Fields cannot be empty"));

            return null;
        }

        try {
            String encodedPassword = PasswordUtil.encodePassword(password);
            boolean validUser = dao.validateUser(userId, encodedPassword);

            if (validUser) {

                String role = dao.getUserRole(userId);
                List<String> permissions = dao.getUserPermissions(userId);

                if (permissions == null) {
                    permissions = new ArrayList<>();
                }

                FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getSessionMap()
                    .put("LOGGED_IN", true);

                FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getSessionMap()
                    .put("LOGGED_USER", userId);

                FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getSessionMap()
                    .put("ROLE", role);

                FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getSessionMap()
                    .put("PERMISSIONS", permissions);

                return "/DashBoard.xhtml?faces-redirect=true";
            }

            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Login Failed", "Invalid Username or Password"));

            password = null;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
    // 🔓 LOGOUT
    public String logout() {
System.out.println("logOut method is calling ");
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