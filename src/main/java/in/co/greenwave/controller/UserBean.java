package in.co.greenwave.controller;

import in.co.greenwave.dao.UserDao;
import in.co.greenwave.model.User;
import in.co.greenwave.utility.PasswordUtil;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

@ManagedBean(name = "userBean")
@ViewScoped
public class UserBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userId;
    private String password;
    private boolean active = true;
    private String role = "USER";
    private String selectedUserId;
    private List<String> selectedPermissions = new ArrayList<>();
    private User selectedUser = new User();
    private List<User> users;

    private UserDao dao = new UserDao();

    public void createUser() {
        try {
            String encodedPassword = PasswordUtil.encodePassword(password);
            dao.insertUser(userId, encodedPassword, role);

            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Success", "User created successfully"));

            userId = null;
            password = null;
            active = true;
            role = "USER";

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void updateUser(User u) {

        System.out.println("User: " + u.getUserId());
        System.out.println("Role: " + u.getRole());
        System.out.println("Active: " + u.isActive());

        try {
            dao.updateUserRoleAndStatus(
                u.getUserId(),
                u.getRole(),
                u.isActive()
            );

            FacesContext.getCurrentInstance().addMessage(null,
            	    new FacesMessage("Updated successfully"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

	/*
	 * public void updateUser() { try {
	 * dao.updateUserRoleAndStatus(selectedUser.getUserId(), selectedUser.getRole(),
	 * selectedUser.isActive());
	 * 
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_INFO, "Updated",
	 * "User updated successfully"));
	 * 
	 * } catch (Exception e) { e.printStackTrace(); } }
	 */
    public void savePermissions() {

        System.out.println("SAVE PERMISSION CALLED");
        System.out.println("User: " + selectedUserId);
        System.out.println("Pages: " + selectedPermissions);

        try {

            if (selectedUserId == null || selectedUserId.trim().isEmpty()) {
                System.out.println("No user selected");
                return;
            }

            dao.deletePermissions(selectedUserId);

            if (selectedPermissions != null && !selectedPermissions.isEmpty()) {
                for (String page : selectedPermissions) {
                    System.out.println("INSERTING: " + page);
                    dao.insertPermission(selectedUserId, page);
                }
            } else {
                System.out.println("No permissions selected");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    
    public void loadPermissions() {

        if (selectedUserId != null && !selectedUserId.isEmpty()) {
            selectedPermissions = dao.getUserPermissions(selectedUserId);
        }
    }
    public void deleteUser(String userId) {
        try {
            dao.deleteUser(userId);

            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Deleted", "User deleted successfully"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<User> getUsers() {
        if (users == null) {
            users = dao.getAllUsers();   // load once
        }
        return users;
    }

    public User getSelectedUser() {
        return selectedUser;
    }

    public void setSelectedUser(User selectedUser) {
        this.selectedUser = selectedUser;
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
    
    public String getSelectedUserId() {
        return selectedUserId;
    }

    public void setSelectedUserId(String selectedUserId) {
        this.selectedUserId = selectedUserId;
    }

    public List<String> getSelectedPermissions() {
        return selectedPermissions;
    }

    public void setSelectedPermissions(List<String> selectedPermissions) {
        this.selectedPermissions = selectedPermissions;
    }
}