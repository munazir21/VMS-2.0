package in.co.greenwave.controller;


import java.io.Serializable;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import in.co.greenwave.dao.UserDao;
import in.co.greenwave.utility.PasswordUtil;

@ManagedBean(name="userBean")
@ViewScoped
public class UserBean implements Serializable {

    private String userId;
    private String password;
    private String fullName;
    private String oldPassword;
    private String newPassword;

    private UserDao dao = new UserDao();

    public void createUser() {

        try {

            String encodedPassword = PasswordUtil.encodePassword(password);

            dao.insertUser(userId, encodedPassword, fullName);

            FacesContext.getCurrentInstance()
                .addMessage(null, new FacesMessage("User Created Successfully"));

            userId = "";
            password = "";
            fullName = "";

        } catch(Exception e){
            e.printStackTrace();
        }
    }
    
    


    public void changePassword() {

        String loggedUser = (String) FacesContext.getCurrentInstance()
            .getExternalContext()
            .getSessionMap()
            .get("LOGGED_USER");

        String encodedOld = PasswordUtil.encodePassword(oldPassword);

        boolean valid = dao.validateUser(loggedUser, encodedOld);

        if(valid) {

            String encodedNew = PasswordUtil.encodePassword(newPassword);

            dao.updatePassword(loggedUser, encodedNew);

            FacesContext.getCurrentInstance()
                .addMessage(null, new FacesMessage("Password Updated"));

        } else {

            FacesContext.getCurrentInstance()
                .addMessage(null, new FacesMessage("Old password incorrect"));
        }
    }

    // getters setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }




	public String getOldPassword() {
		return oldPassword;
	}




	public void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}




	public String getNewPassword() {
		return newPassword;
	}




	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}




	public UserDao getDao() {
		return dao;
	}




	public void setDao(UserDao dao) {
		this.dao = dao;
	}
    
    
}