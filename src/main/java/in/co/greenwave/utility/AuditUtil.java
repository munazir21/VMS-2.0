package in.co.greenwave.utility;


import javax.faces.context.FacesContext;

public class AuditUtil {

    public static String getCurrentUser() {

        return (String) FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .get("LOGGED_USER");
    }
}