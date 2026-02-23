package in.co.greenwave.controller;

import java.io.Serializable;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;

@ManagedBean(name = "loginBean")
@SessionScoped
public class LoginBean implements Serializable {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String userId;
    private String password;

    public String login() {

        if ("admin".equals(userId) && "admin123".equals(password)) {

            FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .put("LOGGED_IN", true);

            FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .put("LOGGED_USER", userId);   // ✅ ADD THIS

            return "/Main.xhtml?faces-redirect=true";
        }

        return null;
    }


    public String logout() {
        FacesContext.getCurrentInstance()
            .getExternalContext()
            .invalidateSession();
        return "/Login.xhtml?faces-redirect=true";
    }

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
