package in.co.greenwave.model;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;



@ManagedBean(name = "navBean")
@RequestScoped
public class NavBean {
    public int getActiveIndex() {
        // viewId like "/LocationMaster.xhtml"
        String viewId = javax.faces.context.FacesContext.getCurrentInstance()
                            .getViewRoot().getViewId();
        if (viewId == null) return 0;
        switch (viewId) {

        case "/LocationMaster.xhtml":
        	
            return 0;

        case "/PathMaster.xhtml":
        	System.out.println("/PathMaster.xhtml");
            return 1;

        case "/TagRegister.xhtml":
        	System.out.println("/TagRegister.xhtml\"");
            return 2;

        case "/CameraConfig.xhtml":
            return 3;

        case "/CardAllocation.xhtml":
            return 4;

        case "/ReaderDetails.xhtml":
            return 5;

        case "/DashBoard.xhtml":
            return 6;

        case "/UserManagement.xhtml":
            return 7;

        default:
            return 0;
    }
    }
}
